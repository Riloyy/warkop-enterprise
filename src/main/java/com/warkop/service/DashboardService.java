package com.warkop.service;

import com.warkop.dto.DashboardSummaryResponse;
import com.warkop.dto.PesananDineInResponse;
import com.warkop.dto.PesananTakeawayResponse;
import com.warkop.entity.enums.StatusPembayaran;
import com.warkop.entity.enums.TipePelanggan;
import com.warkop.repository.KaryawanRepository;
import com.warkop.repository.MenuRepository;
import com.warkop.repository.PelangganRepository;
import com.warkop.repository.PembayaranRepository;
import com.warkop.repository.PesananDineInRepository;
import com.warkop.repository.PesananTakeawayRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class DashboardService {

    private final MenuRepository menuRepository;
    private final PelangganRepository pelangganRepository;
    private final KaryawanRepository karyawanRepository;
    private final PesananDineInRepository pesananDineInRepository;
    private final PesananTakeawayRepository pesananTakeawayRepository;
    private final PembayaranRepository pembayaranRepository;

    public DashboardService(MenuRepository menuRepository,
                            PelangganRepository pelangganRepository,
                            KaryawanRepository karyawanRepository,
                            PesananDineInRepository pesananDineInRepository,
                            PesananTakeawayRepository pesananTakeawayRepository,
                            PembayaranRepository pembayaranRepository) {
        this.menuRepository = menuRepository;
        this.pelangganRepository = pelangganRepository;
        this.karyawanRepository = karyawanRepository;
        this.pesananDineInRepository = pesananDineInRepository;
        this.pesananTakeawayRepository = pesananTakeawayRepository;
        this.pembayaranRepository = pembayaranRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        long totalMenu = menuRepository.count();
        long totalPelanggan = pelangganRepository.count();
        long totalMember = pelangganRepository.countByTipePelanggan(TipePelanggan.MEMBER);
        long totalNonMember = Math.max(0L, totalPelanggan - totalMember);
        long totalKaryawan = karyawanRepository.count();

        long totalDineIn = pesananDineInRepository.count();
        long totalTakeaway = pesananTakeawayRepository.count();
        long totalPembayaran = pembayaranRepository.count();
        BigDecimal totalTerbayar = safeAmount(pembayaranRepository.sumTotalTagihan());

        BigDecimal omzetDineIn = safeAmount(pesananDineInRepository.sumTotalHargaByStatus(StatusPembayaran.LUNAS));
        BigDecimal omzetTakeaway = safeAmount(pesananTakeawayRepository.sumTotalHargaByStatus(StatusPembayaran.LUNAS));
        BigDecimal totalOmzet = omzetDineIn.add(omzetTakeaway);

        int dineInPct = totalOmzet.compareTo(BigDecimal.ZERO) > 0
                ? omzetDineIn.multiply(BigDecimal.valueOf(100))
                .divide(totalOmzet, 0, RoundingMode.HALF_UP)
                .intValue()
                : 50;
        int takeawayPct = totalOmzet.compareTo(BigDecimal.ZERO) > 0 ? (100 - dineInPct) : 50;

        BigDecimal totalBelumLunas = safeAmount(pesananDineInRepository.sumTotalHargaByStatusNot(StatusPembayaran.LUNAS))
                .add(safeAmount(pesananTakeawayRepository.sumTotalHargaByStatusNot(StatusPembayaran.LUNAS)));
        long countBelumLunas = pesananDineInRepository.countByStatusPembayaranNot(StatusPembayaran.LUNAS)
                + pesananTakeawayRepository.countByStatusPembayaranNot(StatusPembayaran.LUNAS);

        List<PesananDineInResponse> recentDineIn = pesananDineInRepository.findTop6ByOrderByIdDesc().stream()
                .map(PesananDineInResponse::from)
                .toList();
        List<PesananTakeawayResponse> recentTakeaway = pesananTakeawayRepository.findTop6ByOrderByIdDesc().stream()
                .map(PesananTakeawayResponse::from)
                .toList();

        return new DashboardSummaryResponse(
                totalMenu,
                totalPelanggan,
                totalMember,
                totalNonMember,
                totalKaryawan,
                totalDineIn,
                totalTakeaway,
                totalPembayaran,
                totalTerbayar,
                omzetDineIn,
                omzetTakeaway,
                totalOmzet,
                totalBelumLunas,
                countBelumLunas,
                dineInPct,
                takeawayPct,
                recentDineIn,
                recentTakeaway
        );
    }

    private BigDecimal safeAmount(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
