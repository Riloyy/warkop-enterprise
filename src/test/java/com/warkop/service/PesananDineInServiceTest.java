package com.warkop.service;

import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.PesananDineIn;
import com.warkop.entity.PesananDineInDetail;
import com.warkop.repository.KaryawanRepository;
import com.warkop.repository.MenuRepository;
import com.warkop.repository.PelangganRepository;
import com.warkop.repository.PesananDineInRepository;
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
class PesananDineInServiceTest {

    @Mock
    private PesananDineInRepository pesananDineInRepository;

    @Mock
    private PelangganRepository pelangganRepository;

    @Mock
    private KaryawanRepository karyawanRepository;

    @Mock
    private MenuRepository menuRepository;

    @InjectMocks
    private PesananDineInService service;

    private Pelanggan pelanggan;
    private Karyawan karyawan;
    private Menu menu;

    @BeforeEach
    void setUp() {
        pelanggan = new Pelanggan();
        pelanggan.setId(1L);
        pelanggan.setNama("Budi");

        karyawan = new Karyawan();
        karyawan.setId(2L);
        karyawan.setNama("Andi");

        menu = new Menu();
        menu.setId(3L);
        menu.setNama("Kopi Susu Gula Aren");
        menu.setHarga(12000.0);
        menu.setStok(20);
    }

    @Test
    void saveShouldGenerateOrderNumberCalculateTotalAndReduceStock() throws ServiceException {
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findById(3L)).thenReturn(Optional.of(menu));

        PesananDineIn req = new PesananDineIn();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setNomorMeja("Meja 03");
        req.setJumlah(3);
        req.setTanggalPesanan(LocalDate.of(2026, 12, 18));

        service.savePesananDineIn(req);

        assertNotNull(req.getNomorPesanan());
        assertTrue(req.getNomorPesanan().startsWith("DI-"));
        // Tanggal selalu hari ini, bukan tanggal dari input (2026-12-18 di setUp request)
        assertEquals(LocalDate.now(), req.getTanggalPesanan());
        assertEquals(36000.0, req.getTotalHarga());
        assertEquals(17, menu.getStok());
        assertEquals("BELUM_LUNAS", req.getStatusPembayaran());
        verify(menuRepository).save(menu);
        verify(pesananDineInRepository).save(req);
    }

    @Test
    void saveShouldThrowWhenStockInsufficient() {
        menu.setStok(2);
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findById(3L)).thenReturn(Optional.of(menu));

        PesananDineIn req = new PesananDineIn();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setNomorMeja("Meja 03");
        req.setJumlah(5);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.savePesananDineIn(req));
        assertTrue(ex.getMessage().contains("tidak mencukupi"));
    }

    @Test
    void saveShouldThrowWhenMenuNotFound() {
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findById(3L)).thenReturn(Optional.empty());

        PesananDineIn req = new PesananDineIn();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setNomorMeja("Meja 03");
        req.setJumlah(1);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.savePesananDineIn(req));
        assertEquals("Menu dengan id 3 tidak ditemukan", ex.getMessage());
    }

    @Test
    void bayarShouldMarkOrderLunas() throws ServiceException {
        PesananDineIn existing = new PesananDineIn();
        existing.setId(10L);
        existing.setNomorPesanan("DI-18122026-1001");
        existing.setStatusPembayaran("BELUM_LUNAS");
        when(pesananDineInRepository.findById(10L)).thenReturn(Optional.of(existing));

        PesananDineIn updated = service.bayarPesananDineIn(10L);

        assertEquals("LUNAS", updated.getStatusPembayaran());
        verify(pesananDineInRepository).save(existing);
    }

    @Test
    void deleteShouldRestoreMenuStock() throws ServiceException {
        PesananDineIn existing = new PesananDineIn();
        existing.setId(10L);
        existing.setMenu(menu);
        existing.setJumlah(4);
        when(pesananDineInRepository.findById(10L)).thenReturn(Optional.of(existing));

        service.deletePesananDineInById(10L);

        assertEquals(24, menu.getStok());
        verify(menuRepository).save(menu);
        verify(pesananDineInRepository).deleteById(10L);
    }

    @Test
    void saveMultiMenuShouldCalculateTotalReduceAllStocksAndRespectLunas() throws ServiceException {
        Menu menu2 = new Menu();
        menu2.setId(4L);
        menu2.setNama("Indomie Goreng");
        menu2.setHarga(14000.0);
        menu2.setStok(10);

        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findById(3L)).thenReturn(Optional.of(menu));
        when(menuRepository.findById(4L)).thenReturn(Optional.of(menu2));

        PesananDineIn req = new PesananDineIn();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setNomorMeja("Meja 07");
        req.setStatusPembayaran("LUNAS");
        req.setDetails(List.of(
                new PesananDineInDetail(null, menu, 2, 0.0),
                new PesananDineInDetail(null, menu2, 3, 0.0)
        ));

        service.savePesananDineIn(req);

        assertEquals(2, req.getDetails().size());
        assertEquals(5, req.getJumlah());
        assertEquals(66000.0, req.getTotalHarga());
        assertEquals("LUNAS", req.getStatusPembayaran());
        assertEquals(18, menu.getStok());
        assertEquals(7, menu2.getStok());
        verify(pesananDineInRepository).save(req);
    }

    @Test
    void bayarTunaiShouldCalculateChangeAndRejectInsufficientCash() throws ServiceException {
        PesananDineIn existing = new PesananDineIn();
        existing.setId(20L);
        existing.setNomorPesanan("DI-19122026-2020");
        existing.setTotalHarga(24000.0);
        existing.setStatusPembayaran("BELUM_LUNAS");
        when(pesananDineInRepository.findById(20L)).thenReturn(Optional.of(existing));

        ServiceException ex = assertThrows(ServiceException.class,
                () -> service.bayarPesananDineIn(20L, "TUNAI", 10000.0));
        assertTrue(ex.getMessage().contains("kurang"));

        PesananDineIn paid = service.bayarPesananDineIn(20L, "TUNAI", 50000.0);
        assertEquals("LUNAS", paid.getStatusPembayaran());
        assertEquals("TUNAI", paid.getMetodePembayaran());
        assertEquals(50000.0, paid.getUangBayar());
        assertEquals(26000.0, paid.getKembalian());
    }
}
