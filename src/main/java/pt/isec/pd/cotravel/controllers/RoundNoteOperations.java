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

/** O contrato (rotas + documentação Swagger). A lógica fica no RoundNoteController. */
@Tag(name = "Round notes", description = "Each member's private note for a round")
@RequestMapping("/api/v1")
public interface RoundNoteOperations {

    /** #24 */
    @Operation(summary = "Submit or update my private notes for the round")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not Found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Conflict", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/trips/{tripId}/rounds/{roundId}/notes/me")
    ResponseEntity<RoundNoteResponse> saveMyNote(@PathVariable String tripId, @PathVariable String roundId, @RequestBody RoundNoteRequest body);

    /** #25 */
    @Operation(summary = "Get my private notes for the round (to edit them)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not Found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/trips/{tripId}/rounds/{roundId}/notes/me")
    ResponseEntity<RoundNoteResponse> getMyNote(@PathVariable String tripId, @PathVariable String roundId);
}
