package com.bank.bank.infrastructure.driving.rest;

import com.bank.bank.domain.exception.ErrorResponse;
import com.bank.bank.domain.model.Client;
import com.bank.bank.domain.model.User;
import com.bank.bank.domain.usecase.CreateClient;
import com.bank.bank.domain.usecase.CreateUser;
import com.bank.bank.domain.usecase.FindUser;
import com.bank.bank.infrastructure.driving.rest.dto.AuthResponse;
import com.bank.bank.infrastructure.driving.rest.dto.LoginRequest;
import com.bank.bank.infrastructure.driving.rest.dto.RegisterRequest;
import com.bank.bank.infrastructure.driving.rest.security.JwtTokenService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final FindUser findUser;
    private final CreateUser createUser;
    private final CreateClient createClient;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final long jwtExpirationSeconds;

    public AuthController(
            FindUser findUser,
            CreateUser createUser,
            CreateClient createClient,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            @Value("${security.jwt.expiration-seconds}") long jwtExpirationSeconds
    ) {
        this.findUser = findUser;
        this.createUser = createUser;
        this.createClient = createClient;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.jwtExpirationSeconds = jwtExpirationSeconds;
    }

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        User existingUser = findUser.findUserByLogin(request.login());
        if (existingUser != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(
                    HttpStatus.CONFLICT.value(),
                    HttpStatus.CONFLICT.getReasonPhrase(),
                    "Ce login existe déjà",
                    LocalDateTime.now()
            ));
        }

        Client client = createClient.execute(request.firstName(), request.lastName());
        String password = passwordEncoder.encode(request.password());
        createUser.execute(request.login(), password, client.id().value());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Utilisateur créé avec succès"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        User user = findUser.findUserByLogin(request.login());

        if (user == null || !passwordEncoder.matches(request.password(), user.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(
                    HttpStatus.UNAUTHORIZED.value(),
                    HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                    "Login ou mot de passe incorrect",
                    LocalDateTime.now()
            ));
        }

        String token = jwtTokenService.generate(
                user.login(),
                Map.of("clientId", user.clientId())
        );

        ResponseCookie actionsPageCookie = ResponseCookie.from("actions_jwt", token)
                .httpOnly(true)
                .secure(httpRequest.isSecure())
                .sameSite("Lax")
                .path("/actions")
                .maxAge(Duration.ofSeconds(jwtExpirationSeconds))
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, actionsPageCookie.toString())
                .body(new AuthResponse(token, user.login(), user.clientId()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        ResponseCookie expiredActionsPageCookie = ResponseCookie.from("actions_jwt", "")
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .path("/actions")
                .maxAge(Duration.ZERO)
                .build();

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, expiredActionsPageCookie.toString())
                .build();
    }
}
