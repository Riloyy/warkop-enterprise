package com.warkop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Username wajib diisi")
        @Size(max = 60, message = "Username maksimal 60 karakter")
        String username,

        @NotBlank(message = "Password wajib diisi")
        @Size(max = 128, message = "Password maksimal 128 karakter")
        String password
) {
}
