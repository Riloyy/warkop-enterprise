package com.warkop.frontend.model;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PesananTakeaway {
    private Long id;
    private String nomorPesanan;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate tanggalPesanan;

    private Pelanggan pelanggan = new Pelanggan();
    private Karyawan karyawan = new Karyawan();
    private List<PesananTakeawayDetail> details = new ArrayList<>();
    private String metodeAmbil;
    private Double totalHarga;
    private String catatan;
    private String statusPembayaran = "BELUM_LUNAS";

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

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    public Karyawan getKaryawan() {
        return karyawan;
    }

    public void setKaryawan(Karyawan karyawan) {
        this.karyawan = karyawan;
    }

    public List<PesananTakeawayDetail> getDetails() {
        return details;
    }

    public void setDetails(List<PesananTakeawayDetail> details) {
        this.details = details;
    }

    public String getMetodeAmbil() {
        return metodeAmbil;
    }

    public void setMetodeAmbil(String metodeAmbil) {
        this.metodeAmbil = metodeAmbil;
    }

    public Double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(Double totalHarga) {
        this.totalHarga = totalHarga;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public void setStatusPembayaran(String statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
    }
}
