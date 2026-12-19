package com.warkop.frontend.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Representasi satu transaksi yang digabungkan dari beberapa baris pesanan
 * (model backend 1 pesanan = 1 menu). Dipakai di showAll agar tiap transaksi
 * tampil sebagai 1 baris, lengkap dengan rekap jumlah per menu.
 */
public class GabunganPesanan {

    private Long id;
    private String nomorPesanan;
    private LocalDate tanggalPesanan;
    private String pelangganNama;
    private String karyawanNama;
    private String contextValue; // nomorMeja (dine-in) atau metode (takeaway)
    private Map<String, Integer> menuQuantities = new LinkedHashMap<>();
    private int jumlahTotal;
    private double totalHargaTotal;
    private String statusPembayaran;

    public GabunganPesanan() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomorPesanan() {
        return nomorPesanan;
    }

    public void setNomorPesanan(String nomorPesanan) {
        this.nomorPesanan = nomorPesanan;
    }

    public LocalDate getTanggalPesanan() {
        return tanggalPesanan;
    }

    public void setTanggalPesanan(LocalDate tanggalPesanan) {
        this.tanggalPesanan = tanggalPesanan;
    }

    public String getPelangganNama() {
        return pelangganNama;
    }

    public void setPelangganNama(String pelangganNama) {
        this.pelangganNama = pelangganNama;
    }

    public String getKaryawanNama() {
        return karyawanNama;
    }

    public void setKaryawanNama(String karyawanNama) {
        this.karyawanNama = karyawanNama;
    }

    public String getContextValue() {
        return contextValue;
    }

    public void setContextValue(String contextValue) {
        this.contextValue = contextValue;
    }

    public Map<String, Integer> getMenuQuantities() {
        return menuQuantities;
    }

    public void setMenuQuantities(Map<String, Integer> menuQuantities) {
        this.menuQuantities = menuQuantities != null ? menuQuantities : new LinkedHashMap<>();
    }

    /** Tambah/rekap 1 menu beserta jumlahnya. */
    public void addMenu(String namaMenu, int jumlah) {
        if (namaMenu == null || namaMenu.isBlank()) {
            return;
        }
        int qty = Math.max(jumlah, 1);
        menuQuantities.merge(namaMenu, qty, Integer::sum);
    }

    public int getJumlahTotal() {
        return jumlahTotal;
    }

    public void setJumlahTotal(int jumlahTotal) {
        this.jumlahTotal = jumlahTotal;
    }

    public double getTotalHargaTotal() {
        return totalHargaTotal;
    }

    public void setTotalHargaTotal(double totalHargaTotal) {
        this.totalHargaTotal = totalHargaTotal;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public void setStatusPembayaran(String statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
    }

    /** Daftar label per menu, mis. ["Kopi Susu × 2", "Soto × 1"] untuk dirender sebagai chip. */
    public List<String> getMenuItems() {
        return menuQuantities.entrySet().stream()
                .map(e -> e.getKey() + " × " + e.getValue())
                .collect(Collectors.toList());
    }

    /** Satu baris ringkas, mis. "Kopi Susu × 2, Soto × 1". */
    public String getMenuLabel() {
        return String.join(", ", getMenuItems());
    }

    /** Label QRIS memakai rekap menu yang sama. */
    public String getQrisMenuLabel() {
        return menuQuantities.isEmpty() ? "-" : getMenuLabel();
    }
}
