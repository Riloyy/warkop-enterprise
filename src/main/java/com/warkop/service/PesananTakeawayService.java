package com.warkop.service;

import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.PesananTakeaway;
import com.warkop.entity.PesananTakeawayDetail;
import com.warkop.repository.KaryawanRepository;
import com.warkop.repository.MenuRepository;
import com.warkop.repository.PelangganRepository;
import com.warkop.repository.PesananTakeawayRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class PesananTakeawayService {

    public static final String STATUS_BELUM_LUNAS = "BELUM_LUNAS";
    public static final String STATUS_LUNAS = "LUNAS";

    @Autowired
    private PesananTakeawayRepository pesananTakeawayRepository;

    @Autowired
    private PelangganRepository pelangganRepository;

    @Autowired
    private KaryawanRepository karyawanRepository;

    @Autowired
    private MenuRepository menuRepository;

    public List<PesananTakeaway> getAllPesananTakeaway() {
        List<PesananTakeaway> list = new ArrayList<>(pesananTakeawayRepository.findAll());
        list.sort(Comparator.comparing(PesananTakeaway::getId, Comparator.nullsLast(Comparator.reverseOrder())));
        return list;
    }

    public PesananTakeaway getPesananTakeawayById(Long id) throws ServiceException {
        return pesananTakeawayRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Pesanan Takeaway dengan id " + id + " tidak ditemukan"));
    }

    @Transactional(rollbackFor = ServiceException.class)
    public void savePesananTakeaway(PesananTakeaway pesanan) throws ServiceException {
        validateBasicFields(pesanan);
        attachValidatedRelations(pesanan);

        Map<Long, Integer> requestedItems = extractNormalizedItems(pesanan);
        List<PesananTakeawayDetail> resolvedDetails = new ArrayList<>();
        double totalHarga = 0.0;
        int totalJumlah = 0;
        Menu firstMenu = null;

        for (Map.Entry<Long, Integer> entry : requestedItems.entrySet()) {
            Long menuId = entry.getKey();
            int qty = entry.getValue();
            Menu menu = menuRepository.findById(menuId)
                    .orElseThrow(() -> new ServiceException("Menu dengan id " + menuId + " tidak ditemukan"));

            int stokTersedia = menu.getStok() != null ? menu.getStok() : 0;
            if (stokTersedia < qty) {
                throw new ServiceException("Stok menu " + menu.getNama() + " tidak mencukupi (tersisa " + stokTersedia + ")");
            }
            menu.setStok(stokTersedia - qty);
            menuRepository.save(menu);

            double subtotal = menu.getHarga() * qty;
            resolvedDetails.add(new PesananTakeawayDetail(pesanan, menu, qty, subtotal));
            totalHarga += subtotal;
            totalJumlah += qty;
            if (firstMenu == null) {
                firstMenu = menu;
            }
        }

        // Tanggal pesanan selalu hari ini, abaikan tanggal dari input.
        pesanan.setTanggalPesanan(LocalDate.now());
        pesanan.setStatusPembayaran(normalizeStatus(pesanan.getStatusPembayaran(), STATUS_BELUM_LUNAS));

        String dateString = pesanan.getTanggalPesanan().format(DateTimeFormatter.ofPattern("ddMMyyyy"));
        int randomNum = 1000 + new Random().nextInt(9000);
        pesanan.setNomorPesanan("TA-" + dateString + "-" + randomNum);
        pesanan.setMenu(firstMenu);
        pesanan.setJumlah(totalJumlah);
        pesanan.setTotalHarga(totalHarga);
        pesanan.setDetails(resolvedDetails);

        pesananTakeawayRepository.save(pesanan);
    }

    @Transactional(rollbackFor = ServiceException.class)
    public void updatePesananTakeaway(Long id, PesananTakeaway pesanan) throws ServiceException {
        PesananTakeaway existing = getPesananTakeawayById(id);

        validateBasicFields(pesanan);
        attachValidatedRelations(pesanan);

        Map<Long, Integer> requestedItems = extractNormalizedItems(pesanan);
        Map<Long, Menu> touchedMenus = new LinkedHashMap<>();

        // Kembalikan stok dari item pesanan lama terlebih dahulu.
        if (existing.getDetails() != null && !existing.getDetails().isEmpty()) {
            for (PesananTakeawayDetail oldDetail : existing.getDetails()) {
                Menu oldMenu = oldDetail.getMenu();
                int oldQty = oldDetail.getJumlah() != null ? oldDetail.getJumlah() : 0;
                if (oldMenu != null && oldMenu.getId() != null && oldQty > 0) {
                    Menu managed = touchedMenus.computeIfAbsent(oldMenu.getId(), k -> oldMenu);
                    managed.setStok((managed.getStok() != null ? managed.getStok() : 0) + oldQty);
                }
            }
        } else if (existing.getMenu() != null && existing.getMenu().getId() != null
                && existing.getJumlah() != null && existing.getJumlah() > 0) {
            Menu oldMenu = existing.getMenu();
            Menu managed = touchedMenus.computeIfAbsent(oldMenu.getId(), k -> oldMenu);
            managed.setStok((managed.getStok() != null ? managed.getStok() : 0) + existing.getJumlah());
        }

        List<PesananTakeawayDetail> newDetails = new ArrayList<>();
        double totalHarga = 0.0;
        int totalJumlah = 0;
        Menu firstMenu = null;

        for (Map.Entry<Long, Integer> entry : requestedItems.entrySet()) {
            Long menuId = entry.getKey();
            int qty = entry.getValue();
            Menu menu = touchedMenus.get(menuId);
            if (menu == null) {
                menu = menuRepository.findById(menuId)
                        .orElseThrow(() -> new ServiceException("Menu dengan id " + menuId + " tidak ditemukan"));
                touchedMenus.put(menuId, menu);
            }

            int stokTersedia = menu.getStok() != null ? menu.getStok() : 0;
            if (stokTersedia < qty) {
                throw new ServiceException("Stok menu " + menu.getNama() + " tidak mencukupi (tersisa " + stokTersedia + ")");
            }
            menu.setStok(stokTersedia - qty);

            double subtotal = menu.getHarga() * qty;
            newDetails.add(new PesananTakeawayDetail(existing, menu, qty, subtotal));
            totalHarga += subtotal;
            totalJumlah += qty;
            if (firstMenu == null) {
                firstMenu = menu;
            }
        }

        for (Menu m : touchedMenus.values()) {
            menuRepository.save(m);
        }

        existing.setPelanggan(pesanan.getPelanggan());
        existing.setKaryawan(pesanan.getKaryawan());
        existing.setMetodeAmbil(pesanan.getMetodeAmbil());
        existing.setCatatan(pesanan.getCatatan());
        existing.setMenu(firstMenu);
        existing.setJumlah(totalJumlah);
        existing.setTotalHarga(totalHarga);
        existing.setStatusPembayaran(normalizeStatus(
                pesanan.getStatusPembayaran(),
                existing.getStatusPembayaran() != null ? existing.getStatusPembayaran() : STATUS_BELUM_LUNAS));

        existing.getDetails().clear();
        existing.getDetails().addAll(newDetails);

        pesananTakeawayRepository.save(existing);
    }

    @Transactional(rollbackFor = ServiceException.class)
    public PesananTakeaway bayarPesananTakeaway(Long id) throws ServiceException {
        PesananTakeaway existing = getPesananTakeawayById(id);
        existing.setStatusPembayaran(STATUS_LUNAS);
        pesananTakeawayRepository.save(existing);
        return existing;
    }

    @Transactional(rollbackFor = ServiceException.class)
    public void deletePesananTakeawayById(Long id) throws ServiceException {
        PesananTakeaway existing = getPesananTakeawayById(id);
        if (existing.getDetails() != null && !existing.getDetails().isEmpty()) {
            Map<Long, Menu> restoredMenus = new LinkedHashMap<>();
            for (PesananTakeawayDetail detail : existing.getDetails()) {
                Menu menu = detail.getMenu();
                int qty = detail.getJumlah() != null ? detail.getJumlah() : 0;
                if (menu != null && qty > 0) {
                    Menu target = menu.getId() != null
                            ? restoredMenus.computeIfAbsent(menu.getId(), k -> menu)
                            : menu;
                    target.setStok((target.getStok() != null ? target.getStok() : 0) + qty);
                    if (menu.getId() == null) {
                        menuRepository.save(target);
                    }
                }
            }
            for (Menu m : restoredMenus.values()) {
                menuRepository.save(m);
            }
        } else {
            Menu menu = existing.getMenu();
            if (menu != null && existing.getJumlah() != null && existing.getJumlah() > 0) {
                menu.setStok((menu.getStok() != null ? menu.getStok() : 0) + existing.getJumlah());
                menuRepository.save(menu);
            }
        }
        pesananTakeawayRepository.deleteById(id);
    }

    private void validateBasicFields(PesananTakeaway pesanan) throws ServiceException {
        if (pesanan.getPelanggan() == null || pesanan.getPelanggan().getId() == null) {
            throw new ServiceException("Pelanggan wajib dipilih");
        }
        if (pesanan.getKaryawan() == null || pesanan.getKaryawan().getId() == null) {
            throw new ServiceException("Karyawan wajib dipilih");
        }
        if (pesanan.getMetodeAmbil() == null || pesanan.getMetodeAmbil().trim().isEmpty()) {
            throw new ServiceException("Metode ambil tidak boleh kosong");
        }
        boolean hasDetails = pesanan.getDetails() != null && !pesanan.getDetails().isEmpty();
        if (!hasDetails) {
            if (pesanan.getMenu() == null || pesanan.getMenu().getId() == null) {
                throw new ServiceException("Menu wajib dipilih");
            }
            if (pesanan.getJumlah() == null || pesanan.getJumlah() <= 0) {
                throw new ServiceException("Jumlah pesanan harus lebih dari 0");
            }
        }
    }

    private Map<Long, Integer> extractNormalizedItems(PesananTakeaway pesanan) throws ServiceException {
        Map<Long, Integer> items = new LinkedHashMap<>();
        if (pesanan.getDetails() != null && !pesanan.getDetails().isEmpty()) {
            for (PesananTakeawayDetail detail : pesanan.getDetails()) {
                if (detail.getMenu() == null || detail.getMenu().getId() == null) {
                    throw new ServiceException("Menu wajib dipilih");
                }
                if (detail.getJumlah() == null || detail.getJumlah() <= 0) {
                    throw new ServiceException("Jumlah pesanan harus lebih dari 0");
                }
                items.merge(detail.getMenu().getId(), detail.getJumlah(), Integer::sum);
            }
        } else {
            items.put(pesanan.getMenu().getId(), pesanan.getJumlah());
        }
        return items;
    }

    private String normalizeStatus(String status, String fallback) {
        if (status == null || status.trim().isEmpty()) {
            return fallback;
        }
        if (STATUS_LUNAS.equalsIgnoreCase(status.trim())) {
            return STATUS_LUNAS;
        }
        return STATUS_BELUM_LUNAS;
    }

    private void attachValidatedRelations(PesananTakeaway pesanan) throws ServiceException {
        Pelanggan existingPelanggan = pelangganRepository.findById(pesanan.getPelanggan().getId())
                .orElseThrow(() -> new ServiceException(
                        "Pelanggan dengan id " + pesanan.getPelanggan().getId() + " tidak ditemukan"));
        Karyawan existingKaryawan = karyawanRepository.findById(pesanan.getKaryawan().getId())
                .orElseThrow(() -> new ServiceException(
                        "Karyawan dengan id " + pesanan.getKaryawan().getId() + " tidak ditemukan"));

        pesanan.setPelanggan(existingPelanggan);
        pesanan.setKaryawan(existingKaryawan);
    }
}
