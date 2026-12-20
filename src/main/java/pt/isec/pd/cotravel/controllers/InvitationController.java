package pt.isec.pd.cotravel.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;
import pt.isec.pd.cotravel.exceptions.ApiException;

@RestController
public class InvitationController implements InvitationOperations {

    @Override
    public ResponseEntity<InvitationResponse> invite(@PathVariable String tripId, @RequestBody InvitationRequest body) {
        throw ApiException.notImplemented(); // #17
    }

    @Override
    public ResponseEntity<InvitationListResponse> listMyInvitations() {
        throw ApiException.notImplemented(); // #18
    }

    @Override
    public ResponseEntity<TripResponse> acceptInvitation(@PathVariable String invitationId) {
        throw ApiException.notImplemented(); // #19
    }
}
