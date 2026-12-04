package org.example.biblioapp.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

@Service
public class ApiTokenService {

    private static final String HMAC_ALGO = "HmacSHA256";
    private static final long EXPIRATION_SECONDS = 3600; // 1 hora

    private final byte[] secretKey;

    public ApiTokenService(@Value("${api.security.secret:}") String secret) {
        this.secretKey = secret.getBytes(StandardCharsets.UTF_8);
    }

    public String generateToken(String email, String rol) {
        long exp = Instant.now().getEpochSecond() + EXPIRATION_SECONDS;
        String payload = email + "|" + rol + "|" + exp;
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String signature = sign(encodedPayload);
        return encodedPayload + "." + signature;
    }

    public TokenClaims parseAndValidate(String token) {
        if (token == null || !token.contains(".")) {
            return null;
        }
        String[] parts = token.split("\\.");
        if (parts.length != 2) {
            return null;
        }

        String encodedPayload = parts[0];
        String providedSig = parts[1];
        String expectedSig = sign(encodedPayload);

        if (!MessageDigest.isEqual(
                providedSig.getBytes(StandardCharsets.UTF_8),
                expectedSig.getBytes(StandardCharsets.UTF_8))) {
            return null;
        }

        String payload = new String(Base64.getUrlDecoder().decode(encodedPayload), StandardCharsets.UTF_8);
        String[] fields = payload.split("\\|");
        if (fields.length != 3) {
            return null;
        }

        String email = fields[0];
        String rol = fields[1];
        long exp;
        try {
            exp = Long.parseLong(fields[2]);
        } catch (NumberFormatException e) {
            return null;
        }

        if (Instant.now().getEpochSecond() > exp) {
            return null;
        }

        return new TokenClaims(email, rol);
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGO);
            mac.init(new SecretKeySpec(secretKey, HMAC_ALGO));
            byte[] rawHmac = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(rawHmac);
        } catch (Exception e) {
            throw new IllegalStateException("Error firmando token API", e);
        }
    }

    public record TokenClaims(String email, String rol) {}
}
