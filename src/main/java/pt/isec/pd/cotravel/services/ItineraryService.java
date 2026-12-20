package pt.isec.pd.cotravel.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.isec.pd.cotravel.dto.ItineraryItemResponse;
import pt.isec.pd.cotravel.dto.ItineraryListResponse;
import pt.isec.pd.cotravel.entities.ItineraryItem;
import pt.isec.pd.cotravel.entities.ItineraryStatus;
import pt.isec.pd.cotravel.entities.Proposal;
import pt.isec.pd.cotravel.entities.Trip;
import pt.isec.pd.cotravel.repositories.ItineraryItemRepository;

import java.util.List;

/** Itinerário da viagem (#32). Os itens são criados pelo consolidar da ronda. */
@Service
public class ItineraryService {
    private final ItineraryItemRepository itineraryRepository;
    private final TripService tripService;
    private final CurrentUserService currentUser;

    public ItineraryService(ItineraryItemRepository itineraryRepository, TripService tripService,
                            CurrentUserService currentUser) {
        this.itineraryRepository = itineraryRepository;
        this.tripService = tripService;
        this.currentUser = currentUser;
    }

    /** #32 GET /trips/{tripId}/itinerary — por ordem de aprovação; status opcional (PENDING/COMPLETED). */
    @Transactional(readOnly = true)
    public ItineraryListResponse list(String tripId, ItineraryStatus status) {
        Trip trip = tripService.requireTrip(tripId);
        tripService.requireActiveMember(trip, currentUser.get());
        List<ItineraryItem> items = status == null
                ? itineraryRepository.findByTripIdOrderByApprovedAtAsc(trip.getId())
                : itineraryRepository.findByTripIdAndStatusOrderByApprovedAtAsc(trip.getId(), status);
        return new ItineraryListResponse(items.stream().map(ItineraryService::toResponse).toList());
    }

    /** Público para o RoundService devolver o item criado ao consolidar, se precisar. */
    public static ItineraryItemResponse toResponse(ItineraryItem item) {
        Proposal p = item.getProposal(); // título, descrição e custo vêm da proposta vencedora
        return new ItineraryItemResponse(item.getId(), item.getTrip().getId(), p.getId(),
                p.getRound().getRoundNumber(), p.getTitle(), p.getDescription(), p.getEstimatedCostPerPerson(),
                item.getStatus(), item.getApprovedAt(), item.getCompletedAt(), item.getVersion());
    }
}
