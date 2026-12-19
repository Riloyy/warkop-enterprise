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
@Table(name = "pesanan_takeaway_detail")
public class PesananTakeawayDetail {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "pesanan_takeaway_id", nullable = false)
    private PesananTakeaway pesananTakeaway;

    @ManyToOne
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    @Column(name = "jumlah", nullable = false)
    private Integer jumlah;

    @Column(name = "subtotal", nullable = false)
    private Double subtotal;

    // Constructors
    public PesananTakeawayDetail() {
    }

    public PesananTakeawayDetail(PesananTakeaway pesananTakeaway, Menu menu, Integer jumlah, Double subtotal) {
        this.pesananTakeaway = pesananTakeaway;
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

    public PesananTakeaway getPesananTakeaway() {
        return pesananTakeaway;
    }

    public void setPesananTakeaway(PesananTakeaway pesananTakeaway) {
        this.pesananTakeaway = pesananTakeaway;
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
