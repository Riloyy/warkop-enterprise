package com.warkop.service;

import com.warkop.entity.Pelanggan;
import com.warkop.repository.PelangganRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PelangganService {
    @Autowired
    private PelangganRepository pelangganRepository;

    public List<Pelanggan> getAllPelanggan() {
        return pelangganRepository.findAll();
    }

    public void savePelanggan(Pelanggan pelanggan) throws ServiceException {
        validate(pelanggan);
        if (pelanggan.getTanggalDaftar() == null) {
            pelanggan.setTanggalDaftar(java.time.LocalDate.now());
        }
        pelangganRepository.save(pelanggan);
    }

    public Pelanggan getPelangganById(Long id) throws ServiceException {
        return pelangganRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Pelanggan dengan id " + id + " tidak ditemukan"));
    }

    public void updatePelanggan(Long id, Pelanggan pelanggan) throws ServiceException {
        validate(pelanggan);
        Pelanggan existing = getPelangganById(id);
        pelanggan.setId(existing.getId());
        if (pelanggan.getTanggalDaftar() == null) {
            pelanggan.setTanggalDaftar(existing.getTanggalDaftar());
        }
        pelangganRepository.save(pelanggan);
    }

    public void deletePelangganById(Long id) throws ServiceException {
        if (!pelangganRepository.existsById(id)) {
            throw new ServiceException("Pelanggan dengan id " + id + " tidak ditemukan");
        }
        try {
            pelangganRepository.deleteById(id);
            pelangganRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Pelanggan tidak dapat dihapus karena masih digunakan pada transaksi pesanan");
        }
    }

    private void validate(Pelanggan pelanggan) throws ServiceException {
        if (pelanggan.getNama() == null || pelanggan.getNama().trim().isEmpty()) {
            throw new ServiceException("Nama pelanggan tidak boleh kosong");
        }
        if (pelanggan.getNoHp() == null || pelanggan.getNoHp().trim().isEmpty()) {
            throw new ServiceException("No HP pelanggan tidak boleh kosong");
        }
    }
}
