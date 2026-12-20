package pt.isec.pd.cotravel.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pt.isec.pd.cotravel.dto.*;
import pt.isec.pd.cotravel.entities.*;

/** O contrato (rotas + documentação Swagger). A lógica fica no MeController. */
@Tag(name = "Users", description = "The authenticated user's profile")
@RequestMapping("/api/v1")
public interface MeOperations {

    /** #3 */
    @Operation(summary = "Get the authenticated user's profile")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/me")
    ResponseEntity<UserResponse> getMe(@Parameter(hidden = true) Authentication authentication);

    /** #4 */
    @Operation(summary = "Get the user's permanent profile restrictions")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "501", description = "Not implemented yet", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/me/restrictions")
    ResponseEntity<ProfileRestrictions> getMyRestrictions();

    /** #5 */
    @Operation(summary = "Save, update or clear the permanent profile restrictions")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "501", description = "Not implemented yet", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/me/restrictions")
    ResponseEntity<ProfileRestrictions> updateMyRestrictions(@RequestBody ProfileRestrictions body);
}
