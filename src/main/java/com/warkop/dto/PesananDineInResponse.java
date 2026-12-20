package com.warkop.dto;

import com.warkop.entity.PesananDineIn;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PesananDineInResponse(
        Long id,
        String nomorPesanan,
        LocalDate tanggalPesanan,
        PelangganResponse pelanggan,
        KaryawanResponse karyawan,
        MenuResponse menu,
        String nomorMeja,
        Integer jumlah,
        BigDecimal totalHarga,
        String catatan,
        String statusPembayaran,
        String metodePembayaran,
        BigDecimal uangBayar,
        BigDecimal kembalian,
        List<OrderItemResponse> details
) {
    public static PesananDineInResponse from(PesananDineIn p) {
        if (p == null) return null;
        List<OrderItemResponse> itemResponses = p.getDetails() != null
                ? p.getDetails().stream().map(OrderItemResponse::from).toList()
                : List.of();
        return new PesananDineInResponse(
                p.getId(),
                p.getNomorPesanan(),
                p.getTanggalPesanan(),
                PelangganResponse.from(p.getPelanggan()),
                KaryawanResponse.from(p.getKaryawan()),
                MenuResponse.from(p.getMenu()),
                p.getNomorMeja(),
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
