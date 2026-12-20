package pt.isec.pd.cotravel.controllers;

import io.swagger.v3.oas.annotations.Operation;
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

/** O contrato (rotas + documentação Swagger). A lógica fica no AuthController. */
@Tag(name = "Authentication", description = "Register and log in (public endpoints)")
@RequestMapping("/api/v1")
public interface AuthOperations {

    /** #1 */
    @Operation(summary = "Register a new user account (optionally with initial profile restrictions)", security = {})
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Created"),
        @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Conflict", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/auth/register")
    ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest body);

    /** #2 */
    @Operation(summary = "Authenticate and get a JWT token", security = {})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "OK"),
        @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/auth/login")
    ResponseEntity<AuthResponse> login(Authentication authentication);
}
