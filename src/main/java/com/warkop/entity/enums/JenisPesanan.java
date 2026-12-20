package com.warkop.entity.enums;

public enum JenisPesanan {
    DINE_IN,
    TAKEAWAY;

    public static JenisPesanan fromStringOrNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return JenisPesanan.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
