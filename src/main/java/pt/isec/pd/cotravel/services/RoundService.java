package pt.isec.pd.cotravel.services;

import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;
import pt.isec.pd.cotravel.exceptions.ApiException;
import pt.isec.pd.cotravel.repositories.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoundService {

    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;
    private final RoundRepository roundRepository;
    private final RoundNoteRepository roundNoteRepository;
    private final ProposalRepository proposalRepository;
    private final BallotRepository ballotRepository;
    private final VoteRepository voteRepository;
    private final ItineraryItemRepository itineraryItemRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    public RoundService(TripRepository tripRepository,
                        TripMemberRepository tripMemberRepository,
                        RoundRepository roundRepository,
                        RoundNoteRepository roundNoteRepository,
                        ProposalRepository proposalRepository,
                        BallotRepository ballotRepository,
                        VoteRepository voteRepository,
                        ItineraryItemRepository itineraryItemRepository,
                        UserRepository userRepository,
                        EntityManager entityManager) {
        this.tripRepository = tripRepository;
        this.tripMemberRepository = tripMemberRepository;
        this.roundRepository = roundRepository;
        this.roundNoteRepository = roundNoteRepository;
        this.proposalRepository = proposalRepository;
        this.ballotRepository = ballotRepository;
        this.voteRepository = voteRepository;
        this.itineraryItemRepository = itineraryItemRepository;
        this.userRepository = userRepository;
        this.entityManager = entityManager;
    }

    // =========================================================================
    // HELPERS DE AUTENTICAÇÃO, MEMBROS E CONVERSÃO DTO
    // =========================================================================

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Authentication required.");
        }
        String subject = auth.getName();
        return userRepository.findByEmail(subject)
                .or(() -> userRepository.findById(subject))
                .or(() -> userRepository.findByUsername(subject))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
    }

    private Trip getTripOr404(String tripId) {
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Trip not found."));
    }

    private TripMember getActiveMemberOr403(String tripId, User user) {
        TripMember member = tripMemberRepository.findByTripIdAndUserId(tripId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "You are not a member of this trip."));
        if (!member.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You are not an active member of this trip.");
        }
        return member;
    }

    private TripMember getHostOr403(String tripId, User user) {
        TripMember member = getActiveMemberOr403(tripId, user);
        if (!member.isHost()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the trip HOST can perform this action.");
        }
        return member;
    }

    private Round getRoundOr404(String tripId, String roundId) {
        return roundRepository.findByIdAndTripId(roundId, tripId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Round not found in this trip."));
    }

    private int getCurrentBatchNumber(String roundId) {
        return proposalRepository.findFirstByRoundIdOrderByBatchNumberDesc(roundId)
                .map(Proposal::getBatchNumber)
                .orElse(0);
    }

    private RoundResponse toRoundResponse(Round round) {
        String tripId = round.getTrip().getId();
        int memberCount = (int) tripMemberRepository.countByTripIdAndStatus(tripId, MemberStatus.ACTIVE);
        int notesSubmittedCount = (int) roundNoteRepository.countByRoundId(round.getId());

        int currentBatch = getCurrentBatchNumber(round.getId());
        int readyCount = currentBatch > 0
                ? (int) ballotRepository.countByRoundIdAndBatchNumberAndReadyTrue(round.getId(), currentBatch)
                : 0;

        String winnerProposalId = proposalRepository.findFirstByRoundIdAndStatus(round.getId(), ProposalStatus.APPROVED)
                .map(Proposal::getId)
                .orElse(null);

        return new RoundResponse(
                round.getId(),
                tripId,
                round.getRoundNumber(),
                round.getStatus(),
                round.getStartingLocationType(),
                round.getStartingLocationValue(),
                memberCount,
                notesSubmittedCount,
                readyCount,
                round.getDeadlockDiagnosis(),
                winnerProposalId,
                round.getVersion(),
                round.getCreatedAt()
        );
    }

    private ProposalResponse toProposalResponse(Proposal proposal, boolean showResults) {
        VoteResult result = null;
        if (showResults && proposal.getStatus() != ProposalStatus.OPEN) {
            int approve = (int) voteRepository.countByProposalIdAndValue(proposal.getId(), VoteValue.APPROVE);
            int reject = (int) voteRepository.countByProposalIdAndValue(proposal.getId(), VoteValue.REJECT);
            int abstain = (int) voteRepository.countByProposalIdAndValue(proposal.getId(), VoteValue.ABSTAIN);
            result = new VoteResult(approve, reject, abstain);
        }

        return new ProposalResponse(
                proposal.getId(),
                proposal.getRound().getId(),
                proposal.getBatchNumber(),
                proposal.getTitle(),
                proposal.getDescription(),
                proposal.getEstimatedCostPerPerson(),
                proposal.getTravelTimeMinutes(),
                proposal.getTransportMode(),
                proposal.getJustification(),
                proposal.getStatus(),
                result
        );
    }

    // =========================================================================
    // #20 POST /trips/{tripId}/rounds
    // =========================================================================
    @Transactional
    public RoundResponse startRound(String tripId, StartRoundRequest body) {
        User user = getCurrentUser();
        Trip trip = getTripOr404(tripId);
        getHostOr403(tripId, user);

        if (body == null || body.startingLocationType() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "startingLocationType is required.");
        }

        String locationValue;
        if (body.startingLocationType() == StartingLocationType.TRIP_CENTER) {
            locationValue = trip.getReferenceLocation();
        } else {
            if (body.startingLocationValue() == null || body.startingLocationValue().isBlank()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "startingLocationValue is required for GPS or MANUAL.");
            }
            locationValue = body.startingLocationValue().trim();
        }

        long activeMembers = tripMemberRepository.countByTripIdAndStatus(tripId, MemberStatus.ACTIVE);
        if (activeMembers < 2) {
            throw new ApiException(HttpStatus.CONFLICT, "At least 2 active members are required to start a round.");
        }

        Optional<Round> existingActive = roundRepository.findFirstByTripIdAndStatusIn(
                tripId, List.of(RoundStatus.COLLECTING_NOTES, RoundStatus.OPEN_VOTING));
        if (existingActive.isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Another round is already active for this trip.");
        }

        int nextRoundNumber = (int) roundRepository.countByTripId(tripId) + 1;
        Round round = new Round(trip, nextRoundNumber, body.startingLocationType(), locationValue);
        round = roundRepository.save(round);

        return toRoundResponse(round);
    }

    // =========================================================================
    // #21 GET /trips/{tripId}/rounds/active
    // =========================================================================
    @Transactional(readOnly = true)
    public RoundResponse getActiveRound(String tripId) {
        User user = getCurrentUser();
        getTripOr404(tripId);
        getActiveMemberOr403(tripId, user);

        Round activeRound = roundRepository.findFirstByTripIdAndStatusIn(
                        tripId, List.of(RoundStatus.COLLECTING_NOTES, RoundStatus.OPEN_VOTING))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No active round found for this trip."));

        return toRoundResponse(activeRound);
    }

    // =========================================================================
    // #22 GET /trips/{tripId}/rounds/{roundId}
    // =========================================================================
    @Transactional(readOnly = true)
    public RoundResponse getRound(String tripId, String roundId) {
        User user = getCurrentUser();
        getTripOr404(tripId);
        getActiveMemberOr403(tripId, user);

        Round round = getRoundOr404(tripId, roundId);
        return toRoundResponse(round);
    }

    // =========================================================================
    // #24 PUT /trips/{tripId}/rounds/{roundId}/notes/me
    // =========================================================================
    @Transactional
    public RoundNoteResponse saveMyNote(String tripId, String roundId, RoundNoteRequest body) {
        User user = getCurrentUser();
        getTripOr404(tripId);
        TripMember member = getActiveMemberOr403(tripId, user);
        Round round = getRoundOr404(tripId, roundId);

        if (round.getStatus() != RoundStatus.COLLECTING_NOTES) {
            throw new ApiException(HttpStatus.CONFLICT, "Notes can only be submitted while round is COLLECTING_NOTES.");
        }

        if (body != null && body.contextualNotes() != null && body.contextualNotes().length() > 1000) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "contextualNotes cannot exceed 1000 characters.");
        }

        RoundNote note = roundNoteRepository.findByRoundIdAndMemberId(roundId, member.getId())
                .orElseGet(() -> new RoundNote(round, member));

        note.setContextualNotes(body != null && body.contextualNotes() != null ? body.contextualNotes() : "");
        note.setApplyProfileRestrictions(body == null || body.applyProfileRestrictions() == null || body.applyProfileRestrictions());
        note.setApplyTripRestrictions(body == null || body.applyTripRestrictions() == null || body.applyTripRestrictions());

        note = roundNoteRepository.save(note);

        return new RoundNoteResponse(
                note.getId(),
                roundId,
                note.getContextualNotes(),
                note.isApplyProfileRestrictions(),
                note.isApplyTripRestrictions(),
                note.getSubmittedAt()
        );
    }

    // =========================================================================
    // #25 GET /trips/{tripId}/rounds/{roundId}/notes/me
    // =========================================================================
    @Transactional(readOnly = true)
    public RoundNoteResponse getMyNote(String tripId, String roundId) {
        User user = getCurrentUser();
        getTripOr404(tripId);
        TripMember member = getActiveMemberOr403(tripId, user);
        getRoundOr404(tripId, roundId);

        RoundNote note = roundNoteRepository.findByRoundIdAndMemberId(roundId, member.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "You have not submitted a note for this round."));

        return new RoundNoteResponse(
                note.getId(),
                roundId,
                note.getContextualNotes(),
                note.isApplyProfileRestrictions(),
                note.isApplyTripRestrictions(),
                note.getSubmittedAt()
        );
    }

    // =========================================================================
    // #26 GET /trips/{tripId}/rounds/{roundId}/inputs
    // =========================================================================
    @Transactional(readOnly = true)
    public RoundInputsResponse getRoundInputs(String tripId, String roundId) {
        User user = getCurrentUser();
        Trip trip = getTripOr404(tripId);
        getHostOr403(tripId, user);
        Round round = getRoundOr404(tripId, roundId);

        // Só é permitido em COLLECTING_NOTES ou em OPEN_VOTING após consolidação sem vencedor
        boolean waitingForFirstBatch = round.getStatus() == RoundStatus.COLLECTING_NOTES;
        boolean waitingForNewBatchAfterNoWinner = round.getStatus() == RoundStatus.OPEN_VOTING
                && !proposalRepository.findByRoundIdAndBatchNumber(roundId, getCurrentBatchNumber(roundId)).isEmpty()
                && proposalRepository.findByRoundIdAndBatchNumber(roundId, getCurrentBatchNumber(roundId))
                .stream().allMatch(p -> p.getStatus() == ProposalStatus.REJECTED);

        if (!waitingForFirstBatch && !waitingForNewBatchAfterNoWinner) {
            throw new ApiException(HttpStatus.CONFLICT, "Round is not currently waiting for a proposal batch.");
        }

        List<TripMember> activeMembers = tripMemberRepository.findByTripIdAndStatusOrderByJoinedAtAsc(tripId, MemberStatus.ACTIVE);
        List<RoundNote> notes = roundNoteRepository.findByRoundId(roundId);

        if (notes.size() < activeMembers.size()) {
            throw new ApiException(HttpStatus.CONFLICT, "Not all active members have submitted their notes yet.");
        }

        Map<String, RoundNote> notesByMemberId = notes.stream()
                .collect(Collectors.toMap(n -> n.getMember().getId(), n -> n));

        List<MemberRestrictions> anonymizedRestrictions = new ArrayList<>();
        for (TripMember m : activeMembers) {
            RoundNote note = notesByMemberId.get(m.getId());
            if (note == null) {
                throw new ApiException(HttpStatus.CONFLICT, "Missing note from an active member.");
            }
            String profileRes = note.isApplyProfileRestrictions() ? m.getUser().getGeneralRestrictions() : null;
            String tripRes = note.isApplyTripRestrictions() ? m.getTripRestrictions() : null;
            String contextNote = note.getContextualNotes();

            anonymizedRestrictions.add(new MemberRestrictions(profileRes, tripRes, contextNote));
        }

        // Baralhar para garantir anonimização (ordem aleatória)
        Collections.shuffle(anonymizedRestrictions);

        List<String> rejectedTitles = proposalRepository.findByRoundIdAndStatus(roundId, ProposalStatus.REJECTED)
                .stream()
                .map(Proposal::getTitle)
                .distinct()
                .toList();

        return new RoundInputsResponse(
                round.getRoundNumber(),
                new StartingLocation(round.getStartingLocationType(), round.getStartingLocationValue()),
                trip.getReferenceLocation(),
                activeMembers.size(),
                anonymizedRestrictions,
                rejectedTitles
        );
    }

    // =========================================================================
    // #27 POST /trips/{tripId}/rounds/{roundId}/proposals
    // =========================================================================
    @Transactional
    public ProposalBatchResponse saveProposals(String tripId, String roundId, ProposalBatchRequest body) {
        User user = getCurrentUser();
        getTripOr404(tripId);
        getHostOr403(tripId, user);
        Round round = getRoundOr404(tripId, roundId);

        int currentBatch = getCurrentBatchNumber(roundId);
        boolean waitingForFirstBatch = round.getStatus() == RoundStatus.COLLECTING_NOTES;
        boolean waitingForNewBatchAfterNoWinner = round.getStatus() == RoundStatus.OPEN_VOTING
                && currentBatch > 0
                && proposalRepository.findByRoundIdAndBatchNumber(roundId, currentBatch)
                .stream().allMatch(p -> p.getStatus() == ProposalStatus.REJECTED);

        if (!waitingForFirstBatch && !waitingForNewBatchAfterNoWinner) {
            throw new ApiException(HttpStatus.CONFLICT, "Round is not waiting for a new batch of proposals.");
        }

        long activeMembersCount = tripMemberRepository.countByTripIdAndStatus(tripId, MemberStatus.ACTIVE);
        long notesCount = roundNoteRepository.countByRoundId(roundId);
        if (notesCount < activeMembersCount) {
            throw new ApiException(HttpStatus.CONFLICT, "Every active member must submit a note before saving proposals.");
        }

        boolean hasDiagnosis = body != null && body.deadlockDiagnosis() != null && !body.deadlockDiagnosis().isBlank();
        List<ProposalRequest> reqProposals = (body != null && body.proposals() != null) ? body.proposals() : List.of();

        int nextBatchNumber = currentBatch + 1;

        // Caso Deadlock: apenas diagnóstico e sem propostas -> cancela a ronda
        if (hasDiagnosis && reqProposals.isEmpty()) {
            round.setDeadlockDiagnosis(body.deadlockDiagnosis().trim());
            round.setStatus(RoundStatus.CANCELED);
            roundRepository.save(round);

            return new ProposalBatchResponse(
                    round.getStatus(),
                    nextBatchNumber,
                    round.getDeadlockDiagnosis(),
                    List.of()
            );
        }

        // Caso Normal: 3 a 4 propostas válidas
        if (reqProposals.size() < 3 || reqProposals.size() > 4) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A batch must contain between 3 and 4 proposals (or a deadlockDiagnosis with 0 proposals).");
        }

        List<Proposal> savedProposals = new ArrayList<>();
        for (ProposalRequest pr : reqProposals) {
            if (pr.title() == null || pr.title().isBlank()
                    || pr.description() == null || pr.description().isBlank()
                    || pr.justification() == null || pr.justification().isBlank()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Each proposal requires title, description, and justification.");
            }
            if (pr.estimatedCostPerPerson() != null && pr.estimatedCostPerPerson().compareTo(BigDecimal.ZERO) < 0) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "estimatedCostPerPerson cannot be negative.");
            }
            if (pr.travelTimeMinutes() != null && pr.travelTimeMinutes() < 0) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "travelTimeMinutes cannot be negative.");
            }

            Proposal proposal = new Proposal(
                    round,
                    nextBatchNumber,
                    pr.title().trim(),
                    pr.description().trim(),
                    pr.estimatedCostPerPerson(),
                    pr.travelTimeMinutes(),
                    pr.transportMode(),
                    pr.justification().trim()
            );
            savedProposals.add(proposalRepository.save(proposal));
        }

        round.setStatus(RoundStatus.OPEN_VOTING);
        roundRepository.save(round);

        List<ProposalResponse> responseDtos = savedProposals.stream()
                .map(p -> toProposalResponse(p, false))
                .toList();

        return new ProposalBatchResponse(
                round.getStatus(),
                nextBatchNumber,
                null,
                responseDtos
        );
    }

    // =========================================================================
    // #28 GET /trips/{tripId}/rounds/{roundId}/proposals
    // =========================================================================
    @Transactional(readOnly = true)
    public ProposalListResponse listProposals(String tripId, String roundId, Integer batch) {
        User user = getCurrentUser();
        getTripOr404(tripId);
        getActiveMemberOr403(tripId, user);
        Round round = getRoundOr404(tripId, roundId);

        int targetBatch;
        if (batch != null) {
            if (batch <= 0) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Query parameter 'batch' must be a positive integer.");
            }
            targetBatch = batch;
        } else {
            targetBatch = getCurrentBatchNumber(roundId);
        }

        if (targetBatch == 0) {
            return new ProposalListResponse(0, round.getDeadlockDiagnosis(), List.of());
        }

        List<Proposal> proposals = proposalRepository.findByRoundIdAndBatchNumber(roundId, targetBatch);
        List<ProposalResponse> dtos = proposals.stream()
                .map(p -> toProposalResponse(p, true))
                .toList();

        return new ProposalListResponse(
                targetBatch,
                round.getDeadlockDiagnosis(),
                dtos
        );
    }

    // =========================================================================
    // #29 PUT /trips/{tripId}/rounds/{roundId}/votes/me
    // =========================================================================
    @Transactional
    public BallotResponse saveMyBallot(String tripId, String roundId, BallotRequest body) {
        User user = getCurrentUser();
        getTripOr404(tripId);
        TripMember member = getActiveMemberOr403(tripId, user);
        Round round = getRoundOr404(tripId, roundId);

        if (round.getStatus() != RoundStatus.OPEN_VOTING) {
            throw new ApiException(HttpStatus.CONFLICT, "Voting is only allowed when round status is OPEN_VOTING.");
        }

        int currentBatch = getCurrentBatchNumber(roundId);
        List<Proposal> batchProposals = proposalRepository.findByRoundIdAndBatchNumber(roundId, currentBatch);
        if (batchProposals.isEmpty() || batchProposals.stream().noneMatch(p -> p.getStatus() == ProposalStatus.OPEN)) {
            throw new ApiException(HttpStatus.CONFLICT, "There is no open batch of proposals available for voting.");
        }

        Ballot ballot = ballotRepository.findByRoundIdAndMemberIdAndBatchNumber(roundId, member.getId(), currentBatch)
                .orElseGet(() -> new Ballot(round, member, currentBatch));

        if (ballot.isReady()) {
            throw new ApiException(HttpStatus.CONFLICT, "Your ballot is already READY and locked.");
        }

        Map<String, Proposal> proposalMap = batchProposals.stream()
                .collect(Collectors.toMap(Proposal::getId, p -> p));

        List<pt.isec.pd.cotravel.dto.Vote> incomingVotes = (body != null && body.votes() != null) ? body.votes() : List.of();
        boolean markReady = body != null && Boolean.TRUE.equals(body.ready());

        Set<String> votedProposalIds = new HashSet<>();
        for (pt.isec.pd.cotravel.dto.Vote v : incomingVotes) {
            if (v.proposalId() == null || !proposalMap.containsKey(v.proposalId())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown proposalId in votes: " + v.proposalId());
            }
            if (v.vote() == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Vote value must be APPROVE, REJECT, or ABSTAIN.");
            }
            if (!votedProposalIds.add(v.proposalId())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Duplicate vote for proposalId: " + v.proposalId());
            }
            ballot.replaceVote(proposalMap.get(v.proposalId()), v.vote());
        }

        if (markReady && votedProposalIds.size() < proposalMap.size()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "All proposals in the batch must be voted on before setting ready = true.");
        }

        ballot.setReady(markReady);
        ballot = ballotRepository.save(ballot);

        List<pt.isec.pd.cotravel.dto.Vote> responseVotes = ballot.getVotes().stream()
                .map(v -> new pt.isec.pd.cotravel.dto.Vote(v.getProposal().getId(), v.getValue()))
                .toList();

        return new BallotResponse(
                roundId,
                currentBatch,
                ballot.isReady(),
                responseVotes,
                ballot.getUpdatedAt()
        );
    }

    // =========================================================================
    // #30 GET /trips/{tripId}/rounds/{roundId}/votes/me
    // =========================================================================
    @Transactional(readOnly = true)
    public BallotResponse getMyBallot(String tripId, String roundId) {
        User user = getCurrentUser();
        getTripOr404(tripId);
        TripMember member = getActiveMemberOr403(tripId, user);
        getRoundOr404(tripId, roundId);

        int currentBatch = getCurrentBatchNumber(roundId);
        if (currentBatch == 0) {
            return new BallotResponse(roundId, 0, false, List.of(), null);
        }

        Optional<Ballot> optBallot = ballotRepository.findByRoundIdAndMemberIdAndBatchNumber(roundId, member.getId(), currentBatch);
        if (optBallot.isEmpty()) {
            return new BallotResponse(roundId, currentBatch, false, List.of(), null);
        }

        Ballot ballot = optBallot.get();
        List<pt.isec.pd.cotravel.dto.Vote> responseVotes = ballot.getVotes().stream()
                .map(v -> new pt.isec.pd.cotravel.dto.Vote(v.getProposal().getId(), v.getValue()))
                .toList();

        return new BallotResponse(
                roundId,
                currentBatch,
                ballot.isReady(),
                responseVotes,
                ballot.getUpdatedAt()
        );
    }

    // =========================================================================
    // #31 POST /trips/{tripId}/rounds/{roundId}/consolidate
    // =========================================================================
    @Transactional
    public RoundResponse consolidate(String tripId, String roundId, ConsolidateRequest body) {
        User user = getCurrentUser();
        Trip trip = getTripOr404(tripId);
        getHostOr403(tripId, user);
        Round round = getRoundOr404(tripId, roundId);

        if (body == null || body.version() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "version is required for optimistic locking.");
        }

        if (round.getVersion() != body.version()) {
            throw new ApiException(HttpStatus.CONFLICT, "Outdated round version. Someone modified the round first.");
        }

        if (round.getStatus() != RoundStatus.OPEN_VOTING) {
            throw new ApiException(HttpStatus.CONFLICT, "Round must be in OPEN_VOTING status to consolidate.");
        }

        int currentBatch = getCurrentBatchNumber(roundId);
        long activeMembersCount = tripMemberRepository.countByTripIdAndStatus(tripId, MemberStatus.ACTIVE);
        long readyBallotsCount = ballotRepository.countByRoundIdAndBatchNumberAndReadyTrue(roundId, currentBatch);

        if (readyBallotsCount < activeMembersCount) {
            throw new ApiException(HttpStatus.CONFLICT, "Not all active members have marked their ballot as READY.");
        }

        List<Proposal> batchProposals = proposalRepository.findByRoundIdAndBatchNumber(roundId, currentBatch);

        // Regra do contrato v3.0.1:
        // Vence quem tiver approve > reject; entre esses, o maior número de approve.
        // Se ninguém cumprir ou houver empate no topo, não há vencedor.
        Proposal winner = null;
        long maxApprove = -1;
        boolean tieAtTop = false;

        for (Proposal p : batchProposals) {
            long approve = voteRepository.countByProposalIdAndValue(p.getId(), VoteValue.APPROVE);
            long reject = voteRepository.countByProposalIdAndValue(p.getId(), VoteValue.REJECT);

            if (approve > reject) {
                if (approve > maxApprove) {
                    maxApprove = approve;
                    winner = p;
                    tieAtTop = false;
                } else if (approve == maxApprove) {
                    tieAtTop = true;
                }
            }
        }

        try {
            if (winner != null && !tieAtTop) {
                // Há vencedor -> aprova vencedora, rejeita restantes, conclui ronda e cria ItineraryItem
                for (Proposal p : batchProposals) {
                    if (p.getId().equals(winner.getId())) {
                        p.setStatus(ProposalStatus.APPROVED);
                    } else {
                        p.setStatus(ProposalStatus.REJECTED);
                    }
                    proposalRepository.save(p);
                }

                round.setStatus(RoundStatus.COMPLETED);
                roundRepository.saveAndFlush(round);

                ItineraryItem item = new ItineraryItem(
                        trip,
                        winner
                );
                itineraryItemRepository.save(item);
            } else {
                // Sem vencedor -> todas ficam REJECTED, ronda permanece em OPEN_VOTING para nova leva
                for (Proposal p : batchProposals) {
                    p.setStatus(ProposalStatus.REJECTED);
                    proposalRepository.save(p);
                }
                // Força incremento de versão na ronda ao consolidar sem vencedor
                entityManager.lock(round, jakarta.persistence.LockModeType.OPTIMISTIC_FORCE_INCREMENT);
                roundRepository.saveAndFlush(round);
            }
        } catch (OptimisticLockException | ObjectOptimisticLockingFailureException e) {
            throw new ApiException(HttpStatus.CONFLICT, "Concurrent modification detected during consolidation.");
        }

        return toRoundResponse(round);
    }
}