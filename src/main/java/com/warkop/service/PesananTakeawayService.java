package com.warkop.service;

import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.PesananTakeaway;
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
    public void savePesananTakeaway(PesananTakeaway pesanan) throws ServiceException {
        validateBasicFields(pesanan);
        attachValidatedRelations(pesanan);

        Menu menu = pesanan.getMenu();
        int stokTersedia = menu.getStok() != null ? menu.getStok() : 0;
        if (stokTersedia < pesanan.getJumlah()) {
            throw new ServiceException("Stok menu " + menu.getNama() + " tidak mencukupi (tersisa " + stokTersedia + ")");
        }
        menu.setStok(stokTersedia - pesanan.getJumlah());
        menuRepository.save(menu);

        // Tanggal pesanan selalu hari ini, abaikan tanggal dari input.
        pesanan.setTanggalPesanan(LocalDate.now());
        if (pesanan.getStatusPembayaran() == null || pesanan.getStatusPembayaran().trim().isEmpty()) {
            pesanan.setStatusPembayaran(STATUS_BELUM_LUNAS);
        }

        String dateString = pesanan.getTanggalPesanan().format(DateTimeFormatter.ofPattern("ddMMyyyy"));
        int randomNum = 1000 + new Random().nextInt(9000);
        pesanan.setNomorPesanan("TA-" + dateString + "-" + randomNum);
        pesanan.setTotalHarga(menu.getHarga() * pesanan.getJumlah());

        pesananTakeawayRepository.save(pesanan);
    }

    @Transactional(rollbackFor = ServiceException.class)
    public void updatePesananTakeaway(Long id, PesananTakeaway pesanan) throws ServiceException {
        PesananTakeaway existing = getPesananTakeawayById(id);
        Menu oldMenu = existing.getMenu();
        int oldJumlah = existing.getJumlah() != null ? existing.getJumlah() : 0;

        validateBasicFields(pesanan);
        attachValidatedRelations(pesanan);

        Menu newMenu = pesanan.getMenu();
        int newJumlah = pesanan.getJumlah();
        if (oldMenu != null && Objects.equals(oldMenu.getId(), newMenu.getId())) {
            int availableStok = (newMenu.getStok() != null ? newMenu.getStok() : 0) + oldJumlah;
            if (availableStok < newJumlah) {
                throw new ServiceException("Stok menu " + newMenu.getNama() + " tidak mencukupi (tersisa " + availableStok + ")");
            }
            newMenu.setStok(availableStok - newJumlah);
            menuRepository.save(newMenu);
        } else {
            int newMenuStok = newMenu.getStok() != null ? newMenu.getStok() : 0;
            if (newMenuStok < newJumlah) {
                throw new ServiceException("Stok menu " + newMenu.getNama() + " tidak mencukupi (tersisa " + newMenuStok + ")");
            }
            if (oldMenu != null) {
                oldMenu.setStok((oldMenu.getStok() != null ? oldMenu.getStok() : 0) + oldJumlah);
                menuRepository.save(oldMenu);
            }
            newMenu.setStok(newMenuStok - newJumlah);
            menuRepository.save(newMenu);
        }

        pesanan.setId(existing.getId());
        pesanan.setNomorPesanan(existing.getNomorPesanan());
        // Tanggal pesanan tidak bisa diubah; tetap tanggal saat pesanan dibuat.
        pesanan.setTanggalPesanan(existing.getTanggalPesanan());
        if (pesanan.getStatusPembayaran() == null || pesanan.getStatusPembayaran().trim().isEmpty()) {
            pesanan.setStatusPembayaran(
                    existing.getStatusPembayaran() != null ? existing.getStatusPembayaran() : STATUS_BELUM_LUNAS);
        }
        pesanan.setTotalHarga(newMenu.getHarga() * newJumlah);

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
        Menu menu = existing.getMenu();
        if (menu != null && existing.getJumlah() != null && existing.getJumlah() > 0) {
            menu.setStok((menu.getStok() != null ? menu.getStok() : 0) + existing.getJumlah());
            menuRepository.save(menu);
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
        if (pesanan.getMenu() == null || pesanan.getMenu().getId() == null) {
            throw new ServiceException("Menu wajib dipilih");
        }
        if (pesanan.getMetodeAmbil() == null || pesanan.getMetodeAmbil().trim().isEmpty()) {
            throw new ServiceException("Metode ambil tidak boleh kosong");
        }
        if (pesanan.getJumlah() == null || pesanan.getJumlah() <= 0) {
            throw new ServiceException("Jumlah pesanan harus lebih dari 0");
        }
    }

    private void attachValidatedRelations(PesananTakeaway pesanan) throws ServiceException {
        Pelanggan existingPelanggan = pelangganRepository.findById(pesanan.getPelanggan().getId())
                .orElseThrow(() -> new ServiceException(
                        "Pelanggan dengan id " + pesanan.getPelanggan().getId() + " tidak ditemukan"));
        Karyawan existingKaryawan = karyawanRepository.findById(pesanan.getKaryawan().getId())
                .orElseThrow(() -> new ServiceException(
                        "Karyawan dengan id " + pesanan.getKaryawan().getId() + " tidak ditemukan"));
        Menu existingMenu = menuRepository.findById(pesanan.getMenu().getId())
                .orElseThrow(() -> new ServiceException(
                        "Menu dengan id " + pesanan.getMenu().getId() + " tidak ditemukan"));

        pesanan.setPelanggan(existingPelanggan);
        pesanan.setKaryawan(existingKaryawan);
        pesanan.setMenu(existingMenu);
    }
}
