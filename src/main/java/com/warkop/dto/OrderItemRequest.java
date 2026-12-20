package com.warkop.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderItemRequest(
        @NotNull(message = "Menu wajib dipilih")
        Long menuId,

        @NotNull(message = "Jumlah pesanan wajib diisi")
        @Positive(message = "Jumlah pesanan harus lebih dari 0")
        Integer jumlah
) {
}
