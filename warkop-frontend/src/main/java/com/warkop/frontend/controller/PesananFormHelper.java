package com.warkop.frontend.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.Pelanggan;
import com.warkop.frontend.model.PesananDineIn;
import com.warkop.frontend.model.PesananDineInDetail;
import com.warkop.frontend.model.PesananTakeaway;
import com.warkop.frontend.model.PesananTakeawayDetail;
import com.warkop.frontend.process.PelangganProcess;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Helper form pesanan: pelanggan cukup diketik namanya, menu dikirim sebagai cart JSON.
 * Nama yang belum ada di daftar pelanggan dibuat otomatis sebagai NON_MEMBER
 * (terpisah dari pelanggan Member yang didaftarkan melalui menu Pelanggan).
 */
final class PesananFormHelper {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private PesananFormHelper() {
    }

    public static class CartItem {
        private Long menuId;
        private int jumlah;

        public CartItem() {
        }

        public CartItem(Long menuId, int jumlah) {
            this.menuId = menuId;
            this.jumlah = jumlah;
        }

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
        baru.setTipePelanggan(Pelanggan.TIPE_NON_MEMBER);
        Pelanggan created = pelangganProcess.createPelanggan(baru);
        if (created != null && created.getId() != null) {
            return created.getId();
        }
        throw new ServiceException("Gagal membuat pelanggan baru: " + trimmed);
    }

    private static Long findPelangganIdByNama(PelangganProcess pelangganProcess, String nama) throws Exception {
        Long nonMemberMatch = null;
        List<Pelanggan> matches = pelangganProcess.findByNama(nama);
        if (matches == null) {
            return null;
        }
        for (Pelanggan p : matches) {
            if (p.getNama() != null && p.getNama().trim().equalsIgnoreCase(nama)) {
                if (p.isMember()) {
                    return p.getId();
                }
                if (nonMemberMatch == null) {
                    nonMemberMatch = p.getId();
                }
            }
        }
        return nonMemberMatch;
    }

    static List<CartItem> parseCartItems(String cartItemsJson) throws Exception {
        if (cartItemsJson == null || cartItemsJson.isBlank() || "[]".equals(cartItemsJson.trim())) {
            return List.of();
        }
        List<CartItem> items = OBJECT_MAPPER.readValue(cartItemsJson, new TypeReference<List<CartItem>>() {
        });
        return items.stream().filter(i -> i.getMenuId() != null && i.getJumlah() > 0).toList();
    }

    static String toInitialCartJson(PesananDineIn pesanan) {
        List<CartItem> items = new ArrayList<>();
        if (pesanan != null) {
            if (pesanan.getDetails() != null && !pesanan.getDetails().isEmpty()) {
                for (PesananDineInDetail d : pesanan.getDetails()) {
                    if (d.getMenu() != null && d.getMenu().getId() != null && d.getJumlah() != null && d.getJumlah() > 0) {
                        items.add(new CartItem(d.getMenu().getId(), d.getJumlah()));
                    }
                }
            } else if (pesanan.getMenu() != null && pesanan.getMenu().getId() != null
                    && pesanan.getJumlah() != null && pesanan.getJumlah() > 0) {
                items.add(new CartItem(pesanan.getMenu().getId(), pesanan.getJumlah()));
            }
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(items);
        } catch (Exception e) {
            return "[]";
        }
    }

    static String toInitialCartJson(PesananTakeaway pesanan) {
        List<CartItem> items = new ArrayList<>();
        if (pesanan != null) {
            if (pesanan.getDetails() != null && !pesanan.getDetails().isEmpty()) {
                for (PesananTakeawayDetail d : pesanan.getDetails()) {
                    if (d.getMenu() != null && d.getMenu().getId() != null && d.getJumlah() != null && d.getJumlah() > 0) {
                        items.add(new CartItem(d.getMenu().getId(), d.getJumlah()));
                    }
                }
            } else if (pesanan.getMenu() != null && pesanan.getMenu().getId() != null
                    && pesanan.getJumlah() != null && pesanan.getJumlah() > 0) {
                items.add(new CartItem(pesanan.getMenu().getId(), pesanan.getJumlah()));
            }
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(items);
        } catch (Exception e) {
            return "[]";
        }
    }
}
