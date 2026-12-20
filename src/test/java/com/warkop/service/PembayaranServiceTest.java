package com.warkop.service;

import com.warkop.dto.PembayaranSummaryResponse;
import com.warkop.entity.Pembayaran;
import com.warkop.entity.enums.JenisPesanan;
import com.warkop.entity.enums.MetodePembayaran;
import com.warkop.entity.enums.StatusTransaksiPembayaran;
import com.warkop.repository.PembayaranRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PembayaranServiceTest {

    @Mock
    private PembayaranRepository pembayaranRepository;

    private PembayaranService pembayaranService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-20T05:00:00Z"), ZoneId.of("Asia/Jakarta"));
        pembayaranService = new PembayaranService(pembayaranRepository, new TransactionCodeGenerator(clock), clock);
    }

    @Test
    void catatPembayaranShouldGeneratePayCodeAndTimestamp() {
        when(pembayaranRepository.save(any(Pembayaran.class))).thenAnswer(inv -> inv.getArgument(0));

        Pembayaran saved = pembayaranService.catatPembayaranPesanan(
                JenisPesanan.DINE_IN, 5L, "DI-20261220-ABCDEF12",
                "Budi Santoso", "Andi Pratama", MetodePembayaran.TUNAI,
                new BigDecimal("24000.00"), new BigDecimal("50000.00"), new BigDecimal("26000.00"), "Meja: Meja 04");

        assertNotNull(saved.getKodePembayaran());
        assertTrue(saved.getKodePembayaran().startsWith("PAY-20261220-"));
        assertEquals(StatusTransaksiPembayaran.BERHASIL, saved.getStatus());
        assertEquals(MetodePembayaran.TUNAI, saved.getMetodePembayaran());
        assertEquals(0, new BigDecimal("26000.00").compareTo(saved.getKembalian()));
        assertNotNull(saved.getWaktuBayar());
    }

    @Test
    void getAllShouldQuerySortedByNewestIdFirst() {
        Pembayaran p2 = new Pembayaran();
        p2.setId(2L);
        Pembayaran p1 = new Pembayaran();
        p1.setId(1L);
        when(pembayaranRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))).thenReturn(List.of(p2, p1));

        List<Pembayaran> result = pembayaranService.getAllPembayaran();
        assertEquals(2L, result.get(0).getId());
        assertEquals(1L, result.get(1).getId());
    }

    @Test
    void getSummaryShouldAggregateFromRepository() {
        when(pembayaranRepository.count()).thenReturn(3L);
        when(pembayaranRepository.countByMetodePembayaran(MetodePembayaran.TUNAI)).thenReturn(1L);
        when(pembayaranRepository.countByMetodePembayaran(MetodePembayaran.QRIS)).thenReturn(1L);
        when(pembayaranRepository.countByMetodePembayaran(MetodePembayaran.TRANSFER)).thenReturn(1L);
        when(pembayaranRepository.sumTotalTagihan()).thenReturn(new BigDecimal("60000.00"));
        when(pembayaranRepository.sumTotalTagihanByMetode(MetodePembayaran.TUNAI)).thenReturn(new BigDecimal("12000.00"));
        when(pembayaranRepository.sumTotalTagihanByMetode(MetodePembayaran.QRIS)).thenReturn(new BigDecimal("28000.00"));
        when(pembayaranRepository.sumTotalTagihanByMetode(MetodePembayaran.TRANSFER)).thenReturn(new BigDecimal("20000.00"));

        PembayaranSummaryResponse summary = pembayaranService.getSummary();
        assertEquals(3L, summary.totalCount());
        assertEquals(0, new BigDecimal("60000.00").compareTo(summary.totalSemua()));
        assertEquals(0, new BigDecimal("28000.00").compareTo(summary.totalQris()));
    }

    @Test
    void getByIdShouldThrowResourceNotFoundWhenMissing() {
        when(pembayaranRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> pembayaranService.getPembayaranById(99L));
    }
}
