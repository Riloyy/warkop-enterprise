package com.warkop.dto;

import java.math.BigDecimal;

public record PembayaranSummaryResponse(
        long totalCount,
        long countTunai,
        long countQris,
        long countTransfer,
        BigDecimal totalSemua,
        BigDecimal totalTunai,
        BigDecimal totalQris,
        BigDecimal totalTransfer
) {
}
