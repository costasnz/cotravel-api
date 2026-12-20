package pt.isec.pd.cotravel.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;
import pt.isec.pd.cotravel.exceptions.ApiException;
import pt.isec.pd.cotravel.services.RoundService;

@RestController
public class BallotController implements BallotOperations {

    private final RoundService roundService;

    public BallotController(RoundService roundService) {
        this.roundService = roundService;
    }

    @Override
    public ResponseEntity<BallotResponse> saveMyBallot(@PathVariable String tripId, @PathVariable String roundId, @RequestBody BallotRequest body) {
        return ResponseEntity.ok(roundService.saveMyBallot(tripId, roundId, body)); // #29
    }

    @Override
    public ResponseEntity<BallotResponse> getMyBallot(@PathVariable String tripId, @PathVariable String roundId) {
        return ResponseEntity.ok(roundService.getMyBallot(tripId, roundId)); // #30
    }
}
