package com.warkop.service;

import com.warkop.entity.Pelanggan;
import com.warkop.entity.enums.TipePelanggan;
import com.warkop.repository.PelangganRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class PelangganService {

    public static final String TIPE_MEMBER = TipePelanggan.MEMBER.name();
    public static final String TIPE_NON_MEMBER = TipePelanggan.NON_MEMBER.name();

    private final PelangganRepository pelangganRepository;
    private final Clock clock;

    public PelangganService(PelangganRepository pelangganRepository, Clock clock) {
        this.pelangganRepository = pelangganRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Pelanggan> getAllPelanggan() {
        List<Pelanggan> list = pelangganRepository.findAll();
        list.forEach(this::applyDefaultTipeForRead);
        return list;
    }

    @Transactional(readOnly = true)
    public Page<Pelanggan> getPelangganPage(TipePelanggan tipe, Pageable pageable) {
        Page<Pelanggan> page = (tipe != null)
                ? pelangganRepository.findByTipePelanggan(tipe, pageable)
                : pelangganRepository.findAll(pageable);
        page.getContent().forEach(this::applyDefaultTipeForRead);
        return page;
    }

    @Transactional(readOnly = true)
    public List<Pelanggan> findByNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return List.of();
        }
        List<Pelanggan> matches = pelangganRepository.findByNamaIgnoreCase(nama.trim());
        matches.forEach(this::applyDefaultTipeForRead);
        return matches;
    }

    @Transactional(rollbackFor = ServiceException.class)
    public Pelanggan savePelanggan(Pelanggan pelanggan) throws ServiceException {
        pelanggan.setTipePelanggan(pelanggan.getTipePelanggan() != null ? pelanggan.getTipePelanggan() : TipePelanggan.MEMBER);
        normalizeOptionalFields(pelanggan);
        validate(pelanggan);
        if (pelanggan.getTanggalDaftar() == null) {
            pelanggan.setTanggalDaftar(LocalDate.now(clock));
        }
        return pelangganRepository.save(pelanggan);
    }

    @Transactional(readOnly = true)
    public Pelanggan getPelangganById(Long id) throws ServiceException {
        Pelanggan pelanggan = pelangganRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pelanggan dengan id " + id + " tidak ditemukan"));
        applyDefaultTipeForRead(pelanggan);
        return pelanggan;
    }

    @Transactional(rollbackFor = ServiceException.class)
    public Pelanggan updatePelanggan(Long id, Pelanggan pelanggan) throws ServiceException {
        Pelanggan existing = getPelangganById(id);
        TipePelanggan fallbackTipe = resolveTipeForRead(existing);
        TipePelanggan targetTipe = pelanggan.getTipePelanggan() != null ? pelanggan.getTipePelanggan() : fallbackTipe;
        pelanggan.setTipePelanggan(targetTipe);
        normalizeOptionalFields(pelanggan);
        validate(pelanggan);

        existing.setNama(pelanggan.getNama().trim());
        existing.setNoHp(pelanggan.getNoHp());
        existing.setAlamat(pelanggan.getAlamat());
        existing.setTipePelanggan(targetTipe);
        if (pelanggan.getTanggalDaftar() != null) {
            existing.setTanggalDaftar(pelanggan.getTanggalDaftar());
        }
        return pelangganRepository.save(existing);
    }

    @Transactional(rollbackFor = ServiceException.class)
    public void deletePelangganById(Long id) throws ServiceException {
        if (!pelangganRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pelanggan dengan id " + id + " tidak ditemukan");
        }
        try {
            pelangganRepository.deleteById(id);
            pelangganRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new BusinessConflictException("Pelanggan tidak dapat dihapus karena masih digunakan pada transaksi pesanan");
        }
    }

    private void applyDefaultTipeForRead(Pelanggan pelanggan) {
        if (pelanggan != null && pelanggan.getTipePelanggan() == null) {
            pelanggan.setTipePelanggan(resolveTipeForRead(pelanggan));
        }
    }

    private TipePelanggan resolveTipeForRead(Pelanggan pelanggan) {
        if (pelanggan.getTipePelanggan() != null) {
            return pelanggan.getTipePelanggan();
        }
        String hp = pelanggan.getNoHp();
        if (hp == null || hp.trim().isEmpty() || "-".equals(hp.trim())) {
            return TipePelanggan.NON_MEMBER;
        }
        return TipePelanggan.MEMBER;
    }

    private void normalizeOptionalFields(Pelanggan pelanggan) {
        if (TipePelanggan.NON_MEMBER.equals(pelanggan.getTipePelanggan())) {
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
        if (TipePelanggan.MEMBER.equals(pelanggan.getTipePelanggan())) {
            if (pelanggan.getNoHp() == null || pelanggan.getNoHp().trim().isEmpty() || "-".equals(pelanggan.getNoHp().trim())) {
                throw new ServiceException("No HP pelanggan member tidak boleh kosong");
            }
        } else if (pelanggan.getNoHp() == null || pelanggan.getNoHp().trim().isEmpty()) {
            throw new ServiceException("No HP pelanggan tidak boleh kosong");
        }
    }
}
