package com.warkop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PelangganRequest(
        @NotBlank(message = "Nama pelanggan tidak boleh kosong")
        @Size(max = 120, message = "Nama pelanggan maksimal 120 karakter")
        String nama,

        @Size(max = 30, message = "No HP maksimal 30 karakter")
        String noHp,

        @Size(max = 255, message = "Alamat maksimal 255 karakter")
        String alamat,

        LocalDate tanggalDaftar,

        @Size(max = 20, message = "Tipe pelanggan maksimal 20 karakter")
        String tipePelanggan
) {
}
