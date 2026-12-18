package com.warkop.service;

import com.warkop.entity.Karyawan;
import com.warkop.repository.KaryawanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KaryawanService {
    @Autowired
    private KaryawanRepository karyawanRepository;

    public List<Karyawan> getAllKaryawan() {
        return karyawanRepository.findAll();
    }

    public void saveKaryawan(Karyawan karyawan) throws ServiceException {
        validate(karyawan);
        karyawanRepository.save(karyawan);
    }

    public Karyawan getKaryawanById(Long id) throws ServiceException {
        return karyawanRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Karyawan dengan id " + id + " tidak ditemukan"));
    }

    public void updateKaryawan(Long id, Karyawan karyawan) throws ServiceException {
        validate(karyawan);
        Karyawan existing = getKaryawanById(id);
        karyawan.setId(existing.getId());
        karyawanRepository.save(karyawan);
    }

    public void deleteKaryawanById(Long id) throws ServiceException {
        if (!karyawanRepository.existsById(id)) {
            throw new ServiceException("Karyawan dengan id " + id + " tidak ditemukan");
        }
        try {
            karyawanRepository.deleteById(id);
            karyawanRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Karyawan tidak dapat dihapus karena masih digunakan pada transaksi pesanan");
        }
    }

    private void validate(Karyawan karyawan) throws ServiceException {
        if (karyawan.getNama() == null || karyawan.getNama().trim().isEmpty()) {
            throw new ServiceException("Nama karyawan tidak boleh kosong");
        }
        if (karyawan.getNoHp() == null || karyawan.getNoHp().trim().isEmpty()) {
            throw new ServiceException("No HP karyawan tidak boleh kosong");
        }
        if (karyawan.getGaji() == null || karyawan.getGaji() <= 0) {
            throw new ServiceException("Gaji karyawan harus lebih dari 0");
        }
    }
}
