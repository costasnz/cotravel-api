package pt.isec.pd.cotravel.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;
import pt.isec.pd.cotravel.exceptions.ApiException;
import pt.isec.pd.cotravel.services.RoundService;

@RestController
public class ProposalController implements ProposalOperations {

    private final RoundService roundService;

    public ProposalController(RoundService roundService) {
        this.roundService = roundService;
    }

    @Override
    public ResponseEntity<ProposalBatchResponse> saveProposals(@PathVariable String tripId, @PathVariable String roundId, @RequestBody ProposalBatchRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roundService.saveProposals(tripId, roundId, body)); // #27
    }

    @Override
    public ResponseEntity<ProposalListResponse> listProposals(@PathVariable String tripId, @PathVariable String roundId, @RequestParam(required = false) Integer batch) {
        return ResponseEntity.ok(roundService.listProposals(tripId, roundId, batch)); // #28
    }
}