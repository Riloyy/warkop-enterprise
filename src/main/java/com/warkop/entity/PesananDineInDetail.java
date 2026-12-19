package com.warkop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "pesanan_dine_in_detail")
public class PesananDineInDetail {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "pesanan_dine_in_id", nullable = false)
    private PesananDineIn pesananDineIn;

    @ManyToOne
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    @Column(name = "jumlah", nullable = false)
    private Integer jumlah;

    @Column(name = "subtotal", nullable = false)
    private Double subtotal;

    // Constructors
    public PesananDineInDetail() {
    }

    public PesananDineInDetail(PesananDineIn pesananDineIn, Menu menu, Integer jumlah, Double subtotal) {
        this.pesananDineIn = pesananDineIn;
        this.menu = menu;
        this.jumlah = jumlah;
        this.subtotal = subtotal;
    }

    // Getters & Setters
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
