package com.warkop.entity.enums;

public enum Role {
    ADMIN,
    KASIR,
    DAPUR;

    public String asAuthority() {
        return "ROLE_" + name();
    }
}
