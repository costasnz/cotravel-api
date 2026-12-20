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

/** O contrato (rotas + documentação Swagger). A lógica fica no InvitationController. */
@Tag(name = "Invitations", description = "Direct invitations by username")
@RequestMapping("/api/v1")
public interface InvitationOperations {

    /** #17 */
    @Operation(summary = "Invite a user by username (HOST only)")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Created"),
        @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not Found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Conflict", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "501", description = "Not implemented yet", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/trips/{tripId}/invitations")
    ResponseEntity<InvitationResponse> invite(@PathVariable String tripId, @RequestBody InvitationRequest body);

    /** #18 */
    @Operation(summary = "List the pending invitations I received")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "501", description = "Not implemented yet", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/me/invitations")
    ResponseEntity<InvitationListResponse> listMyInvitations();

    /** #19 */
    @Operation(summary = "Accept an invitation and join the trip")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not Found", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Conflict", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "501", description = "Not implemented yet", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/me/invitations/{invitationId}/accept")
    ResponseEntity<TripResponse> acceptInvitation(@PathVariable String invitationId);
}
