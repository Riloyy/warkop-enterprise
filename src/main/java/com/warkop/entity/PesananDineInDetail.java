package com.warkop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.Hibernate;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "pesanan_dine_in_detail", indexes = {
        @Index(name = "idx_dine_in_detail_order", columnList = "pesanan_dine_in_id"),
        @Index(name = "idx_dine_in_detail_menu", columnList = "menu_id")
})
public class PesananDineInDetail {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pesanan_dine_in_id", nullable = false)
    private PesananDineIn pesananDineIn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    @Column(name = "nama_menu", length = 120)
    private String namaMenu;

    @Column(name = "harga_satuan", precision = 15, scale = 2)
    private BigDecimal hargaSatuan;

    @Column(name = "jumlah", nullable = false)
    private Integer jumlah;

    @Column(name = "subtotal", nullable = false, precision = 15, scale = 2)
    private BigDecimal subtotal;

    public PesananDineInDetail() {
    }

    public PesananDineInDetail(PesananDineIn pesananDineIn, Menu menu, Integer jumlah, BigDecimal subtotal) {
        this(pesananDineIn, menu,
                menu != null ? menu.getNama() : null,
                menu != null ? menu.getHarga() : null,
                jumlah, subtotal);
    }

    public PesananDineInDetail(PesananDineIn pesananDineIn, Menu menu, String namaMenu, BigDecimal hargaSatuan,
                               Integer jumlah, BigDecimal subtotal) {
        this.pesananDineIn = pesananDineIn;
        this.menu = menu;
        this.namaMenu = namaMenu;
        this.hargaSatuan = hargaSatuan;
        this.jumlah = jumlah;
        this.subtotal = subtotal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PesananDineIn getPesananDineIn() {
        return pesananDineIn;
    }

    public void setPesananDineIn(PesananDineIn pesananDineIn) {
        this.pesananDineIn = pesananDineIn;
    }

    public Menu getMenu() {
        return menu;
    }

    public void setMenu(Menu menu) {
        this.menu = menu;
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public void setNamaMenu(String namaMenu) {
        this.namaMenu = namaMenu;
    }

    public BigDecimal getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(BigDecimal hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public Integer getJumlah() {
        return jumlah;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        PesananDineInDetail other = (PesananDineInDetail) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
