package pt.isec.pd.cotravel.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;
import pt.isec.pd.cotravel.exceptions.ApiException;
import pt.isec.pd.cotravel.services.RoundService;

@RestController
public class RoundNoteController implements RoundNoteOperations {

    private final RoundService roundService;

    public RoundNoteController(RoundService roundService) {
        this.roundService = roundService;
    }

    @Override
    public ResponseEntity<RoundNoteResponse> saveMyNote(@PathVariable String tripId, @PathVariable String roundId, @RequestBody RoundNoteRequest body) {
        return ResponseEntity.ok(roundService.saveMyNote(tripId, roundId, body)); // #24
    }

    @Override
    public ResponseEntity<RoundNoteResponse> getMyNote(@PathVariable String tripId, @PathVariable String roundId) {
        return ResponseEntity.ok(roundService.getMyNote(tripId, roundId)); // #25
    }
}
