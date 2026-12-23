package com.belsemerch.mailing.web.controller;

import com.belsemerch.mailing.exception.notFound.NotFoundException;
import com.belsemerch.mailing.persistence.entity.SystemPermission;
import com.belsemerch.mailing.service.dto.LoginRequest;
import com.belsemerch.mailing.service.dto.SessionProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AccountStatusUserDetailsChecker;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;
import com.belsemerch.mailing.service.JwtService;
import com.belsemerch.mailing.service.RefreshTokenService;
import com.belsemerch.mailing.persistence.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;

import java.security.Principal;
import java.time.Duration;
import java.time.Instant;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final UserDetailsService userDetailsService;

    @Value("${refresh-token.cookie-secure:true}")
    private boolean cookieSecure;

    @PostMapping(
            value="/login",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, String>> login(
            @RequestBody LoginRequest request
    ) {
        //System.out.println("ENTRO AL LOGIN");
        if (request.email() == null || request.email().isBlank()
                || request.password() == null || request.password().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message", "Email and password are required"
                    ));
        }

        try {
            var authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            request.email(),
                            request.password()
                    )
            );

            String token = jwtService.generateToken(authentication);

            var user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() ->
                            new IllegalStateException("Authenticated user not found")
                    );

            var refreshToken = refreshTokenService.createSession(user);

            var cookie = ResponseCookie
                    .from("refresh_token", refreshToken.value())
                    .httpOnly(true)
                    .secure(cookieSecure)
                    .sameSite("Strict")
                    .path("/api/v1/auth")
                    .maxAge(
                            Duration.between(
                                    Instant.now(),
                                    refreshToken.expiresAt()
                            )
                    )
                    .build();

            return ResponseEntity.ok()
                    .header(HttpHeaders.CACHE_CONTROL, "no-store")
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(
                            Map.of(
                                    "accessToken", token,
                                    "tokenType", "Bearer"
                            )
                    );
        } catch (DisabledException exception) {
            return ResponseEntity.status(401)
                    .body(Map.of(
                            "message", "Esta cuenta está desactivada."
                    ));
        } catch (AuthenticationException exception) {
            return ResponseEntity.status(401)
                    .body(Map.of(
                            "message", "Incorrect email or password"
                    ));
        }
    }

    @GetMapping("/me")
    public SessionProfile me(Principal principal) {
        var user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new NotFoundException("El usuario de la sesión ya no existe."));
        List<String> permissions = user.getRole().getPermissions().stream()
                .map(SystemPermission::getPermissionName)
                .map(Enum::name)
                .sorted()
                .toList();
        return new SessionProfile(
                user.getUserName(),
                user.getEmail(),
                user.getRole().getRoleName(),
                permissions
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refresh(
            @CookieValue(
                    name = "refresh_token",
                    required = false
            ) String rawToken,
            @RequestHeader(
                    name = "X-Refresh-Request",
                    required = false
            ) String refreshRequest
    ) {
        if (!"true".equals(refreshRequest)) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "Missing refresh header"));
        }

        try {
            var session = refreshTokenService.renewSession(rawToken);

            // Consultamos los permisos actuales del usuario.
            var userDetails = userDetailsService
                    .loadUserByUsername(session.email());

            new AccountStatusUserDetailsChecker().check(userDetails);

            var authentication =
                    UsernamePasswordAuthenticationToken.authenticated(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

            String accessToken = jwtService.generateToken(authentication);

            var refreshToken = session.refreshToken();

            var cookie = ResponseCookie
                    .from("refresh_token", refreshToken.value())
                    .httpOnly(true)
                    .secure(cookieSecure)
                    .sameSite("Strict")
                    .path("/api/v1/auth")
                    .maxAge(Duration.between(
                            Instant.now(),
                            refreshToken.expiresAt()
                    ))
                    .build();

            return ResponseEntity.ok()
                    .header(HttpHeaders.CACHE_CONTROL, "no-store")
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(Map.of(
                            "accessToken", accessToken,
                            "tokenType", "Bearer"
                    ));

        } catch (AuthenticationException exception) {
            return ResponseEntity.status(401)
                    .header(HttpHeaders.CACHE_CONTROL, "no-store")
                    .body(Map.of(
                            "message",
                            "Session could not be renewed. Please sign in again."
                    ));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(
                    name = "refresh_token",
                    required = false
            ) String rawToken,
            @RequestHeader(
                    name = "X-Refresh-Request",
                    required = false
            ) String refreshRequest
    ) {
        if (!"true".equals(refreshRequest)) {
            return ResponseEntity.status(403).build();
        }

        refreshTokenService.revokeSession(rawToken);

        var cookie = ResponseCookie.from("refresh_token", "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/api/v1/auth")
                .maxAge(Duration.ZERO)
                .build();

        return ResponseEntity.noContent()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }
}
