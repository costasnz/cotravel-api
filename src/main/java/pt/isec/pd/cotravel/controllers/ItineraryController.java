package pt.isec.pd.cotravel.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;
import pt.isec.pd.cotravel.exceptions.ApiException;
import pt.isec.pd.cotravel.services.ItineraryService;

@RestController
public class ItineraryController implements ItineraryOperations {
    private final ItineraryService itineraryService;

    public ItineraryController(ItineraryService itineraryService) {
        this.itineraryService = itineraryService;
    }

    @Override
    public ResponseEntity<ItineraryListResponse> getItinerary(@PathVariable String tripId, @RequestParam(required = false) ItineraryStatus status) {
        return ResponseEntity.ok(itineraryService.list(tripId, status)); // #32
    }

    @Override
    public ResponseEntity<ItineraryItemResponse> updateActivityStatus(@PathVariable String tripId, @PathVariable String activityId, @RequestBody ItineraryStatusRequest body) {
        throw ApiException.notImplemented(); // #33
    }

    @Override
    public ResponseEntity<Void> deleteActivity(@PathVariable String tripId, @PathVariable String activityId) {
        throw ApiException.notImplemented(); // #34
    }
}
