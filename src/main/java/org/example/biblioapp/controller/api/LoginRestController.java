package org.example.biblioapp.controller.api;

import org.example.biblioapp.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticacion JWT")
public class LoginRestController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public LoginRestController(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record LoginResponse(
            String token,
            String tokenType,
            String rol,
            long expiresIn
    ) {}

    @PostMapping("/login")
    @Operation(summary = "Autenticarse y obtener un token JWT")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request) {

        var usuario = usuarioRepository
                .findByEmailIgnoreCase(request.email().trim())
                .orElse(null);

        if (usuario == null || !passwordEncoder.matches(
                request.password(), usuario.getPassword())) {

            return ResponseEntity.status(401)
                    .body(Map.of(
                            "error", "Credenciales incorrectas"));
        }

        Instant ahora = Instant.now();
        long duracion = 3600;

        String rol = usuario.getRol().name();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(usuario.getEmail())
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(duracion))
                .claim("roles", List.of(rol))
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims))
                .getTokenValue();

        return ResponseEntity.ok(
                new LoginResponse(
                        token,
                        "Bearer",
                        rol,
                        duracion
                )
        );
    }
}