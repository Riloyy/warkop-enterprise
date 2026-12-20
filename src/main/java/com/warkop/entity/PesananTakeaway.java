package com.warkop.entity;

import com.warkop.entity.enums.MetodePembayaran;
import com.warkop.entity.enums.StatusPembayaran;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.Hibernate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "pesanan_takeaway", indexes = {
        @Index(name = "idx_takeaway_status", columnList = "status_pembayaran"),
        @Index(name = "idx_takeaway_tanggal", columnList = "tanggal_pesanan"),
        @Index(name = "idx_takeaway_pelanggan", columnList = "pelanggan_id"),
        @Index(name = "idx_takeaway_karyawan", columnList = "karyawan_id")
})
public class PesananTakeaway extends BaseAuditEntity {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nomor_pesanan", nullable = false, unique = true, length = 40)
    private String nomorPesanan;

    @Column(name = "tanggal_pesanan", nullable = false)
    private LocalDate tanggalPesanan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pelanggan_id", nullable = false)
    private Pelanggan pelanggan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "karyawan_id", nullable = false)
    private Karyawan karyawan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id")
    private Menu menu;

    @Column(name = "metode_ambil", nullable = false, length = 50)
    private String metodeAmbil;

    @Column(name = "jumlah", nullable = false)
    private Integer jumlah;

    @Column(name = "total_harga", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalHarga;

    @Column(name = "catatan", length = 255)
    private String catatan;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_pembayaran", nullable = false, length = 20)
    private StatusPembayaran statusPembayaran = StatusPembayaran.BELUM_LUNAS;

    @Enumerated(EnumType.STRING)
    @Column(name = "metode_pembayaran", length = 20)
    private MetodePembayaran metodePembayaran;

    @Column(name = "uang_bayar", precision = 15, scale = 2)
    private BigDecimal uangBayar;

    @Column(name = "kembalian", precision = 15, scale = 2)
    private BigDecimal kembalian;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @OneToMany(mappedBy = "pesananTakeaway", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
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

    public BigDecimal getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(BigDecimal totalHarga) {
        this.totalHarga = totalHarga;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public StatusPembayaran getStatusPembayaran() {
        return statusPembayaran;
    }

    public void setStatusPembayaran(StatusPembayaran statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
    }

    public MetodePembayaran getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(MetodePembayaran metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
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

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public List<PesananTakeawayDetail> getDetails() {
        return details;
    }

    public void setDetails(List<PesananTakeawayDetail> details) {
        this.details = details != null ? details : new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        PesananTakeaway other = (PesananTakeaway) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
