package pt.isec.pd.cotravel.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.isec.pd.cotravel.entities.ItineraryItem;
import pt.isec.pd.cotravel.entities.ItineraryStatus;

import java.util.List;
import java.util.Optional;

public interface ItineraryItemRepository extends JpaRepository<ItineraryItem, String> {
    List<ItineraryItem> findByTripIdOrderByApprovedAtAsc(String tripId);
    List<ItineraryItem> findByTripIdAndStatusOrderByApprovedAtAsc(String tripId, ItineraryStatus status);
    Optional<ItineraryItem> findByIdAndTripId(String id, String tripId);
}
