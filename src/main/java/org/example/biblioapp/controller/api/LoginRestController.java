package org.example.biblioapp.controller.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticacion", description = "Login para obtener el token JWT")
public class LoginRestController {
    private final UserDetailsService users;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public LoginRestController(UserDetailsService users, PasswordEncoder passwordEncoder,
                               JwtEncoder jwtEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record LoginResponse(String token, String tokenType, String rol, long expiresIn) {}

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion y obtener el token",
            description = "Devuelve un token JWT que hay que enviar como Bearer en los endpoints securizados")
    @ApiResponse(responseCode = "200", description = "Login correcto, devuelve el token")
    @ApiResponse(responseCode = "401", description = "Credenciales incorrectas")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        UserDetails user;
        try {
            user = users.loadUserByUsername(request.email().trim());
        } catch (UsernameNotFoundException ex) {
            return invalidCredentials();
        }
        if (!user.isEnabled() || !user.isAccountNonLocked() || !user.isAccountNonExpired()
                || !user.isCredentialsNonExpired()
                || !passwordEncoder.matches(request.password(), user.getPassword())) {
            return invalidCredentials();
        }
        List<String> roles = user.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(a -> a.equals("ROLE_ADMIN") || a.equals("ROLE_USER"))
                .distinct().toList();
        if (roles.isEmpty()) {
            return ResponseEntity.status(403).body(Map.of("error", "Acceso denegado"));
        }
        Instant now = Instant.now();
        long expiresIn = 3600;
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getUsername()).issuedAt(now)
                .expiresAt(now.plusSeconds(expiresIn)).claim("roles", roles).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        String rol = roles.contains("ROLE_ADMIN") ? "ADMIN" : "USER";
        return ResponseEntity.ok(new LoginResponse(token, "Bearer", rol, expiresIn));
    }

    private ResponseEntity<Map<String, String>> invalidCredentials() {
        return ResponseEntity.status(401).body(Map.of("error", "Credenciales incorrectas"));
    }
}
