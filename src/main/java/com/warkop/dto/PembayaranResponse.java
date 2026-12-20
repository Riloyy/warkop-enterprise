package com.warkop.dto;

import com.warkop.entity.Pembayaran;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PembayaranResponse(
        Long id,
        String kodePembayaran,
        String jenisPesanan,
        Long pesananId,
        String nomorPesanan,
        String namaPelanggan,
        String namaKasir,
        String metodePembayaran,
        BigDecimal totalTagihan,
        BigDecimal uangBayar,
        BigDecimal kembalian,
        String status,
        LocalDateTime waktuBayar,
        String keterangan
) {
    public static PembayaranResponse from(Pembayaran p) {
        if (p == null) return null;
        return new PembayaranResponse(
                p.getId(),
                p.getKodePembayaran(),
                p.getJenisPesanan() != null ? p.getJenisPesanan().name() : null,
                p.getPesananId(),
                p.getNomorPesanan(),
                p.getNamaPelanggan(),
                p.getNamaKasir(),
                p.getMetodePembayaran() != null ? p.getMetodePembayaran().name() : null,
                p.getTotalTagihan(),
                p.getUangBayar(),
                p.getKembalian(),
                p.getStatus() != null ? p.getStatus().name() : null,
                p.getWaktuBayar(),
                p.getKeterangan()
        );
    }
}
