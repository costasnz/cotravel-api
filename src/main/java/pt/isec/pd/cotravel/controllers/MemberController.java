package pt.isec.pd.cotravel.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;
import pt.isec.pd.cotravel.exceptions.ApiException;
import pt.isec.pd.cotravel.services.TripService;

@RestController
public class MemberController implements MemberOperations {
    private final TripService tripService;

    public MemberController(TripService tripService) {
        this.tripService = tripService;
    }

    @Override
    public ResponseEntity<MemberListResponse> listMembers(@PathVariable String tripId) {
        return ResponseEntity.ok(tripService.listMembers(tripId)); // #12
    }

    @Override
    public ResponseEntity<Void> leaveTrip(@PathVariable String tripId) {
        throw ApiException.notImplemented(); // #13
    }

    @Override
    public ResponseEntity<Void> removeMember(@PathVariable String tripId, @PathVariable String memberId) {
        throw ApiException.notImplemented(); // #14
    }

    @Override
    public ResponseEntity<TripRestrictions> getMyTripRestrictions(@PathVariable String tripId) {
        throw ApiException.notImplemented(); // #15
    }

    @Override
    public ResponseEntity<TripRestrictions> updateMyTripRestrictions(@PathVariable String tripId, @RequestBody TripRestrictions body) {
        throw ApiException.notImplemented(); // #16
    }
}
