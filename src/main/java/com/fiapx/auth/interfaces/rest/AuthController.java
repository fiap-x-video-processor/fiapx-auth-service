package com.fiapx.auth.interfaces.rest;

import com.fiapx.auth.application.usecase.jwks.GetJwksUseCase;
import com.fiapx.auth.application.usecase.login.AuthenticateUserInput;
import com.fiapx.auth.application.usecase.login.AuthenticateUserOutput;
import com.fiapx.auth.application.usecase.login.AuthenticateUserUseCase;
import com.fiapx.auth.application.usecase.register.RegisterUserInput;
import com.fiapx.auth.application.usecase.register.RegisterUserOutput;
import com.fiapx.auth.application.usecase.register.RegisterUserUseCase;
import com.fiapx.auth.application.usecase.user.GetUserProfileOutput;
import com.fiapx.auth.application.usecase.user.GetUserProfileUseCase;
import com.fiapx.auth.interfaces.rest.dto.ErrorResponse;
import com.fiapx.auth.interfaces.rest.dto.LoginRequest;
import com.fiapx.auth.interfaces.rest.dto.LoginResponse;
import com.fiapx.auth.interfaces.rest.dto.RegisterRequest;
import com.fiapx.auth.interfaces.rest.dto.RegisterResponse;
import com.fiapx.auth.interfaces.rest.dto.UserProfileResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

/**
 * REST API endpoints for Identity &amp; Access management.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "User registration, RS256 JWT login, and JWKS public key endpoints")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final AuthenticateUserUseCase authenticateUserUseCase;
    private final GetJwksUseCase getJwksUseCase;
    private final GetUserProfileUseCase getUserProfileUseCase;

    public AuthController(
            RegisterUserUseCase registerUserUseCase,
            AuthenticateUserUseCase authenticateUserUseCase,
            GetJwksUseCase getJwksUseCase,
            GetUserProfileUseCase getUserProfileUseCase) {
        this.registerUserUseCase = registerUserUseCase;
        this.authenticateUserUseCase = authenticateUserUseCase;
        this.getJwksUseCase = getJwksUseCase;
        this.getUserProfileUseCase = getUserProfileUseCase;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or domain rule violation",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Email already registered",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterUserOutput output = registerUserUseCase.execute(
                new RegisterUserInput(request.name(), request.email(), request.password()));
        RegisterResponse response = new RegisterResponse(
                output.id(),
                output.name(),
                output.email(),
                output.createdAt());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and issue an RS256 JWT access token")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authentication successful"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Invalid email or password",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthenticateUserOutput output = authenticateUserUseCase.execute(
                new AuthenticateUserInput(request.email(), request.password()));
        LoginResponse response = new LoginResponse(
                output.accessToken(),
                output.tokenType(),
                output.expiresIn(),
                new LoginResponse.UserSummary(output.userId(), output.name(), output.email()));
        return ResponseEntity.ok(response);
    }

    @GetMapping(value = "/.well-known/jwks.json", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Expose RSA public key set (JWKS) for local JWT validation by downstream services")
    @ApiResponse(responseCode = "200", description = "JWKS returned successfully")
    public ResponseEntity<Map<String, Object>> jwks() {
        return ResponseEntity.ok(getJwksUseCase.execute());
    }

    @GetMapping("/me")
    @Operation(
            summary = "Get current authenticated user profile",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User profile returned"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid JWT token")
    })
    public ResponseEntity<UserProfileResponse> me(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        GetUserProfileOutput output = getUserProfileUseCase.execute(userId);
        return ResponseEntity.ok(new UserProfileResponse(
                output.id(),
                output.name(),
                output.email(),
                output.createdAt()));
    }
}
