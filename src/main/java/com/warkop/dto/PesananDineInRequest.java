package com.warkop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record PesananDineInRequest(
        @NotNull(message = "Pelanggan wajib dipilih")
        Long pelangganId,

        @NotNull(message = "Karyawan wajib dipilih")
        Long karyawanId,

        @NotBlank(message = "Nomor meja tidak boleh kosong")
        @Size(max = 50, message = "Nomor meja maksimal 50 karakter")
        String nomorMeja,

        @Size(max = 255, message = "Catatan maksimal 255 karakter")
        String catatan,

        @Size(max = 20, message = "Status pembayaran maksimal 20 karakter")
        String statusPembayaran,

        @Size(max = 20, message = "Metode pembayaran maksimal 20 karakter")
        String metodePembayaran,

        @PositiveOrZero(message = "Uang bayar tidak boleh negatif")
        BigDecimal uangBayar,

        @NotEmpty(message = "Minimal 1 menu wajib dipilih")
        @Size(max = 100, message = "Maksimal 100 jenis menu dalam satu pesanan")
        List<@Valid OrderItemRequest> details
) {
}
