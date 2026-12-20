package pt.isec.pd.cotravel.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;
import pt.isec.pd.cotravel.exceptions.ApiException;
import pt.isec.pd.cotravel.notificacoes.DifusorEventos;
import pt.isec.pd.cotravel.notificacoes.TipoEvento;
import pt.isec.pd.cotravel.services.TripService;

@RestController
public class TripController implements TripOperations {
    private final TripService tripService;
    private final DifusorEventos difusor;

    public TripController(TripService tripService, DifusorEventos difusor) {
        this.tripService = tripService;
        this.difusor = difusor;
    }

    @Override
    public ResponseEntity<TripListResponse> listTrips() {
        return ResponseEntity.ok(tripService.listMyTrips()); // #6
    }

    @Override
    public ResponseEntity<TripResponse> createTrip(@RequestBody TripRequest body) {
        TripResponse trip = tripService.create(body); // #7
        difusor.publicarSucesso(TipoEvento.CRIAR_VIAGEM, "viagem " + trip.id() + " (" + trip.title() + ")");
        return ResponseEntity.status(HttpStatus.CREATED).body(trip);
    }

    @Override
    public ResponseEntity<TripResponse> getTrip(@PathVariable String tripId) {
        return ResponseEntity.ok(tripService.get(tripId)); // #8
    }

    @Override
    public ResponseEntity<TripResponse> updateTrip(@PathVariable String tripId, @RequestBody TripRequest body) {
        throw ApiException.notImplemented(); // #9
    }

    @Override
    public ResponseEntity<Void> deleteTrip(@PathVariable String tripId) {
        throw ApiException.notImplemented(); // #10
    }

    @Override
    public ResponseEntity<TripResponse> joinTrip(@RequestBody JoinTripRequest body) {
        TripResponse trip = tripService.join(body); // #11
        difusor.publicarSucesso(TipoEvento.ENTRAR_VIAGEM, "viagem " + trip.id() + " (" + trip.title() + ")");   // avisa que entrou na viagem
        return ResponseEntity.ok(trip);
    }
}
