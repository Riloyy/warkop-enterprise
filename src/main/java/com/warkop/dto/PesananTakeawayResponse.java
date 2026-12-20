package com.warkop.dto;

import com.warkop.entity.PesananTakeaway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PesananTakeawayResponse(
        Long id,
        String nomorPesanan,
        LocalDate tanggalPesanan,
        PelangganResponse pelanggan,
        KaryawanResponse karyawan,
        MenuResponse menu,
        String metodeAmbil,
        Integer jumlah,
        BigDecimal totalHarga,
        String catatan,
        String statusPembayaran,
        String metodePembayaran,
        BigDecimal uangBayar,
        BigDecimal kembalian,
        List<OrderItemResponse> details
) {
    public static PesananTakeawayResponse from(PesananTakeaway p) {
        if (p == null) return null;
        List<OrderItemResponse> itemResponses = p.getDetails() != null
                ? p.getDetails().stream().map(OrderItemResponse::from).toList()
                : List.of();
        return new PesananTakeawayResponse(
                p.getId(),
                p.getNomorPesanan(),
                p.getTanggalPesanan(),
                PelangganResponse.from(p.getPelanggan()),
                KaryawanResponse.from(p.getKaryawan()),
                MenuResponse.from(p.getMenu()),
                p.getMetodeAmbil(),
                p.getJumlah(),
                p.getTotalHarga(),
                p.getCatatan(),
                p.getStatusPembayaran() != null ? p.getStatusPembayaran().name() : null,
                p.getMetodePembayaran() != null ? p.getMetodePembayaran().name() : null,
                p.getUangBayar(),
                p.getKembalian(),
                itemResponses
        );
    }
}
