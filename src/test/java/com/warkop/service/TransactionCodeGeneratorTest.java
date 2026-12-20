package com.warkop.service;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionCodeGeneratorTest {

    @Test
    void shouldUseInjectedClockTimezoneAndGenerateUniqueCodes() {
        // 2026-12-20T18:30:00Z == 2026-12-21T01:30:00+07:00 (Asia/Jakarta)
        Clock jakartaClock = Clock.fixed(Instant.parse("2026-12-20T18:30:00Z"), ZoneId.of("Asia/Jakarta"));
        TransactionCodeGenerator generator = new TransactionCodeGenerator(jakartaClock);

        Set<String> generated = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            String code = generator.generate("DI");
            assertTrue(code.startsWith("DI-20261221-"), "Expected Jakarta date prefix, got: " + code);
            assertEquals(20, code.length());
            generated.add(code);
        }
        assertEquals(1000, generated.size());
    }
}
