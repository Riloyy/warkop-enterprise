package com.warkop.service;

import com.warkop.dto.PembayaranSummaryResponse;
import com.warkop.entity.Pembayaran;
import com.warkop.entity.enums.JenisPesanan;
import com.warkop.entity.enums.MetodePembayaran;
import com.warkop.entity.enums.StatusTransaksiPembayaran;
import com.warkop.repository.PembayaranRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PembayaranService {

    public static final String STATUS_BERHASIL = StatusTransaksiPembayaran.BERHASIL.name();
    public static final String JENIS_DINE_IN = JenisPesanan.DINE_IN.name();
    public static final String JENIS_TAKEAWAY = JenisPesanan.TAKEAWAY.name();

    private final PembayaranRepository pembayaranRepository;
    private final TransactionCodeGenerator codeGenerator;
    private final Clock clock;

    public PembayaranService(PembayaranRepository pembayaranRepository,
                             TransactionCodeGenerator codeGenerator,
                             Clock clock) {
        this.pembayaranRepository = pembayaranRepository;
        this.codeGenerator = codeGenerator;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Pembayaran> getAllPembayaran() {
        return pembayaranRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public Page<Pembayaran> getPembayaranPage(MetodePembayaran metode, Pageable pageable) {
        if (metode != null) {
            return pembayaranRepository.findByMetodePembayaran(metode, pageable);
        }
        return pembayaranRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public PembayaranSummaryResponse getSummary() {
        long totalCount = pembayaranRepository.count();
        long countTunai = pembayaranRepository.countByMetodePembayaran(MetodePembayaran.TUNAI);
        long countQris = pembayaranRepository.countByMetodePembayaran(MetodePembayaran.QRIS);
        long countTransfer = pembayaranRepository.countByMetodePembayaran(MetodePembayaran.TRANSFER);

        BigDecimal totalSemua = safeAmount(pembayaranRepository.sumTotalTagihan());
        BigDecimal totalTunai = safeAmount(pembayaranRepository.sumTotalTagihanByMetode(MetodePembayaran.TUNAI));
        BigDecimal totalQris = safeAmount(pembayaranRepository.sumTotalTagihanByMetode(MetodePembayaran.QRIS));
        BigDecimal totalTransfer = safeAmount(pembayaranRepository.sumTotalTagihanByMetode(MetodePembayaran.TRANSFER));

        return new PembayaranSummaryResponse(
                totalCount, countTunai, countQris, countTransfer,
                totalSemua, totalTunai, totalQris, totalTransfer
        );
    }

    @Transactional(readOnly = true)
    public Pembayaran getPembayaranById(Long id) throws ServiceException {
        return pembayaranRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pembayaran dengan id " + id + " tidak ditemukan"));
    }

    @Transactional(readOnly = true)
    public List<Pembayaran> getPembayaranByPesanan(String jenisPesanan, Long pesananId) {
        JenisPesanan jenis = JenisPesanan.fromStringOrNull(jenisPesanan);
        if (jenis == null || pesananId == null) {
            return List.of();
        }
        return pembayaranRepository.findByJenisPesananAndPesananId(jenis, pesananId);
    }

    @Transactional(rollbackFor = ServiceException.class)
    public Pembayaran catatPembayaranPesanan(
            JenisPesanan jenisPesanan,
            Long pesananId,
            String nomorPesanan,
            String namaPelanggan,
            String namaKasir,
            MetodePembayaran metodePembayaran,
            BigDecimal totalTagihan,
            BigDecimal uangBayar,
            BigDecimal kembalian,
            String keterangan) {
        LocalDateTime now = LocalDateTime.now(clock);

        Pembayaran p = new Pembayaran();
        p.setKodePembayaran(codeGenerator.generate("PAY", now.toLocalDate()));
        p.setJenisPesanan(jenisPesanan);
        p.setPesananId(pesananId);
        p.setNomorPesanan(nomorPesanan != null ? nomorPesanan : "-");
        p.setNamaPelanggan(namaPelanggan != null ? namaPelanggan : "-");
        p.setNamaKasir(namaKasir != null ? namaKasir : "-");
        p.setMetodePembayaran(metodePembayaran != null ? metodePembayaran : MetodePembayaran.QRIS);
        BigDecimal total = safeAmount(totalTagihan);
        p.setTotalTagihan(total);
        p.setUangBayar(uangBayar != null ? uangBayar : total);
        p.setKembalian(kembalian != null ? kembalian : BigDecimal.ZERO);
        p.setStatus(StatusTransaksiPembayaran.BERHASIL);
        p.setWaktuBayar(now);
        p.setKeterangan(keterangan);
        return pembayaranRepository.save(p);
    }

    private BigDecimal safeAmount(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
