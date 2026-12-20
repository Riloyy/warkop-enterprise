package com.warkop.frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Pembayaran {
    private Long id;
    private String kodePembayaran;
    private String jenisPesanan;
    private Long pesananId;
    private String nomorPesanan;
    private String namaPelanggan;
    private String namaKasir;
    private String metodePembayaran;
    private BigDecimal totalTagihan;
    private BigDecimal uangBayar;
    private BigDecimal kembalian;
    private String status;
    private LocalDateTime waktuBayar;
    private String keterangan;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getKodePembayaran() {
        return kodePembayaran;
    }

    public void setKodePembayaran(String kodePembayaran) {
        this.kodePembayaran = kodePembayaran;
    }

    public String getJenisPesanan() {
        return jenisPesanan;
    }

    public void setJenisPesanan(String jenisPesanan) {
        this.jenisPesanan = jenisPesanan;
    }

    public Long getPesananId() {
        return pesananId;
    }

    public void setPesananId(Long pesananId) {
        this.pesananId = pesananId;
    }

    public String getNomorPesanan() {
        return nomorPesanan;
    }

    public void setNomorPesanan(String nomorPesanan) {
        this.nomorPesanan = nomorPesanan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getNamaKasir() {
        return namaKasir;
    }

    public void setNamaKasir(String namaKasir) {
        this.namaKasir = namaKasir;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public BigDecimal getTotalTagihan() {
        return totalTagihan;
    }

    public void setTotalTagihan(BigDecimal totalTagihan) {
        this.totalTagihan = totalTagihan;
    }

    public BigDecimal getUangBayar() {
        return uangBayar;
    }

    public void setUangBayar(BigDecimal uangBayar) {
        this.uangBayar = uangBayar;
    }

    public BigDecimal getKembalian() {
        return kembalian;
    }

    public void setKembalian(BigDecimal kembalian) {
        this.kembalian = kembalian;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getWaktuBayar() {
        return waktuBayar;
    }

    public void setWaktuBayar(LocalDateTime waktuBayar) {
        this.waktuBayar = waktuBayar;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    @JsonIgnore
    public String getMetodeLabel() {
        if (metodePembayaran == null || metodePembayaran.isBlank()) {
            return "-";
        }
        return switch (metodePembayaran.trim().toUpperCase()) {
            case "TUNAI" -> "Tunai";
            case "TRANSFER" -> "Transfer Bank";
            case "QRIS" -> "QRIS";
            default -> metodePembayaran;
        };
    }

    @JsonIgnore
    public String getJenisLabel() {
        return "TAKEAWAY".equalsIgnoreCase(jenisPesanan) ? "Takeaway" : "Dine-In";
    }

    @JsonIgnore
    public String getWaktuBayarFormatted() {
        if (waktuBayar == null) {
            return "-";
        }
        return waktuBayar.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    @JsonIgnore
    public String getPesananDetailUrl() {
        if (pesananId == null) {
            return "TAKEAWAY".equalsIgnoreCase(jenisPesanan) ? "/pesanan-takeaway/" : "/pesanan-dine-in/";
        }
        return "TAKEAWAY".equalsIgnoreCase(jenisPesanan)
                ? "/pesanan-takeaway/detail?id=" + pesananId
                : "/pesanan-dine-in/detail?id=" + pesananId;
    }

    @JsonIgnore
    public String getPesananStrukUrl() {
        if (pesananId == null) {
            return "TAKEAWAY".equalsIgnoreCase(jenisPesanan) ? "/pesanan-takeaway/" : "/pesanan-dine-in/";
        }
        return "TAKEAWAY".equalsIgnoreCase(jenisPesanan)
                ? "/pesanan-takeaway/struk?id=" + pesananId
                : "/pesanan-dine-in/struk?id=" + pesananId;
    }
}
