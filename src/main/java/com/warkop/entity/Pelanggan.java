package com.warkop.entity;

import com.warkop.entity.enums.TipePelanggan;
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

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "pelanggan", indexes = {
        @Index(name = "idx_pelanggan_tipe", columnList = "tipe_pelanggan"),
        @Index(name = "idx_pelanggan_nama", columnList = "nama")
})
public class Pelanggan extends BaseAuditEntity {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nama", nullable = false, length = 120)
    private String nama;

    @Column(name = "no_hp", nullable = false, length = 30)
    private String noHp;

    @Column(name = "alamat", length = 255)
    private String alamat;

    @Column(name = "tanggal_daftar")
    private LocalDate tanggalDaftar;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipe_pelanggan", nullable = false, length = 20)
    private TipePelanggan tipePelanggan = TipePelanggan.MEMBER;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public LocalDate getTanggalDaftar() {
        return tanggalDaftar;
    }

    public void setTanggalDaftar(LocalDate tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }

    public TipePelanggan getTipePelanggan() {
        return tipePelanggan;
    }

    public void setTipePelanggan(TipePelanggan tipePelanggan) {
        this.tipePelanggan = tipePelanggan;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Pelanggan other = (Pelanggan) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
