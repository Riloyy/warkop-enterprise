package com.warkop.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pesanan_takeaway")
public class PesananTakeaway {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nomor_pesanan", nullable = false, unique = true)
    private String nomorPesanan;

    @Column(name = "tanggal_pesanan", nullable = false)
    private LocalDate tanggalPesanan;

    @ManyToOne
    @JoinColumn(name = "pelanggan_id", nullable = false)
    private Pelanggan pelanggan;

    @ManyToOne
    @JoinColumn(name = "karyawan_id", nullable = false)
    private Karyawan karyawan;

    @ManyToOne
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    @Column(name = "metode_ambil", nullable = false)
    private String metodeAmbil;

    @Column(name = "jumlah", nullable = false)
    private Integer jumlah;

    @Column(name = "total_harga", nullable = false)
    private Double totalHarga;

    @Column(name = "catatan")
    private String catatan;

    @Column(name = "status_pembayaran", nullable = false)
    private String statusPembayaran = "BELUM_LUNAS";

    @Column(name = "metode_pembayaran")
    private String metodePembayaran;

    @Column(name = "uang_bayar")
    private Double uangBayar;

    @Column(name = "kembalian")
    private Double kembalian;

    @OneToMany(mappedBy = "pesananTakeaway", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<PesananTakeawayDetail> details = new ArrayList<>();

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

    public Menu getMenu() {
        return menu;
    }

    public void setMenu(Menu menu) {
        this.menu = menu;
    }

    public String getMetodeAmbil() {
        return metodeAmbil;
    }

    public void setMetodeAmbil(String metodeAmbil) {
        this.metodeAmbil = metodeAmbil;
    }

    public Integer getJumlah() {
        return jumlah;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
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

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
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

    public List<PesananTakeawayDetail> getDetails() {
        return details;
    }

    public void setDetails(List<PesananTakeawayDetail> details) {
        this.details = details != null ? details : new ArrayList<>();
    }
}
