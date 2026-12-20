package com.warkop.dto;

import com.warkop.entity.Menu;

import java.math.BigDecimal;

public record MenuResponse(
        Long id,
        String nama,
        String kategori,
        BigDecimal harga,
        Integer stok
) {
    public static MenuResponse from(Menu m) {
        if (m == null) return null;
        return new MenuResponse(m.getId(), m.getNama(), m.getKategori(), m.getHarga(), m.getStok());
    }
}
