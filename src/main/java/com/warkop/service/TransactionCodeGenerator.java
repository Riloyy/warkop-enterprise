package com.warkop.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Generator kode transaksi bebas bentrok (collision-resistant) berbasis tanggal
 * dengan timezone terstandar dan suffix Crockford Base32 8-karakter (~1.1 triliun kombinasi/hari).
 */
@Component
public class TransactionCodeGenerator {

    private static final char[] ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ".toCharArray();
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final int SUFFIX_LENGTH = 8;

    private final SecureRandom secureRandom = new SecureRandom();
    private final Clock clock;

    public TransactionCodeGenerator(Clock clock) {
        this.clock = clock;
    }

    public String generate(String prefix) {
        return generate(prefix, LocalDate.now(clock));
    }

    public String generate(String prefix, LocalDate date) {
        String datePart = date.format(DATE_FORMAT);
        StringBuilder suffix = new StringBuilder(SUFFIX_LENGTH);
        for (int i = 0; i < SUFFIX_LENGTH; i++) {
            suffix.append(ALPHABET[secureRandom.nextInt(ALPHABET.length)]);
        }
        return prefix + "-" + datePart + "-" + suffix;
    }
}
