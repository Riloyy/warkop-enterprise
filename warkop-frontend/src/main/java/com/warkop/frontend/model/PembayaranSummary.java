package com.warkop.frontend.model;

import java.math.BigDecimal;

public class PembayaranSummary {
    private long totalCount;
    private long countTunai;
    private long countQris;
    private long countTransfer;
    private BigDecimal totalSemua = BigDecimal.ZERO;
    private BigDecimal totalTunai = BigDecimal.ZERO;
    private BigDecimal totalQris = BigDecimal.ZERO;
    private BigDecimal totalTransfer = BigDecimal.ZERO;

    public long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(long totalCount) {
        this.totalCount = totalCount;
    }

    public long getCountTunai() {
        return countTunai;
    }

    public void setCountTunai(long countTunai) {
        this.countTunai = countTunai;
    }

    public long getCountQris() {
        return countQris;
    }

    public void setCountQris(long countQris) {
        this.countQris = countQris;
    }

    public long getCountTransfer() {
        return countTransfer;
    }

    public void setCountTransfer(long countTransfer) {
        this.countTransfer = countTransfer;
    }

    public BigDecimal getTotalSemua() {
        return totalSemua != null ? totalSemua : BigDecimal.ZERO;
    }

    public void setTotalSemua(BigDecimal totalSemua) {
        this.totalSemua = totalSemua;
    }

    public BigDecimal getTotalTunai() {
        return totalTunai != null ? totalTunai : BigDecimal.ZERO;
    }

    public void setTotalTunai(BigDecimal totalTunai) {
        this.totalTunai = totalTunai;
    }

    public BigDecimal getTotalQris() {
        return totalQris != null ? totalQris : BigDecimal.ZERO;
    }

    public void setTotalQris(BigDecimal totalQris) {
        this.totalQris = totalQris;
    }

    public BigDecimal getTotalTransfer() {
        return totalTransfer != null ? totalTransfer : BigDecimal.ZERO;
    }

    public void setTotalTransfer(BigDecimal totalTransfer) {
        this.totalTransfer = totalTransfer;
    }
}
