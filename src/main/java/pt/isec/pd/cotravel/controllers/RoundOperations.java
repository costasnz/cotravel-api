package pt.isec.pd.cotravel.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;

/** O contrato (rotas + documentação Swagger). A lógica fica no RoundController. */
@Tag(name = "Rounds", description = "Decision rounds: start, follow, cancel, LLM inputs and consolidation")
@RequestMapping("/api/v1")
public interface RoundOperations {

    /** #20 */
    @Operation(summary = "Start a decision round with the starting point (HOST only)")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Created"),
        @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not Found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Conflict", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/trips/{tripId}/rounds")
    ResponseEntity<RoundResponse> startRound(@PathVariable String tripId, @RequestBody StartRoundRequest body);

    /** #21 */
    @Operation(summary = "Get the active round and the submission/voting counters")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not Found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/trips/{tripId}/rounds/active")
    ResponseEntity<RoundResponse> getActiveRound(@PathVariable String tripId);

    /** #22 */
    @Operation(summary = "Get a round's details and status")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not Found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/trips/{tripId}/rounds/{roundId}")
    ResponseEntity<RoundResponse> getRound(@PathVariable String tripId, @PathVariable String roundId);

    /** #23 */
    @Operation(summary = "Cancel the ongoing round (HOST only)")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "No Content"),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not Found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Conflict", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "501", description = "Not implemented yet", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/trips/{tripId}/rounds/{roundId}")
    ResponseEntity<Void> cancelRound(@PathVariable String tripId, @PathVariable String roundId);

    /** #26 */
    @Operation(summary = "Get the aggregated, anonymous round data to generate proposals (HOST only)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not Found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Conflict", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/trips/{tripId}/rounds/{roundId}/inputs")
    ResponseEntity<RoundInputsResponse> getRoundInputs(@PathVariable String tripId, @PathVariable String roundId);

    /** #31 */
    @Operation(summary = "Tally the votes: the winner goes to the itinerary; with no winner the HOST asks for a new batch (HOST only)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not Found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Conflict", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/trips/{tripId}/rounds/{roundId}/consolidate")
    ResponseEntity<RoundResponse> consolidate(@PathVariable String tripId, @PathVariable String roundId, @RequestBody ConsolidateRequest body);
}
