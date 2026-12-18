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
import java.util.List;
import java.util.Objects;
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
        return pesananTakeawayRepository.findAll();
    }

    public PesananTakeaway getPesananTakeawayById(Long id) throws ServiceException {
        return pesananTakeawayRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Pesanan Takeaway dengan id " + id + " tidak ditemukan"));
    }

    @Transactional(rollbackFor = ServiceException.class)
    public PesananTakeaway savePesananTakeaway(PesananTakeaway pesanan) throws ServiceException {
        validateBasicFields(pesanan);
        attachValidatedRelations(pesanan);

        // Validasi dan kurangi stok untuk semua detail items
        double totalHarga = 0;
        for (PesananTakeawayDetail detail : pesanan.getDetails()) {
            if (detail.getMenu() == null || detail.getMenu().getId() == null) {
                throw new ServiceException("Menu dalam detail tidak boleh kosong");
            }
            if (detail.getJumlah() == null || detail.getJumlah() <= 0) {
                throw new ServiceException("Jumlah dalam detail harus lebih dari 0");
            }

            Menu menu = menuRepository.findById(detail.getMenu().getId())
                    .orElseThrow(() -> new ServiceException(
                            "Menu dengan id " + detail.getMenu().getId() + " tidak ditemukan"));

            int stokTersedia = menu.getStok() != null ? menu.getStok() : 0;
            if (stokTersedia < detail.getJumlah()) {
                throw new ServiceException("Stok menu " + menu.getNama() + " tidak mencukupi (tersisa " + stokTersedia + ")");
            }

            menu.setStok(stokTersedia - detail.getJumlah());
            menuRepository.save(menu);

            detail.setMenu(menu);
            detail.setSubtotal(menu.getHarga() * detail.getJumlah());
            totalHarga += detail.getSubtotal();
        }

        // Tanggal pesanan selalu hari ini
        pesanan.setTanggalPesanan(LocalDate.now());
        if (pesanan.getStatusPembayaran() == null || pesanan.getStatusPembayaran().trim().isEmpty()) {
            pesanan.setStatusPembayaran(STATUS_BELUM_LUNAS);
        }

        String dateString = pesanan.getTanggalPesanan().format(DateTimeFormatter.ofPattern("ddMMyyyy"));
        int randomNum = 1000 + new Random().nextInt(9000);
        pesanan.setNomorPesanan("TA-" + dateString + "-" + randomNum);
        pesanan.setTotalHarga(totalHarga);

        // Set bidirectional relationship
        for (PesananTakeawayDetail detail : pesanan.getDetails()) {
            detail.setPesananTakeaway(pesanan);
        }

        pesananTakeawayRepository.save(pesanan);
        return pesanan;
    }

    @Transactional(rollbackFor = ServiceException.class)
    public void updatePesananTakeaway(Long id, PesananTakeaway pesanan) throws ServiceException {
        PesananTakeaway existing = getPesananTakeawayById(id);

        validateBasicFields(pesanan);
        attachValidatedRelations(pesanan);

        // Return old stok untuk detail yang dihapus
        for (PesananTakeawayDetail oldDetail : existing.getDetails()) {
            Menu menu = oldDetail.getMenu();
            if (menu != null) {
                menu.setStok((menu.getStok() != null ? menu.getStok() : 0) + oldDetail.getJumlah());
                menuRepository.save(menu);
            }
        }

        // Validasi dan kurangi stok untuk detail baru
        double totalHarga = 0;
        for (PesananTakeawayDetail detail : pesanan.getDetails()) {
            if (detail.getMenu() == null || detail.getMenu().getId() == null) {
                throw new ServiceException("Menu dalam detail tidak boleh kosong");
            }
            if (detail.getJumlah() == null || detail.getJumlah() <= 0) {
                throw new ServiceException("Jumlah dalam detail harus lebih dari 0");
            }

            Menu menu = menuRepository.findById(detail.getMenu().getId())
                    .orElseThrow(() -> new ServiceException(
                            "Menu dengan id " + detail.getMenu().getId() + " tidak ditemukan"));

            int stokTersedia = menu.getStok() != null ? menu.getStok() : 0;
            if (stokTersedia < detail.getJumlah()) {
                throw new ServiceException("Stok menu " + menu.getNama() + " tidak mencukupi (tersisa " + stokTersedia + ")");
            }

            menu.setStok(stokTersedia - detail.getJumlah());
            menuRepository.save(menu);

            detail.setMenu(menu);
            detail.setSubtotal(menu.getHarga() * detail.getJumlah());
            totalHarga += detail.getSubtotal();
        }

        // Keep existing id dan nomorPesanan
        pesanan.setId(existing.getId());
        pesanan.setNomorPesanan(existing.getNomorPesanan());
        pesanan.setTanggalPesanan(existing.getTanggalPesanan());
        if (pesanan.getStatusPembayaran() == null || pesanan.getStatusPembayaran().trim().isEmpty()) {
            pesanan.setStatusPembayaran(
                    existing.getStatusPembayaran() != null ? existing.getStatusPembayaran() : STATUS_BELUM_LUNAS);
        }
        pesanan.setTotalHarga(totalHarga);

        // Set bidirectional relationship
        for (PesananTakeawayDetail detail : pesanan.getDetails()) {
            detail.setPesananTakeaway(pesanan);
        }

        pesananTakeawayRepository.save(pesanan);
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
        // Return stok untuk semua detail items
        for (PesananTakeawayDetail detail : existing.getDetails()) {
            Menu menu = detail.getMenu();
            if (menu != null && detail.getJumlah() != null && detail.getJumlah() > 0) {
                menu.setStok((menu.getStok() != null ? menu.getStok() : 0) + detail.getJumlah());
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
        if (pesanan.getDetails() == null || pesanan.getDetails().isEmpty()) {
            throw new ServiceException("Minimal 1 menu harus dipilih dalam detail pesanan");
        }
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
