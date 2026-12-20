package com.warkop.service;

import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.PesananDineIn;
import com.warkop.entity.PesananDineInDetail;
import com.warkop.entity.enums.MetodePembayaran;
import com.warkop.entity.enums.StatusPembayaran;
import com.warkop.repository.KaryawanRepository;
import com.warkop.repository.MenuRepository;
import com.warkop.repository.PelangganRepository;
import com.warkop.repository.PesananDineInRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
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

    @Mock
    private PembayaranService pembayaranService;

    private PesananDineInService service;
    private Pelanggan pelanggan;
    private Karyawan karyawan;
    private Menu menu;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-20T05:00:00Z"), ZoneId.of("Asia/Jakarta"));
        service = new PesananDineInService(
                pesananDineInRepository,
                pelangganRepository,
                karyawanRepository,
                menuRepository,
                pembayaranService,
                new TransactionCodeGenerator(clock),
                clock
        );

        pelanggan = new Pelanggan();
        pelanggan.setId(1L);
        pelanggan.setNama("Budi");

        karyawan = new Karyawan();
        karyawan.setId(2L);
        karyawan.setNama("Andi");

        menu = new Menu();
        menu.setId(3L);
        menu.setNama("Kopi Susu Gula Aren");
        menu.setHarga(new BigDecimal("12000.00"));
        menu.setStok(20);
    }

    @Test
    void saveShouldGenerateOrderNumberCalculateExactBigDecimalTotalAndLockStock() throws ServiceException {
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(menu));

        PesananDineIn req = new PesananDineIn();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setNomorMeja("Meja 03");
        req.setJumlah(3);
        req.setTanggalPesanan(LocalDate.of(2026, 12, 18));

        service.savePesananDineIn(req);

        assertNotNull(req.getNomorPesanan());
        assertTrue(req.getNomorPesanan().startsWith("DI-20261220-"));
        assertEquals(LocalDate.of(2026, 12, 20), req.getTanggalPesanan());
        assertEquals(0, new BigDecimal("36000.00").compareTo(req.getTotalHarga()));
        assertEquals(17, menu.getStok());
        assertEquals(StatusPembayaran.BELUM_LUNAS, req.getStatusPembayaran());
        verify(menuRepository).findByIdForUpdate(3L);
        verify(menuRepository).save(menu);
        verify(pesananDineInRepository).save(req);
    }

    @Test
    void saveMultiMenuShouldLockMenusInAscendingIdOrderToPreventDeadlocks() throws ServiceException {
        Menu menuLow = new Menu();
        menuLow.setId(2L);
        menuLow.setNama("Kopi Hitam");
        menuLow.setHarga(new BigDecimal("6000.00"));
        menuLow.setStok(10);

        Menu menuHigh = new Menu();
        menuHigh.setId(9L);
        menuHigh.setNama("Roti Bakar");
        menuHigh.setHarga(new BigDecimal("16000.00"));
        menuHigh.setStok(10);

        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(menuLow));
        when(menuRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(menuHigh));

        PesananDineIn req = new PesananDineIn();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setNomorMeja("Meja 08");
        // Sengaja dimasukkan urutan terbalik (9 lalu 2)
        req.setDetails(List.of(
                new PesananDineInDetail(null, menuHigh, 1, BigDecimal.ZERO),
                new PesananDineInDetail(null, menuLow, 2, BigDecimal.ZERO)
        ));

        service.savePesananDineIn(req);

        InOrder lockOrder = inOrder(menuRepository);
        lockOrder.verify(menuRepository).findByIdForUpdate(2L);
        lockOrder.verify(menuRepository).findByIdForUpdate(9L);
        assertEquals(0, new BigDecimal("28000.00").compareTo(req.getTotalHarga()));
    }

    @Test
    void saveShouldThrowConflictWhenStockInsufficient() {
        menu.setStok(2);
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(menu));

        PesananDineIn req = new PesananDineIn();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setNomorMeja("Meja 03");
        req.setJumlah(5);

        BusinessConflictException ex = assertThrows(BusinessConflictException.class, () -> service.savePesananDineIn(req));
        assertTrue(ex.getMessage().contains("tidak mencukupi"));
    }

    @Test
    void saveShouldThrowNotFoundWhenMenuMissing() {
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findByIdForUpdate(3L)).thenReturn(Optional.empty());

        PesananDineIn req = new PesananDineIn();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setNomorMeja("Meja 03");
        req.setJumlah(1);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> service.savePesananDineIn(req));
        assertEquals("Menu dengan id 3 tidak ditemukan", ex.getMessage());
    }

    @Test
    void bayarShouldLockOrderAndMarkLunas() throws ServiceException {
        PesananDineIn existing = new PesananDineIn();
        existing.setId(10L);
        existing.setNomorPesanan("DI-20261220-1001ABCD");
        existing.setTotalHarga(new BigDecimal("12000.00"));
        existing.setStatusPembayaran(StatusPembayaran.BELUM_LUNAS);
        when(pesananDineInRepository.findWithDetailsByIdForUpdate(10L)).thenReturn(Optional.of(existing));

        PesananDineIn updated = service.bayarPesananDineIn(10L);

        assertEquals(StatusPembayaran.LUNAS, updated.getStatusPembayaran());
        verify(pesananDineInRepository).findWithDetailsByIdForUpdate(10L);
        verify(pesananDineInRepository).save(existing);
    }

    @Test
    void deleteShouldLockAndRestoreMenuStock() throws ServiceException {
        PesananDineIn existing = new PesananDineIn();
        existing.setId(10L);
        existing.setMenu(menu);
        existing.setJumlah(4);
        existing.setStatusPembayaran(StatusPembayaran.BELUM_LUNAS);
        when(pesananDineInRepository.findWithDetailsByIdForUpdate(10L)).thenReturn(Optional.of(existing));
        when(menuRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(menu));

        service.deletePesananDineInById(10L);

        assertEquals(24, menu.getStok());
        verify(menuRepository).findByIdForUpdate(3L);
        verify(menuRepository).save(menu);
        verify(pesananDineInRepository).deleteById(10L);
    }

    @Test
    void saveMultiMenuShouldCalculateTotalReduceAllStocksAndRespectLunas() throws ServiceException {
        Menu menu2 = new Menu();
        menu2.setId(4L);
        menu2.setNama("Indomie Goreng");
        menu2.setHarga(new BigDecimal("14000.00"));
        menu2.setStok(10);

        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(menu));
        when(menuRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(menu2));

        PesananDineIn req = new PesananDineIn();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setNomorMeja("Meja 07");
        req.setStatusPembayaran(StatusPembayaran.LUNAS);
        req.setDetails(List.of(
                new PesananDineInDetail(null, menu, 2, BigDecimal.ZERO),
                new PesananDineInDetail(null, menu2, 3, BigDecimal.ZERO)
        ));

        service.savePesananDineIn(req);

        assertEquals(2, req.getDetails().size());
        assertEquals(5, req.getJumlah());
        assertEquals(0, new BigDecimal("66000.00").compareTo(req.getTotalHarga()));
        assertEquals(StatusPembayaran.LUNAS, req.getStatusPembayaran());
        assertEquals(18, menu.getStok());
        assertEquals(7, menu2.getStok());
        verify(pesananDineInRepository).save(req);
    }

    @Test
    void bayarTunaiShouldCalculateExactChangeAndRejectInsufficientCash() throws ServiceException {
        PesananDineIn existing = new PesananDineIn();
        existing.setId(20L);
        existing.setNomorPesanan("DI-20261220-2020ABCD");
        existing.setTotalHarga(new BigDecimal("24000.00"));
        existing.setStatusPembayaran(StatusPembayaran.BELUM_LUNAS);
        when(pesananDineInRepository.findWithDetailsByIdForUpdate(20L)).thenReturn(Optional.of(existing));

        ServiceException ex = assertThrows(ServiceException.class,
                () -> service.bayarPesananDineIn(20L, "TUNAI", new BigDecimal("10000.00")));
        assertTrue(ex.getMessage().contains("kurang"));
        assertEquals(StatusPembayaran.BELUM_LUNAS, existing.getStatusPembayaran());

        PesananDineIn paid = service.bayarPesananDineIn(20L, "TUNAI", new BigDecimal("50000.00"));
        assertEquals(StatusPembayaran.LUNAS, paid.getStatusPembayaran());
        assertEquals(MetodePembayaran.TUNAI, paid.getMetodePembayaran());
        assertEquals(0, new BigDecimal("50000.00").compareTo(paid.getUangBayar()));
        assertEquals(0, new BigDecimal("26000.00").compareTo(paid.getKembalian()));
    }

    @Test
    void bayarShouldRejectAlreadyLunasOrder() {
        PesananDineIn existing = new PesananDineIn();
        existing.setId(30L);
        existing.setNomorPesanan("DI-20261220-3001ABCD");
        existing.setTotalHarga(new BigDecimal("24000.00"));
        existing.setStatusPembayaran(StatusPembayaran.LUNAS);
        when(pesananDineInRepository.findWithDetailsByIdForUpdate(30L)).thenReturn(Optional.of(existing));

        BusinessConflictException ex = assertThrows(BusinessConflictException.class,
                () -> service.bayarPesananDineIn(30L, "QRIS", null));
        assertTrue(ex.getMessage().contains("sudah berstatus LUNAS"));
        verify(pesananDineInRepository, never()).save(any());
    }

    @Test
    void updateShouldRejectAlreadyLunasOrder() {
        PesananDineIn existing = new PesananDineIn();
        existing.setId(31L);
        existing.setNomorPesanan("DI-20261220-3002ABCD");
        existing.setStatusPembayaran(StatusPembayaran.LUNAS);
        when(pesananDineInRepository.findWithDetailsByIdForUpdate(31L)).thenReturn(Optional.of(existing));

        PesananDineIn req = new PesananDineIn();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setNomorMeja("Meja 01");
        req.setJumlah(1);

        BusinessConflictException ex = assertThrows(BusinessConflictException.class,
                () -> service.updatePesananDineIn(31L, req));
        assertTrue(ex.getMessage().contains("tidak dapat diubah"));
        verify(pesananDineInRepository, never()).save(any());
    }

    @Test
    void updateShouldIgnoreStatusPembayaranTamperingToLunas() throws ServiceException {
        PesananDineIn existing = new PesananDineIn();
        existing.setId(32L);
        existing.setNomorPesanan("DI-20261220-3003ABCD");
        existing.setStatusPembayaran(StatusPembayaran.BELUM_LUNAS);
        existing.setMenu(menu);
        existing.setJumlah(1);
        when(pesananDineInRepository.findWithDetailsByIdForUpdate(32L)).thenReturn(Optional.of(existing));
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(menu));

        PesananDineIn req = new PesananDineIn();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setNomorMeja("Meja 02");
        req.setJumlah(2);
        req.setStatusPembayaran(StatusPembayaran.LUNAS);
        req.setMetodePembayaran(MetodePembayaran.TUNAI);
        req.setUangBayar(new BigDecimal("50000.00"));

        service.updatePesananDineIn(32L, req);

        assertEquals(StatusPembayaran.BELUM_LUNAS, existing.getStatusPembayaran());
        assertNull(existing.getMetodePembayaran());
        assertNull(existing.getUangBayar());
        assertEquals(1, existing.getDetails().size());
        assertEquals("Kopi Susu Gula Aren", existing.getDetails().get(0).getNamaMenu());
        assertEquals(0, new BigDecimal("12000.00").compareTo(existing.getDetails().get(0).getHargaSatuan()));
    }

    @Test
    void deleteShouldRejectAlreadyLunasOrder() {
        PesananDineIn existing = new PesananDineIn();
        existing.setId(33L);
        existing.setNomorPesanan("DI-20261220-3004ABCD");
        existing.setStatusPembayaran(StatusPembayaran.LUNAS);
        existing.setMenu(menu);
        existing.setJumlah(2);
        when(pesananDineInRepository.findWithDetailsByIdForUpdate(33L)).thenReturn(Optional.of(existing));

        BusinessConflictException ex = assertThrows(BusinessConflictException.class,
                () -> service.deletePesananDineInById(33L));
        assertTrue(ex.getMessage().contains("tidak dapat dihapus"));
        verify(pesananDineInRepository, never()).deleteById(33L);
        assertEquals(20, menu.getStok());
    }

    @Test
    void saveShouldSnapshotHistoricalPriceAndMenuName() throws ServiceException {
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(menu));

        PesananDineIn req = new PesananDineIn();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setNomorMeja("Meja 05");
        req.setJumlah(2);

        service.savePesananDineIn(req);

        menu.setHarga(new BigDecimal("18000.00"));
        menu.setNama("Kopi Susu Baru");

        PesananDineInDetail savedDetail = req.getDetails().get(0);
        assertEquals("Kopi Susu Gula Aren", savedDetail.getNamaMenu());
        assertEquals(0, new BigDecimal("12000.00").compareTo(savedDetail.getHargaSatuan()));
        assertEquals(0, new BigDecimal("24000.00").compareTo(savedDetail.getSubtotal()));
    }

    @Test
    void getPageShouldPreserveOrderFromIdPage() {
        PesananDineIn p2 = new PesananDineIn();
        p2.setId(2L);
        PesananDineIn p1 = new PesananDineIn();
        p1.setId(1L);

        PageRequest pageable = PageRequest.of(0, 10);
        when(pesananDineInRepository.findPageIds(pageable))
                .thenReturn(new PageImpl<>(List.of(2L, 1L), pageable, 2));
        when(pesananDineInRepository.findWithDetailsByIdIn(List.of(2L, 1L)))
                .thenReturn(List.of(p1, p2));

        Page<PesananDineIn> page = service.getPesananDineInPage(pageable);
        assertEquals(2, page.getContent().size());
        assertEquals(2L, page.getContent().get(0).getId());
        assertEquals(1L, page.getContent().get(1).getId());
    }
}
