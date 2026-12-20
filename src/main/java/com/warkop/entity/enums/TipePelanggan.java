package com.warkop.entity.enums;

public enum TipePelanggan {
    MEMBER,
    NON_MEMBER;

    public static TipePelanggan fromString(String value, TipePelanggan fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        if ("NON_MEMBER".equalsIgnoreCase(value.trim())) {
            return NON_MEMBER;
        }
        return MEMBER;
    }
}
