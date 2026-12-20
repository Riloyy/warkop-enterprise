package com.warkop.frontend.security;

import java.io.Serial;
import java.io.Serializable;
import java.security.Principal;

/**
 * Principal sesi frontend (BFF pattern): menyimpan accessToken JWT di server-side session
 * sehingga token tidak pernah diekspos ke browser/localStorage.
 */
public class WarkopUserPrincipal implements Principal, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String username;
    private final String fullName;
    private final String role;
    private final String accessToken;

    public WarkopUserPrincipal(String username, String fullName, String role, String accessToken) {
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.accessToken = accessToken;
    }

    @Override
    public String getName() {
        return username;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRole() {
        return role;
    }

    public String getAccessToken() {
        return accessToken;
    }
}
