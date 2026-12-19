package com.warkop.service;

import com.warkop.entity.Pelanggan;
import com.warkop.repository.PelangganRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PelangganService {

    public static final String TIPE_MEMBER = "MEMBER";
    public static final String TIPE_NON_MEMBER = "NON_MEMBER";

    @Autowired
    private PelangganRepository pelangganRepository;

    public List<Pelanggan> getAllPelanggan() {
        List<Pelanggan> list = pelangganRepository.findAll();
        list.forEach(this::applyDefaultTipeForRead);
        return list;
    }

    public void savePelanggan(Pelanggan pelanggan) throws ServiceException {
        pelanggan.setTipePelanggan(normalizeTipe(pelanggan.getTipePelanggan(), TIPE_MEMBER));
        normalizeOptionalFields(pelanggan);
        validate(pelanggan);
        if (pelanggan.getTanggalDaftar() == null) {
            pelanggan.setTanggalDaftar(LocalDate.now());
        }
        pelangganRepository.save(pelanggan);
    }

    public Pelanggan getPelangganById(Long id) throws ServiceException {
        Pelanggan pelanggan = pelangganRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Pelanggan dengan id " + id + " tidak ditemukan"));
        applyDefaultTipeForRead(pelanggan);
        return pelanggan;
    }

    public void updatePelanggan(Long id, Pelanggan pelanggan) throws ServiceException {
        Pelanggan existing = getPelangganById(id);
        String fallbackTipe = resolveTipeForRead(existing);
        pelanggan.setTipePelanggan(normalizeTipe(pelanggan.getTipePelanggan(), fallbackTipe));
        normalizeOptionalFields(pelanggan);
        validate(pelanggan);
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

    private void applyDefaultTipeForRead(Pelanggan pelanggan) {
        if (pelanggan != null && (pelanggan.getTipePelanggan() == null || pelanggan.getTipePelanggan().trim().isEmpty())) {
            pelanggan.setTipePelanggan(resolveTipeForRead(pelanggan));
        }
    }

    private String resolveTipeForRead(Pelanggan pelanggan) {
        if (pelanggan.getTipePelanggan() != null && !pelanggan.getTipePelanggan().trim().isEmpty()) {
            return normalizeTipe(pelanggan.getTipePelanggan(), TIPE_MEMBER);
        }
        String hp = pelanggan.getNoHp();
        if (hp == null || hp.trim().isEmpty() || "-".equals(hp.trim())) {
            return TIPE_NON_MEMBER;
        }
        return TIPE_MEMBER;
    }

    private String normalizeTipe(String tipe, String fallback) {
        if (tipe == null || tipe.trim().isEmpty()) {
            return fallback;
        }
        if (TIPE_NON_MEMBER.equalsIgnoreCase(tipe.trim())) {
            return TIPE_NON_MEMBER;
        }
        return TIPE_MEMBER;
    }

    private void normalizeOptionalFields(Pelanggan pelanggan) {
        if (TIPE_NON_MEMBER.equals(pelanggan.getTipePelanggan())) {
            if (pelanggan.getNoHp() == null || pelanggan.getNoHp().trim().isEmpty()) {
                pelanggan.setNoHp("-");
            }
            if (pelanggan.getAlamat() == null || pelanggan.getAlamat().trim().isEmpty()) {
                pelanggan.setAlamat("-");
            }
        }
    }

    private void validate(Pelanggan pelanggan) throws ServiceException {
        if (pelanggan.getNama() == null || pelanggan.getNama().trim().isEmpty()) {
            throw new ServiceException("Nama pelanggan tidak boleh kosong");
        }
        if (TIPE_MEMBER.equals(pelanggan.getTipePelanggan())) {
            if (pelanggan.getNoHp() == null || pelanggan.getNoHp().trim().isEmpty() || "-".equals(pelanggan.getNoHp().trim())) {
                throw new ServiceException("No HP pelanggan member tidak boleh kosong");
            }
        } else if (pelanggan.getNoHp() == null || pelanggan.getNoHp().trim().isEmpty()) {
            throw new ServiceException("No HP pelanggan tidak boleh kosong");
        }
    }
}
