package com.warkop.dto;

import com.warkop.entity.Pelanggan;

import java.time.LocalDate;

public record PelangganResponse(
        Long id,
        String nama,
        String noHp,
        String alamat,
        LocalDate tanggalDaftar,
        String tipePelanggan
) {
    public static PelangganResponse from(Pelanggan p) {
        if (p == null) return null;
        return new PelangganResponse(
                p.getId(),
                p.getNama(),
                p.getNoHp(),
                p.getAlamat(),
                p.getTanggalDaftar(),
                p.getTipePelanggan() != null ? p.getTipePelanggan().name() : null
        );
    }
}
