package com.warkop.entity.enums;

public enum StatusPembayaran {
    BELUM_LUNAS,
    LUNAS;

    public static StatusPembayaran fromString(String value, StatusPembayaran fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        if ("LUNAS".equalsIgnoreCase(value.trim())) {
            return LUNAS;
        }
        return BELUM_LUNAS;
    }
}
