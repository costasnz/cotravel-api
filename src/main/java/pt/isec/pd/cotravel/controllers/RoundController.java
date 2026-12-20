package pt.isec.pd.cotravel.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;
import pt.isec.pd.cotravel.exceptions.ApiException;
import pt.isec.pd.cotravel.notificacoes.DifusorEventos;
import pt.isec.pd.cotravel.notificacoes.TipoEvento;
import pt.isec.pd.cotravel.services.RoundService;

@RestController
public class RoundController implements RoundOperations {

    private final RoundService roundService;
    private final DifusorEventos difusor;

    public RoundController(RoundService roundService, DifusorEventos difusor) {
        this.roundService = roundService;
        this.difusor = difusor;
    }

    @Override
    public ResponseEntity<RoundResponse> startRound(@PathVariable String tripId, @RequestBody StartRoundRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roundService.startRound(tripId, body)); // #20
        }

    @Override
    public ResponseEntity<RoundResponse> getActiveRound(@PathVariable String tripId) {
        return ResponseEntity.ok(roundService.getActiveRound(tripId)); // #21
    }

    @Override
    public ResponseEntity<RoundResponse> getRound(@PathVariable String tripId, @PathVariable String roundId) {
        return ResponseEntity.ok(roundService.getRound(tripId, roundId)); // #22
    }

    @Override
    public ResponseEntity<Void> cancelRound(@PathVariable String tripId, @PathVariable String roundId) {
        throw ApiException.notImplemented(); // #23 (501 na Release 1)
    }

    @Override
    public ResponseEntity<RoundInputsResponse> getRoundInputs(@PathVariable String tripId, @PathVariable String roundId) {
        return ResponseEntity.ok(roundService.getRoundInputs(tripId, roundId)); // #26
    }

    @Override
    public ResponseEntity<RoundResponse> consolidate(@PathVariable String tripId, @PathVariable String roundId, @RequestBody ConsolidateRequest body) {
        RoundResponse round = roundService.consolidate(tripId, roundId, body); // #31
        // Sem vencedora, o winnerProposalId() vem a null. O texto diz qual dos casos foi.
        String resultado = round.winnerProposalId() == null ? "Não houve vencedora" : "Vencedora " + round.winnerProposalId();
        String detalhe = "ronda " + round.id() + " da viagem " + round.tripId() + ": " + resultado;
        difusor.publicarSucesso(TipoEvento.CONSOLIDAR_VOTACAO, detalhe);   // avisa (corre sempre, com ou sem vencedora)
        return ResponseEntity.ok(round);
    }
}
