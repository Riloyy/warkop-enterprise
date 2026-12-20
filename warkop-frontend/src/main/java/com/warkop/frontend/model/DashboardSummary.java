package com.warkop.frontend.model;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

public class DashboardSummary {
    private long totalMenu;
    private long totalPelanggan;
    private long totalPelangganMember;
    private long totalPelangganNonMember;
    private long totalKaryawan;
    private long totalDineIn;
    private long totalTakeaway;
    private long totalPembayaran;
    private BigDecimal totalTerbayar = BigDecimal.ZERO;
    private BigDecimal omzetDineIn = BigDecimal.ZERO;
    private BigDecimal omzetTakeaway = BigDecimal.ZERO;
    private BigDecimal totalOmzet = BigDecimal.ZERO;
    private BigDecimal totalBelumLunas = BigDecimal.ZERO;
    private long countBelumLunas;
    private int dineInPct = 50;
    private int takeawayPct = 50;
    private List<PesananDineIn> recentDineIn = Collections.emptyList();
    private List<PesananTakeaway> recentTakeaway = Collections.emptyList();

    public long getTotalMenu() {
        return totalMenu;
    }

    public void setTotalMenu(long totalMenu) {
        this.totalMenu = totalMenu;
    }

    public long getTotalPelanggan() {
        return totalPelanggan;
    }

    public void setTotalPelanggan(long totalPelanggan) {
        this.totalPelanggan = totalPelanggan;
    }

    public long getTotalPelangganMember() {
        return totalPelangganMember;
    }

    public void setTotalPelangganMember(long totalPelangganMember) {
        this.totalPelangganMember = totalPelangganMember;
    }

    public long getTotalPelangganNonMember() {
        return totalPelangganNonMember;
    }

    public void setTotalPelangganNonMember(long totalPelangganNonMember) {
        this.totalPelangganNonMember = totalPelangganNonMember;
    }

    public long getTotalKaryawan() {
        return totalKaryawan;
    }

    public void setTotalKaryawan(long totalKaryawan) {
        this.totalKaryawan = totalKaryawan;
    }

    public long getTotalDineIn() {
        return totalDineIn;
    }

    public void setTotalDineIn(long totalDineIn) {
        this.totalDineIn = totalDineIn;
    }

    public long getTotalTakeaway() {
        return totalTakeaway;
    }

    public void setTotalTakeaway(long totalTakeaway) {
        this.totalTakeaway = totalTakeaway;
    }

    public long getTotalPembayaran() {
        return totalPembayaran;
    }

    public void setTotalPembayaran(long totalPembayaran) {
        this.totalPembayaran = totalPembayaran;
    }

    public BigDecimal getTotalTerbayar() {
        return totalTerbayar != null ? totalTerbayar : BigDecimal.ZERO;
    }

    public void setTotalTerbayar(BigDecimal totalTerbayar) {
        this.totalTerbayar = totalTerbayar;
    }

    public BigDecimal getOmzetDineIn() {
        return omzetDineIn != null ? omzetDineIn : BigDecimal.ZERO;
    }

    public void setOmzetDineIn(BigDecimal omzetDineIn) {
        this.omzetDineIn = omzetDineIn;
    }

    public BigDecimal getOmzetTakeaway() {
        return omzetTakeaway != null ? omzetTakeaway : BigDecimal.ZERO;
    }

    public void setOmzetTakeaway(BigDecimal omzetTakeaway) {
        this.omzetTakeaway = omzetTakeaway;
    }

    public BigDecimal getTotalOmzet() {
        return totalOmzet != null ? totalOmzet : BigDecimal.ZERO;
    }

    public void setTotalOmzet(BigDecimal totalOmzet) {
        this.totalOmzet = totalOmzet;
    }

    public BigDecimal getTotalBelumLunas() {
        return totalBelumLunas != null ? totalBelumLunas : BigDecimal.ZERO;
    }

    public void setTotalBelumLunas(BigDecimal totalBelumLunas) {
        this.totalBelumLunas = totalBelumLunas;
    }

    public long getCountBelumLunas() {
        return countBelumLunas;
    }

    public void setCountBelumLunas(long countBelumLunas) {
        this.countBelumLunas = countBelumLunas;
    }

    public int getDineInPct() {
        return dineInPct;
    }

    public void setDineInPct(int dineInPct) {
        this.dineInPct = dineInPct;
    }

    public int getTakeawayPct() {
        return takeawayPct;
    }

    public void setTakeawayPct(int takeawayPct) {
        this.takeawayPct = takeawayPct;
    }

    public List<PesananDineIn> getRecentDineIn() {
        return recentDineIn != null ? recentDineIn : Collections.emptyList();
    }

    public void setRecentDineIn(List<PesananDineIn> recentDineIn) {
        this.recentDineIn = recentDineIn;
    }

    public List<PesananTakeaway> getRecentTakeaway() {
        return recentTakeaway != null ? recentTakeaway : Collections.emptyList();
    }

    public void setRecentTakeaway(List<PesananTakeaway> recentTakeaway) {
        this.recentTakeaway = recentTakeaway;
    }
}
