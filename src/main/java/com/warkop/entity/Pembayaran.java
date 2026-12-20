package com.warkop.entity;

import com.warkop.entity.enums.JenisPesanan;
import com.warkop.entity.enums.MetodePembayaran;
import com.warkop.entity.enums.StatusTransaksiPembayaran;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import org.hibernate.Hibernate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "pembayaran", indexes = {
        @Index(name = "idx_pembayaran_metode", columnList = "metode_pembayaran"),
        @Index(name = "idx_pembayaran_pesanan", columnList = "jenis_pesanan, pesanan_id"),
        @Index(name = "idx_pembayaran_waktu", columnList = "waktu_bayar")
})
public class Pembayaran extends BaseAuditEntity {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "kode_pembayaran", nullable = false, unique = true, length = 40)
    private String kodePembayaran;

    @Enumerated(EnumType.STRING)
    @Column(name = "jenis_pesanan", nullable = false, length = 20)
    private JenisPesanan jenisPesanan;

    @Column(name = "pesanan_id")
    private Long pesananId;

    @Column(name = "nomor_pesanan", nullable = false, length = 40)
    private String nomorPesanan;

    @Column(name = "nama_pelanggan", length = 120)
    private String namaPelanggan;

    @Column(name = "nama_kasir", length = 120)
    private String namaKasir;

    @Enumerated(EnumType.STRING)
    @Column(name = "metode_pembayaran", nullable = false, length = 20)
    private MetodePembayaran metodePembayaran;

    @Column(name = "total_tagihan", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalTagihan;

    @Column(name = "uang_bayar", nullable = false, precision = 15, scale = 2)
    private BigDecimal uangBayar;

    @Column(name = "kembalian", nullable = false, precision = 15, scale = 2)
    private BigDecimal kembalian = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusTransaksiPembayaran status = StatusTransaksiPembayaran.BERHASIL;

    @Column(name = "waktu_bayar", nullable = false)
    private LocalDateTime waktuBayar;

    @Column(name = "keterangan", length = 255)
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

    public JenisPesanan getJenisPesanan() {
        return jenisPesanan;
    }

    public void setJenisPesanan(JenisPesanan jenisPesanan) {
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

    public MetodePembayaran getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(MetodePembayaran metodePembayaran) {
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

    public StatusTransaksiPembayaran getStatus() {
        return status;
    }

    public void setStatus(StatusTransaksiPembayaran status) {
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Pembayaran other = (Pembayaran) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
