package com.warkop.frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class Pelanggan {
    public static final String TIPE_MEMBER = "MEMBER";
    public static final String TIPE_NON_MEMBER = "NON_MEMBER";

    private Long id;
    private String nama;
    private String noHp;
    private String alamat;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate tanggalDaftar;

    private String tipePelanggan;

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

    public String getTipePelanggan() {
        return tipePelanggan;
    }

    public void setTipePelanggan(String tipePelanggan) {
        this.tipePelanggan = tipePelanggan;
    }

    @JsonIgnore
    public String getEffectiveTipePelanggan() {
        if (tipePelanggan != null && !tipePelanggan.trim().isEmpty()) {
            return TIPE_NON_MEMBER.equalsIgnoreCase(tipePelanggan.trim()) ? TIPE_NON_MEMBER : TIPE_MEMBER;
        }
        if (noHp == null || noHp.trim().isEmpty() || "-".equals(noHp.trim())) {
            return TIPE_NON_MEMBER;
        }
        return TIPE_MEMBER;
    }

    @JsonIgnore
    public boolean isMember() {
        return TIPE_MEMBER.equals(getEffectiveTipePelanggan());
    }

    @JsonIgnore
    public String getTipeLabel() {
        return isMember() ? "Member" : "Non-Member";
    }
}
