package com.warkop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "pembayaran")
public class Pembayaran {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "kode_pembayaran", nullable = false, unique = true)
    private String kodePembayaran;

    @Column(name = "jenis_pesanan", nullable = false)
    private String jenisPesanan;

    @Column(name = "pesanan_id")
    private Long pesananId;

    @Column(name = "nomor_pesanan", nullable = false)
    private String nomorPesanan;

    @Column(name = "nama_pelanggan")
    private String namaPelanggan;

    @Column(name = "nama_kasir")
    private String namaKasir;

    @Column(name = "metode_pembayaran", nullable = false)
    private String metodePembayaran;

    @Column(name = "total_tagihan", nullable = false)
    private Double totalTagihan;

    @Column(name = "uang_bayar", nullable = false)
    private Double uangBayar;

    @Column(name = "kembalian", nullable = false)
    private Double kembalian = 0.0;

    @Column(name = "status", nullable = false)
    private String status = "BERHASIL";

    @Column(name = "waktu_bayar", nullable = false)
    private LocalDateTime waktuBayar;

    @Column(name = "keterangan")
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

    public Double getTotalTagihan() {
        return totalTagihan;
    }

    public void setTotalTagihan(Double totalTagihan) {
        this.totalTagihan = totalTagihan;
    }

    public Double getUangBayar() {
        return uangBayar;
    }

    public void setUangBayar(Double uangBayar) {
        this.uangBayar = uangBayar;
    }

    public Double getKembalian() {
        return kembalian;
    }

    public void setKembalian(Double kembalian) {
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
}
