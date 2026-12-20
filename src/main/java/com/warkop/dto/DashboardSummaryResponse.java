package com.warkop.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryResponse(
        long totalMenu,
        long totalPelanggan,
        long totalPelangganMember,
        long totalPelangganNonMember,
        long totalKaryawan,
        long totalDineIn,
        long totalTakeaway,
        long totalPembayaran,
        BigDecimal totalTerbayar,
        BigDecimal omzetDineIn,
        BigDecimal omzetTakeaway,
        BigDecimal totalOmzet,
        BigDecimal totalBelumLunas,
        long countBelumLunas,
        int dineInPct,
        int takeawayPct,
        List<PesananDineInResponse> recentDineIn,
        List<PesananTakeawayResponse> recentTakeaway
) {
}
