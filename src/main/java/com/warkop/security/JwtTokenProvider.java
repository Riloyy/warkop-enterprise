package com.warkop.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.entity.enums.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Provider JWT standar RFC 7519 (HS256) dengan verifikasi tanda tangan constant-time
 * untuk autentikasi stateless REST API.
 */
@Component
public class JwtTokenProvider {

    private static final String HMAC_ALG = "HmacSHA256";
    private static final String ISSUER = "warkop-enterprise";
    private static final Base64.Encoder B64_URL_ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder B64_URL_DEC = Base64.getUrlDecoder();

    private final byte[] secretBytes;
    private final long expirationSeconds;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public record JwtClaims(String username, String fullName, Role role, Instant expiresAt) {
    }

    public JwtTokenProvider(
            @Value("${warkop.security.jwt.secret}") String secret,
            @Value("${warkop.security.jwt.expiration-seconds:28800}") long expirationSeconds,
            ObjectMapper objectMapper,
            Clock clock) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("warkop.security.jwt.secret harus minimal 32 byte (256-bit)");
        }
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationSeconds = expirationSeconds;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    public String generateToken(String username, String fullName, Role role) {
        Instant now = Instant.now(clock);
        Instant exp = now.plusSeconds(expirationSeconds);

        Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("iss", ISSUER);
        payload.put("sub", username);
        payload.put("name", fullName);
        payload.put("role", role.name());
        payload.put("iat", now.getEpochSecond());
        payload.put("exp", exp.getEpochSecond());

        try {
            String headerB64 = B64_URL_ENC.encodeToString(objectMapper.writeValueAsBytes(header));
            String payloadB64 = B64_URL_ENC.encodeToString(objectMapper.writeValueAsBytes(payload));
            String signingInput = headerB64 + "." + payloadB64;
            String signatureB64 = B64_URL_ENC.encodeToString(sign(signingInput));
            return signingInput + "." + signatureB64;
        } catch (Exception e) {
            throw new IllegalStateException("Gagal membuat token JWT", e);
        }
    }

    public Optional<JwtClaims> parseAndValidate(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return Optional.empty();
        }
        try {
            String signingInput = parts[0] + "." + parts[1];
            byte[] expectedSig = sign(signingInput);
            byte[] providedSig = B64_URL_DEC.decode(parts[2]);
            if (!MessageDigest.isEqual(expectedSig, providedSig)) {
                return Optional.empty();
            }

            JsonNode header = objectMapper.readTree(B64_URL_DEC.decode(parts[0]));
            if (!"HS256".equals(header.path("alg").asText())) {
                return Optional.empty();
            }

            JsonNode claims = objectMapper.readTree(B64_URL_DEC.decode(parts[1]));
            if (!ISSUER.equals(claims.path("iss").asText())) {
                return Optional.empty();
            }
            long expEpoch = claims.path("exp").asLong(0);
            Instant exp = Instant.ofEpochSecond(expEpoch);
            if (!exp.isAfter(Instant.now(clock))) {
                return Optional.empty();
            }

            String username = claims.path("sub").asText("");
            String fullName = claims.path("name").asText(username);
            String roleStr = claims.path("role").asText("");
            if (username.isBlank() || roleStr.isBlank()) {
                return Optional.empty();
            }
            Role role = Role.valueOf(roleStr);
            return Optional.of(new JwtClaims(username, fullName, role, exp));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    private byte[] sign(String data) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALG);
        mac.init(new SecretKeySpec(secretBytes, HMAC_ALG));
        return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    }
}
