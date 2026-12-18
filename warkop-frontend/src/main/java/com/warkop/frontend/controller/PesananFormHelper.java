package com.warkop.frontend.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.Pelanggan;
import com.warkop.frontend.process.PelangganProcess;

import java.time.LocalDate;
import java.util.List;

/**
 * Helper form pesanan: pelanggan cukup diketik namanya, menu dikirim sebagai cart JSON.
 * Nama yang belum ada di daftar pelanggan dibuat otomatis (noHp/alamat "-",
 * bisa dilengkapi nanti di menu Pelanggan).
 */
final class PesananFormHelper {

    private PesananFormHelper() {
    }

    public static class CartItem {
        private Long menuId;
        private int jumlah;

        public Long getMenuId() {
            return menuId;
        }

        public void setMenuId(Long menuId) {
            this.menuId = menuId;
        }

        public int getJumlah() {
            return jumlah;
        }

        public void setJumlah(int jumlah) {
            this.jumlah = jumlah;
        }
    }

    static Long resolveOrCreatePelangganId(PelangganProcess pelangganProcess, String nama) throws Exception {
        if (nama == null || nama.trim().isEmpty()) {
            throw new ServiceException("Nama pelanggan wajib diisi");
        }
        String trimmed = nama.trim();
        Long existingId = findPelangganIdByNama(pelangganProcess, trimmed);
        if (existingId != null) {
            return existingId;
        }
        Pelanggan baru = new Pelanggan();
        baru.setNama(trimmed);
        baru.setNoHp("-");
        baru.setAlamat("-");
        baru.setTanggalDaftar(LocalDate.now());
        pelangganProcess.savePelanggan(baru);
        Long createdId = findPelangganIdByNama(pelangganProcess, trimmed);
        if (createdId == null) {
            throw new ServiceException("Gagal membuat pelanggan baru: " + trimmed);
        }
        return createdId;
    }

    private static Long findPelangganIdByNama(PelangganProcess pelangganProcess, String nama) throws Exception {
        for (Pelanggan p : pelangganProcess.getAllPelanggan()) {
            if (p.getNama() != null && p.getNama().trim().equalsIgnoreCase(nama)) {
                return p.getId();
            }
        }
        return null;
    }

    static List<CartItem> parseCartItems(String cartItemsJson) throws Exception {
        if (cartItemsJson == null || cartItemsJson.isBlank() || "[]".equals(cartItemsJson.trim())) {
            return List.of();
        }
        List<CartItem> items = new ObjectMapper().readValue(cartItemsJson, new TypeReference<List<CartItem>>() {
        });
        return items.stream().filter(i -> i.getMenuId() != null && i.getJumlah() > 0).toList();
    }
}
