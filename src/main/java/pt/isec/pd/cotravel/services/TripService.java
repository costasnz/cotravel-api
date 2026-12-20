package pt.isec.pd.cotravel.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;
import pt.isec.pd.cotravel.exceptions.ApiException;
import pt.isec.pd.cotravel.repositories.TripMemberRepository;
import pt.isec.pd.cotravel.repositories.TripRepository;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/**
 * Viagens e membros (#6, #7, #8, #11, #12).
 * Os métodos requireTrip, requireActiveMember e requireHost servem também os outros serviços
 * (rondas, itinerário) para os 403/404 serem iguais em toda a API.
 */
@Service
public class TripService {
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // sem 0/O e 1/I
    private static final SecureRandom RANDOM = new SecureRandom();

    private final TripRepository tripRepository;
    private final TripMemberRepository memberRepository;
    private final CurrentUserService currentUser;

    public TripService(TripRepository tripRepository, TripMemberRepository memberRepository,
                       CurrentUserService currentUser) {
        this.tripRepository = tripRepository;
        this.memberRepository = memberRepository;
        this.currentUser = currentUser;
    }

    /** #6 GET /trips — viagens em que sou membro ativo, mais recentes primeiro. */
    @Transactional(readOnly = true)
    public TripListResponse listMyTrips() {
        User me = currentUser.get();
        List<TripResponse> trips = tripRepository.findActiveTripsOfUser(me.getId()).stream()
                .map(t -> toResponse(t, requireActiveMember(t, me)))
                .toList();
        return new TripListResponse(trips);
    }

    /** #7 POST /trips — quem cria fica HOST. */
    @Transactional
    public TripResponse create(TripRequest body) {
        validate(body);
        User me = currentUser.get();
        Trip trip = new Trip(body.title().trim(), body.description(), body.referenceLocation().trim(),
                body.startDate(), body.endDate(), newInviteCode());
        TripMember host = trip.addMember(me, TripRole.HOST);
        tripRepository.save(trip); // a cascata grava também o membro
        return toResponse(trip, host);
    }

    /** #8 GET /trips/{tripId} */
    @Transactional(readOnly = true)
    public TripResponse get(String tripId) {
        Trip trip = requireTrip(tripId);
        return toResponse(trip, requireActiveMember(trip, currentUser.get()));
    }

    /** #11 POST /trips/join — entra como MEMBER com o código de convite. */
    @Transactional
    public TripResponse join(JoinTripRequest body) {
        if (body == null || isBlank(body.inviteCode()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "inviteCode is required.");
        Trip trip = tripRepository.findByInviteCode(body.inviteCode().trim().toUpperCase())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No trip with that invite code."));
        User me = currentUser.get();

        TripMember member = memberRepository.findByTripIdAndUserId(trip.getId(), me.getId()).orElse(null);
        if (member == null) {
            member = memberRepository.save(trip.addMember(me, TripRole.MEMBER));
        } else if (member.isActive()) {
            throw new ApiException(HttpStatus.CONFLICT, "You are already a member of this trip.");
        } else {
            // Já tinha saído (LEFT) ou sido removido (REMOVED): a linha existe (único por viagem+utilizador),
            // por isso reativa-se em vez de criar outra.
            member.setStatus(MemberStatus.ACTIVE);
            member.setRole(TripRole.MEMBER);
            member.setJoinedAt(Instant.now());
        }
        return toResponse(trip, member);
    }

    /** #12 GET /trips/{tripId}/members — lobby: só ativos, HOST primeiro, sem restrições. */
    @Transactional(readOnly = true)
    public MemberListResponse listMembers(String tripId) {
        Trip trip = requireTrip(tripId);
        requireActiveMember(trip, currentUser.get());
        List<MemberResponse> members = memberRepository
                .findByTripIdAndStatusOrderByJoinedAtAsc(trip.getId(), MemberStatus.ACTIVE).stream()
                .sorted(Comparator.comparing((TripMember m) -> !m.isHost())) // estável: mantém a ordem de entrada
                .map(TripService::toMemberResponse)
                .toList();
        return new MemberListResponse(members);
    }

    // ---- Regras comuns (usadas também pelos outros serviços) ----

    /** 404 se a viagem não existe. */
    public Trip requireTrip(String tripId) {
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Trip not found."));
    }

    /** 403 se o utilizador não é membro ativo da viagem. */
    public TripMember requireActiveMember(Trip trip, User user) {
        return memberRepository.findByTripIdAndUserId(trip.getId(), user.getId())
                .filter(TripMember::isActive)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "You are not a member of this trip."));
    }

    /** 403 se o utilizador não é membro ativo ou não é o HOST. */
    public TripMember requireHost(Trip trip, User user) {
        TripMember member = requireActiveMember(trip, user);
        if (!member.isHost())
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the HOST can do this.");
        return member;
    }

    // ---- Auxiliares ----

    private TripResponse toResponse(Trip trip, TripMember me) {
        int memberCount = (int) memberRepository.countByTripIdAndStatus(trip.getId(), MemberStatus.ACTIVE);
        return new TripResponse(trip.getId(), trip.getTitle(), trip.getDescription(), trip.getReferenceLocation(),
                trip.getStartDate(), trip.getEndDate(), trip.getInviteCode(), me.getRole(), memberCount,
                trip.getCreatedAt());
    }

    static MemberResponse toMemberResponse(TripMember m) {
        User u = m.getUser();
        return new MemberResponse(m.getId(), m.getTrip().getId(), u.getId(), u.getUsername(), u.getDisplayName(),
                m.getRole(), m.getStatus(), m.getJoinedAt());
    }

    /** Mesma validação para POST e (mais tarde) PUT /trips/{tripId}. */
    static void validate(TripRequest body) {
        if (body == null)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required.");
        if (isBlank(body.title()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "title is required.");
        if (body.title().trim().length() > 100)
            throw new ApiException(HttpStatus.BAD_REQUEST, "title must have at most 100 characters.");
        if (isBlank(body.referenceLocation()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "referenceLocation is required.");
        if (body.startDate() == null || body.endDate() == null)
            throw new ApiException(HttpStatus.BAD_REQUEST, "startDate and endDate are required.");
        if (body.endDate().isBefore(body.startDate()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "endDate cannot be before startDate.");
        if (body.description() != null && body.description().length() > 2000)
            throw new ApiException(HttpStatus.BAD_REQUEST, "description must have at most 2000 characters.");
    }

    /** Código no formato do contrato (ex.: PRT-7KQ2), repetido até ser único. */
    private String newInviteCode() {
        String code;
        do {
            code = randomChars(3) + "-" + randomChars(4);
        } while (tripRepository.existsByInviteCode(code));
        return code;
    }

    private static String randomChars(int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        return sb.toString();
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
