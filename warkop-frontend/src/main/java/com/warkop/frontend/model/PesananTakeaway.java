package com.warkop.frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PesananTakeaway {
    private Long id;
    private String nomorPesanan;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate tanggalPesanan;

    private Pelanggan pelanggan = new Pelanggan();
    private Karyawan karyawan = new Karyawan();
    private Menu menu = new Menu();
    private String metodeAmbil;
    private Integer jumlah;
    private BigDecimal totalHarga;
    private String catatan;
    private String statusPembayaran = "BELUM_LUNAS";
    private String metodePembayaran;
    private BigDecimal uangBayar;
    private BigDecimal kembalian;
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

    @JsonIgnore
    public String getMetodePembayaranLabel() {
        if (metodePembayaran == null || metodePembayaran.isBlank()) {
            return "LUNAS".equals(statusPembayaran) ? "QRIS" : "-";
        }
        return switch (metodePembayaran.trim().toUpperCase()) {
            case "TUNAI" -> "Tunai";
            case "TRANSFER" -> "Transfer Bank";
            case "QRIS" -> "QRIS";
            default -> metodePembayaran;
        };
    }

    public List<PesananTakeawayDetail> getDetails() {
        return details;
    }

    public void setDetails(List<PesananTakeawayDetail> details) {
        this.details = details != null ? details : new ArrayList<>();
    }

    @JsonIgnore
    public List<String> getMenuItems() {
        List<String> items = new ArrayList<>();
        if (details != null && !details.isEmpty()) {
            for (PesananTakeawayDetail d : details) {
                String nama = d.getEffectiveNamaMenu();
                if (nama != null && !"-".equals(nama)) {
                    int qty = d.getJumlah() != null ? d.getJumlah() : 1;
                    items.add(nama + " × " + qty);
                }
            }
        }
        if (items.isEmpty() && menu != null && menu.getNama() != null) {
            int qty = jumlah != null ? jumlah : 1;
            items.add(menu.getNama() + " × " + qty);
        }
        return items;
    }

    @JsonIgnore
    public String getMenuLabel() {
        List<String> items = getMenuItems();
        return items.isEmpty() ? "-" : String.join(", ", items);
    }

    @JsonIgnore
    public int getJumlahTotal() {
        if (details != null && !details.isEmpty()) {
            return details.stream()
                    .mapToInt(d -> d.getJumlah() != null ? d.getJumlah() : 0)
                    .sum();
        }
        return jumlah != null ? jumlah : 0;
    }
}
