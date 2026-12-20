package com.warkop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MenuRequest(
        @NotBlank(message = "Nama menu tidak boleh kosong")
        @Size(max = 120, message = "Nama menu maksimal 120 karakter")
        String nama,

        @Size(max = 60, message = "Kategori maksimal 60 karakter")
        String kategori,

        @NotNull(message = "Harga menu wajib diisi")
        @Positive(message = "Harga menu harus lebih dari 0")
        BigDecimal harga,

        @NotNull(message = "Stok menu wajib diisi")
        @PositiveOrZero(message = "Stok menu tidak boleh negatif")
        Integer stok
) {
}
