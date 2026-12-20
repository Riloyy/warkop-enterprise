package com.warkop.service;

import com.warkop.entity.Karyawan;
import com.warkop.repository.KaryawanRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class KaryawanService {
    private final KaryawanRepository karyawanRepository;

    public KaryawanService(KaryawanRepository karyawanRepository) {
        this.karyawanRepository = karyawanRepository;
    }

    @Transactional(readOnly = true)
    public List<Karyawan> getAllKaryawan() {
        return karyawanRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Karyawan> getKaryawanPage(Pageable pageable) {
        return karyawanRepository.findAll(pageable);
    }

    @Transactional(rollbackFor = ServiceException.class)
    public Karyawan saveKaryawan(Karyawan karyawan) throws ServiceException {
        validate(karyawan);
        return karyawanRepository.save(karyawan);
    }

    @Transactional(readOnly = true)
    public Karyawan getKaryawanById(Long id) throws ServiceException {
        return karyawanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Karyawan dengan id " + id + " tidak ditemukan"));
    }

    @Transactional(rollbackFor = ServiceException.class)
    public Karyawan updateKaryawan(Long id, Karyawan karyawan) throws ServiceException {
        validate(karyawan);
        Karyawan existing = getKaryawanById(id);
        existing.setNama(karyawan.getNama().trim());
        existing.setJabatan(karyawan.getJabatan());
        existing.setNoHp(karyawan.getNoHp().trim());
        existing.setGaji(karyawan.getGaji());
        return karyawanRepository.save(existing);
    }

    @Transactional(rollbackFor = ServiceException.class)
    public void deleteKaryawanById(Long id) throws ServiceException {
        if (!karyawanRepository.existsById(id)) {
            throw new ResourceNotFoundException("Karyawan dengan id " + id + " tidak ditemukan");
        }
        try {
            karyawanRepository.deleteById(id);
            karyawanRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new BusinessConflictException("Karyawan tidak dapat dihapus karena masih digunakan pada transaksi pesanan");
        }
    }

    private void validate(Karyawan karyawan) throws ServiceException {
        if (karyawan.getNama() == null || karyawan.getNama().trim().isEmpty()) {
            throw new ServiceException("Nama karyawan tidak boleh kosong");
        }
        if (karyawan.getNoHp() == null || karyawan.getNoHp().trim().isEmpty()) {
            throw new ServiceException("No HP karyawan tidak boleh kosong");
        }
        if (karyawan.getGaji() == null || karyawan.getGaji().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("Gaji karyawan harus lebih dari 0");
        }
    }
}
