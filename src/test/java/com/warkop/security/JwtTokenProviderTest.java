package com.warkop.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.entity.enums.Role;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenProviderTest {

    private static final String SECRET = "test-jwt-secret-key-at-least-32-bytes-long-2026!";

    @Test
    void shouldGenerateAndValidateHs256JwtToken() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-20T10:00:00Z"), ZoneId.of("Asia/Jakarta"));
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 3600, new ObjectMapper(), clock);

        String token = provider.generateToken("admin", "Administrator", Role.ADMIN);
        Optional<JwtTokenProvider.JwtClaims> parsed = provider.parseAndValidate(token);

        assertTrue(parsed.isPresent());
        assertEquals("admin", parsed.get().username());
        assertEquals("Administrator", parsed.get().fullName());
        assertEquals(Role.ADMIN, parsed.get().role());
    }

    @Test
    void shouldRejectTamperedToken() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-20T10:00:00Z"), ZoneId.of("Asia/Jakarta"));
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 3600, new ObjectMapper(), clock);

        String token = provider.generateToken("kasir", "Rina", Role.KASIR);
        String tampered = token.substring(0, token.length() - 3) + "AAA";

        assertTrue(provider.parseAndValidate(tampered).isEmpty());
    }

    @Test
    void shouldRejectExpiredToken() {
        Clock issueClock = Clock.fixed(Instant.parse("2026-12-20T10:00:00Z"), ZoneId.of("Asia/Jakarta"));
        Clock expiredClock = Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneId.of("Asia/Jakarta"));

        JwtTokenProvider issuer = new JwtTokenProvider(SECRET, 3600, new ObjectMapper(), issueClock);
        JwtTokenProvider validator = new JwtTokenProvider(SECRET, 3600, new ObjectMapper(), expiredClock);

        String token = issuer.generateToken("admin", "Admin", Role.ADMIN);
        assertTrue(validator.parseAndValidate(token).isEmpty());
    }
}
