package com.warkop.frontend.model;

public class PesananDineInDetail {
    private Long id;
    private Menu menu = new Menu();
    private Integer jumlah;
    private Double subtotal;

    public PesananDineInDetail() {
    }

    public PesananDineInDetail(Menu menu, Integer jumlah, Double subtotal) {
        this.menu = menu;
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

    public Integer getJumlah() {
        return jumlah;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }
}
