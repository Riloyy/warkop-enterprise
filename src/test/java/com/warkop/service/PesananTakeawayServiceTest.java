package com.warkop.service;

import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.PesananTakeaway;
import com.warkop.entity.PesananTakeawayDetail;
import com.warkop.repository.KaryawanRepository;
import com.warkop.repository.MenuRepository;
import com.warkop.repository.PelangganRepository;
import com.warkop.repository.PesananTakeawayRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PesananTakeawayServiceTest {

    @Mock
    private PesananTakeawayRepository pesananTakeawayRepository;

    @Mock
    private PelangganRepository pelangganRepository;

    @Mock
    private KaryawanRepository karyawanRepository;

    @Mock
    private MenuRepository menuRepository;

    @InjectMocks
    private PesananTakeawayService service;

    private Pelanggan pelanggan;
    private Karyawan karyawan;
    private Menu menu;

    @BeforeEach
    void setUp() {
        pelanggan = new Pelanggan();
        pelanggan.setId(1L);
        pelanggan.setNama("Siti");

        karyawan = new Karyawan();
        karyawan.setId(2L);
        karyawan.setNama("Andi");

        menu = new Menu();
        menu.setId(3L);
        menu.setNama("Roti Bakar Cokelat Keju");
        menu.setHarga(15000.0);
        menu.setStok(20);
    }

    @Test
    void saveShouldGenerateOrderNumberCalculateTotalAndReduceStock() throws ServiceException {
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findById(3L)).thenReturn(Optional.of(menu));

        PesananTakeaway req = new PesananTakeaway();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setMetodeAmbil("GoFood");
        req.setJumlah(2);
        req.setTanggalPesanan(LocalDate.of(2026, 12, 18));

        service.savePesananTakeaway(req);

        assertNotNull(req.getNomorPesanan());
        assertTrue(req.getNomorPesanan().startsWith("TA-"));
        // Tanggal selalu hari ini, bukan tanggal dari input (2026-12-18 di setUp request)
        assertEquals(LocalDate.now(), req.getTanggalPesanan());
        assertEquals(30000.0, req.getTotalHarga());
        assertEquals(18, menu.getStok());
        assertEquals("BELUM_LUNAS", req.getStatusPembayaran());
        verify(menuRepository).save(menu);
        verify(pesananTakeawayRepository).save(req);
    }

    @Test
    void saveShouldThrowWhenStockInsufficient() {
        menu.setStok(1);
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findById(3L)).thenReturn(Optional.of(menu));

        PesananTakeaway req = new PesananTakeaway();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setMetodeAmbil("GoFood");
        req.setJumlah(4);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.savePesananTakeaway(req));
        assertTrue(ex.getMessage().contains("tidak mencukupi"));
    }

    @Test
    void saveShouldThrowWhenPelangganNotFound() {
        when(pelangganRepository.findById(1L)).thenReturn(Optional.empty());

        PesananTakeaway req = new PesananTakeaway();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setMetodeAmbil("Ambil Sendiri");
        req.setJumlah(1);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.savePesananTakeaway(req));
        assertEquals("Pelanggan dengan id 1 tidak ditemukan", ex.getMessage());
    }

    @Test
    void bayarShouldMarkOrderLunas() throws ServiceException {
        PesananTakeaway existing = new PesananTakeaway();
        existing.setId(11L);
        existing.setNomorPesanan("TA-18122026-2001");
        existing.setStatusPembayaran("BELUM_LUNAS");
        when(pesananTakeawayRepository.findById(11L)).thenReturn(Optional.of(existing));

        PesananTakeaway updated = service.bayarPesananTakeaway(11L);

        assertEquals("LUNAS", updated.getStatusPembayaran());
        verify(pesananTakeawayRepository).save(existing);
    }

    @Test
    void deleteShouldRestoreMenuStock() throws ServiceException {
        PesananTakeaway existing = new PesananTakeaway();
        existing.setId(11L);
        existing.setMenu(menu);
        existing.setJumlah(3);
        when(pesananTakeawayRepository.findById(11L)).thenReturn(Optional.of(existing));

        service.deletePesananTakeawayById(11L);

        assertEquals(23, menu.getStok());
        verify(menuRepository).save(menu);
        verify(pesananTakeawayRepository).deleteById(11L);
    }

    @Test
    void saveMultiMenuShouldCalculateTotalReduceAllStocksAndRespectLunas() throws ServiceException {
        Menu menu2 = new Menu();
        menu2.setId(4L);
        menu2.setNama("Es Teh Manis");
        menu2.setHarga(6000.0);
        menu2.setStok(15);

        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findById(3L)).thenReturn(Optional.of(menu));
        when(menuRepository.findById(4L)).thenReturn(Optional.of(menu2));

        PesananTakeaway req = new PesananTakeaway();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMetodeAmbil("Ambil Sendiri");
        req.setStatusPembayaran("LUNAS");
        req.setDetails(List.of(
                new PesananTakeawayDetail(null, menu, 2, 0.0),
                new PesananTakeawayDetail(null, menu2, 4, 0.0)
        ));

        service.savePesananTakeaway(req);

        assertEquals(2, req.getDetails().size());
        assertEquals(6, req.getJumlah());
        assertEquals(54000.0, req.getTotalHarga());
        assertEquals("LUNAS", req.getStatusPembayaran());
        assertEquals(18, menu.getStok());
        assertEquals(11, menu2.getStok());
        verify(pesananTakeawayRepository).save(req);
    }

    @Test
    void bayarTransferShouldMarkLunasWithZeroChange() throws ServiceException {
        PesananTakeaway existing = new PesananTakeaway();
        existing.setId(21L);
        existing.setNomorPesanan("TA-19122026-2021");
        existing.setTotalHarga(30000.0);
        existing.setStatusPembayaran("BELUM_LUNAS");
        when(pesananTakeawayRepository.findById(21L)).thenReturn(Optional.of(existing));

        PesananTakeaway paid = service.bayarPesananTakeaway(21L, "TRANSFER", null);
        assertEquals("LUNAS", paid.getStatusPembayaran());
        assertEquals("TRANSFER", paid.getMetodePembayaran());
        assertEquals(30000.0, paid.getUangBayar());
        assertEquals(0.0, paid.getKembalian());
    }
}
