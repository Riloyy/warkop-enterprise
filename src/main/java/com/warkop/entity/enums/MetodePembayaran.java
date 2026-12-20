package com.warkop.entity.enums;

public enum MetodePembayaran {
    QRIS,
    TUNAI,
    TRANSFER;

    public static MetodePembayaran fromStringOrNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return MetodePembayaran.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
