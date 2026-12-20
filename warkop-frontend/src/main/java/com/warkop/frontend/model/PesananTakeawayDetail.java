package com.warkop.frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PesananTakeawayDetail {
    private Long id;
    private Menu menu = new Menu();
    private String namaMenu;
    private BigDecimal hargaSatuan;
    private Integer jumlah;
    private BigDecimal subtotal;

    public PesananTakeawayDetail() {
    }

    public PesananTakeawayDetail(Menu menu, Integer jumlah, BigDecimal subtotal) {
        this.menu = menu;
        this.namaMenu = menu != null ? menu.getNama() : null;
        this.hargaSatuan = menu != null ? menu.getHarga() : null;
        this.jumlah = jumlah;
        this.subtotal = subtotal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    @JsonIgnore
    public String getEffectiveNamaMenu() {
        if (namaMenu != null && !namaMenu.isBlank()) {
            return namaMenu;
        }
        return (menu != null && menu.getNama() != null && !menu.getNama().isBlank()) ? menu.getNama() : "-";
    }

    @JsonIgnore
    public BigDecimal getEffectiveHargaSatuan() {
        if (hargaSatuan != null) {
            return hargaSatuan;
        }
        if (subtotal != null && jumlah != null && jumlah > 0) {
            return subtotal.divide(BigDecimal.valueOf(jumlah), 2, RoundingMode.HALF_UP);
        }
        return (menu != null && menu.getHarga() != null) ? menu.getHarga() : BigDecimal.ZERO;
    }
}
