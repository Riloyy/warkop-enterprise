package com.warkop.service;

import com.warkop.entity.Pembayaran;
import com.warkop.repository.PembayaranRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

    @InjectMocks
    private PembayaranService pembayaranService;

    @Test
    void catatPembayaranShouldGeneratePayCodeAndTimestamp() {
        when(pembayaranRepository.save(any(Pembayaran.class))).thenAnswer(inv -> inv.getArgument(0));

        Pembayaran saved = pembayaranService.catatPembayaranPesanan(
                PembayaranService.JENIS_DINE_IN, 5L, "DI-19122026-1005",
                "Budi Santoso", "Andi Pratama", "TUNAI", 24000.0, 50000.0, 26000.0, "Meja: Meja 04");

        assertNotNull(saved.getKodePembayaran());
        assertTrue(saved.getKodePembayaran().startsWith("PAY-"));
        assertEquals("BERHASIL", saved.getStatus());
        assertEquals("TUNAI", saved.getMetodePembayaran());
        assertEquals(26000.0, saved.getKembalian());
        assertNotNull(saved.getWaktuBayar());
    }

    @Test
    void getAllShouldReturnSortedByNewestIdFirst() {
        Pembayaran p1 = new Pembayaran();
        p1.setId(1L);
        Pembayaran p2 = new Pembayaran();
        p2.setId(2L);
        when(pembayaranRepository.findAll()).thenReturn(List.of(p1, p2));

        List<Pembayaran> result = pembayaranService.getAllPembayaran();
        assertEquals(2L, result.get(0).getId());
        assertEquals(1L, result.get(1).getId());
    }

    @Test
    void getByIdShouldThrowWhenNotFound() {
        when(pembayaranRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ServiceException.class, () -> pembayaranService.getPembayaranById(99L));
    }
}
