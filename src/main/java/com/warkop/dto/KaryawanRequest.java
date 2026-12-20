package com.warkop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record KaryawanRequest(
        @NotBlank(message = "Nama karyawan tidak boleh kosong")
        @Size(max = 120, message = "Nama karyawan maksimal 120 karakter")
        String nama,

        @Size(max = 60, message = "Jabatan maksimal 60 karakter")
        String jabatan,

        @NotBlank(message = "No HP karyawan tidak boleh kosong")
        @Size(max = 30, message = "No HP maksimal 30 karakter")
        String noHp,

        @NotNull(message = "Gaji karyawan wajib diisi")
        @Positive(message = "Gaji karyawan harus lebih dari 0")
        BigDecimal gaji
) {
}
