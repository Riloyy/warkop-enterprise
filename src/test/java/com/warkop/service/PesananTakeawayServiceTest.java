package com.warkop.service;

import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.PesananTakeaway;
import com.warkop.entity.PesananTakeawayDetail;
import com.warkop.entity.enums.MetodePembayaran;
import com.warkop.entity.enums.StatusPembayaran;
import com.warkop.repository.KaryawanRepository;
import com.warkop.repository.MenuRepository;
import com.warkop.repository.PelangganRepository;
import com.warkop.repository.PesananTakeawayRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
import static org.mockito.Mockito.never;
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

    @Mock
    private PembayaranService pembayaranService;

    private PesananTakeawayService service;
    private Pelanggan pelanggan;
    private Karyawan karyawan;
    private Menu menu;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-20T05:00:00Z"), ZoneId.of("Asia/Jakarta"));
        service = new PesananTakeawayService(
                pesananTakeawayRepository,
                pelangganRepository,
                karyawanRepository,
                menuRepository,
                pembayaranService,
                new TransactionCodeGenerator(clock),
                clock
        );

        pelanggan = new Pelanggan();
        pelanggan.setId(1L);
        pelanggan.setNama("Siti");

        karyawan = new Karyawan();
        karyawan.setId(2L);
        karyawan.setNama("Andi");

        menu = new Menu();
        menu.setId(3L);
        menu.setNama("Roti Bakar Cokelat Keju");
        menu.setHarga(new BigDecimal("15000.00"));
        menu.setStok(20);
    }

    @Test
    void saveShouldGenerateOrderNumberCalculateTotalAndReduceStock() throws ServiceException {
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(menu));

        PesananTakeaway req = new PesananTakeaway();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setMetodeAmbil("GoFood");
        req.setJumlah(2);
        req.setTanggalPesanan(LocalDate.of(2026, 12, 18));

        service.savePesananTakeaway(req);

        assertNotNull(req.getNomorPesanan());
        assertTrue(req.getNomorPesanan().startsWith("TA-20261220-"));
        assertEquals(LocalDate.of(2026, 12, 20), req.getTanggalPesanan());
        assertEquals(0, new BigDecimal("30000.00").compareTo(req.getTotalHarga()));
        assertEquals(18, menu.getStok());
        assertEquals(StatusPembayaran.BELUM_LUNAS, req.getStatusPembayaran());
        verify(menuRepository).findByIdForUpdate(3L);
        verify(menuRepository).save(menu);
        verify(pesananTakeawayRepository).save(req);
    }

    @Test
    void saveShouldThrowConflictWhenStockInsufficient() {
        menu.setStok(1);
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(menu));

        PesananTakeaway req = new PesananTakeaway();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setMetodeAmbil("GoFood");
        req.setJumlah(4);

        BusinessConflictException ex = assertThrows(BusinessConflictException.class, () -> service.savePesananTakeaway(req));
        assertTrue(ex.getMessage().contains("tidak mencukupi"));
    }

    @Test
    void saveShouldThrowNotFoundWhenPelangganMissing() {
        when(pelangganRepository.findById(1L)).thenReturn(Optional.empty());

        PesananTakeaway req = new PesananTakeaway();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setMetodeAmbil("Ambil Sendiri");
        req.setJumlah(1);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> service.savePesananTakeaway(req));
        assertEquals("Pelanggan dengan id 1 tidak ditemukan", ex.getMessage());
    }

    @Test
    void bayarShouldMarkOrderLunas() throws ServiceException {
        PesananTakeaway existing = new PesananTakeaway();
        existing.setId(11L);
        existing.setNomorPesanan("TA-20261220-2001ABCD");
        existing.setTotalHarga(new BigDecimal("30000.00"));
        existing.setStatusPembayaran(StatusPembayaran.BELUM_LUNAS);
        when(pesananTakeawayRepository.findWithDetailsByIdForUpdate(11L)).thenReturn(Optional.of(existing));

        PesananTakeaway updated = service.bayarPesananTakeaway(11L);

        assertEquals(StatusPembayaran.LUNAS, updated.getStatusPembayaran());
        verify(pesananTakeawayRepository).save(existing);
    }

    @Test
    void deleteShouldRestoreMenuStock() throws ServiceException {
        PesananTakeaway existing = new PesananTakeaway();
        existing.setId(11L);
        existing.setMenu(menu);
        existing.setJumlah(3);
        existing.setStatusPembayaran(StatusPembayaran.BELUM_LUNAS);
        when(pesananTakeawayRepository.findWithDetailsByIdForUpdate(11L)).thenReturn(Optional.of(existing));
        when(menuRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(menu));

        service.deletePesananTakeawayById(11L);

        assertEquals(23, menu.getStok());
        verify(menuRepository).findByIdForUpdate(3L);
        verify(menuRepository).save(menu);
        verify(pesananTakeawayRepository).deleteById(11L);
    }

    @Test
    void saveMultiMenuShouldCalculateTotalReduceAllStocksAndRespectLunas() throws ServiceException {
        Menu menu2 = new Menu();
        menu2.setId(4L);
        menu2.setNama("Es Teh Manis");
        menu2.setHarga(new BigDecimal("6000.00"));
        menu2.setStok(15);

        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(menu));
        when(menuRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(menu2));

        PesananTakeaway req = new PesananTakeaway();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMetodeAmbil("Ambil Sendiri");
        req.setStatusPembayaran(StatusPembayaran.LUNAS);
        req.setDetails(List.of(
                new PesananTakeawayDetail(null, menu, 2, BigDecimal.ZERO),
                new PesananTakeawayDetail(null, menu2, 4, BigDecimal.ZERO)
        ));

        service.savePesananTakeaway(req);

        assertEquals(2, req.getDetails().size());
        assertEquals(6, req.getJumlah());
        assertEquals(0, new BigDecimal("54000.00").compareTo(req.getTotalHarga()));
        assertEquals(StatusPembayaran.LUNAS, req.getStatusPembayaran());
        assertEquals(18, menu.getStok());
        assertEquals(11, menu2.getStok());
        verify(pesananTakeawayRepository).save(req);
    }

    @Test
    void bayarTransferShouldMarkLunasWithZeroChange() throws ServiceException {
        PesananTakeaway existing = new PesananTakeaway();
        existing.setId(21L);
        existing.setNomorPesanan("TA-20261220-2021ABCD");
        existing.setTotalHarga(new BigDecimal("30000.00"));
        existing.setStatusPembayaran(StatusPembayaran.BELUM_LUNAS);
        when(pesananTakeawayRepository.findWithDetailsByIdForUpdate(21L)).thenReturn(Optional.of(existing));

        PesananTakeaway paid = service.bayarPesananTakeaway(21L, "TRANSFER", null);
        assertEquals(StatusPembayaran.LUNAS, paid.getStatusPembayaran());
        assertEquals(MetodePembayaran.TRANSFER, paid.getMetodePembayaran());
        assertEquals(0, new BigDecimal("30000.00").compareTo(paid.getUangBayar()));
        assertEquals(0, BigDecimal.ZERO.compareTo(paid.getKembalian()));
    }

    @Test
    void bayarShouldRejectAlreadyLunasOrder() {
        PesananTakeaway existing = new PesananTakeaway();
        existing.setId(40L);
        existing.setNomorPesanan("TA-20261220-4001ABCD");
        existing.setTotalHarga(new BigDecimal("30000.00"));
        existing.setStatusPembayaran(StatusPembayaran.LUNAS);
        when(pesananTakeawayRepository.findWithDetailsByIdForUpdate(40L)).thenReturn(Optional.of(existing));

        BusinessConflictException ex = assertThrows(BusinessConflictException.class,
                () -> service.bayarPesananTakeaway(40L, "TRANSFER", null));
        assertTrue(ex.getMessage().contains("sudah berstatus LUNAS"));
        verify(pesananTakeawayRepository, never()).save(any());
    }

    @Test
    void updateShouldRejectAlreadyLunasOrder() {
        PesananTakeaway existing = new PesananTakeaway();
        existing.setId(41L);
        existing.setNomorPesanan("TA-20261220-4002ABCD");
        existing.setStatusPembayaran(StatusPembayaran.LUNAS);
        when(pesananTakeawayRepository.findWithDetailsByIdForUpdate(41L)).thenReturn(Optional.of(existing));

        PesananTakeaway req = new PesananTakeaway();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setMetodeAmbil("GoFood");
        req.setJumlah(1);

        BusinessConflictException ex = assertThrows(BusinessConflictException.class,
                () -> service.updatePesananTakeaway(41L, req));
        assertTrue(ex.getMessage().contains("tidak dapat diubah"));
        verify(pesananTakeawayRepository, never()).save(any());
    }

    @Test
    void updateShouldIgnoreStatusPembayaranTamperingToLunas() throws ServiceException {
        PesananTakeaway existing = new PesananTakeaway();
        existing.setId(42L);
        existing.setNomorPesanan("TA-20261220-4003ABCD");
        existing.setStatusPembayaran(StatusPembayaran.BELUM_LUNAS);
        existing.setMenu(menu);
        existing.setJumlah(1);
        when(pesananTakeawayRepository.findWithDetailsByIdForUpdate(42L)).thenReturn(Optional.of(existing));
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(menu));

        PesananTakeaway req = new PesananTakeaway();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setMetodeAmbil("GrabFood");
        req.setJumlah(2);
        req.setStatusPembayaran(StatusPembayaran.LUNAS);

        service.updatePesananTakeaway(42L, req);

        assertEquals(StatusPembayaran.BELUM_LUNAS, existing.getStatusPembayaran());
        assertNull(existing.getMetodePembayaran());
        assertEquals(1, existing.getDetails().size());
        assertEquals("Roti Bakar Cokelat Keju", existing.getDetails().get(0).getNamaMenu());
        assertEquals(0, new BigDecimal("15000.00").compareTo(existing.getDetails().get(0).getHargaSatuan()));
    }

    @Test
    void deleteShouldRejectAlreadyLunasOrder() {
        PesananTakeaway existing = new PesananTakeaway();
        existing.setId(43L);
        existing.setNomorPesanan("TA-20261220-4004ABCD");
        existing.setStatusPembayaran(StatusPembayaran.LUNAS);
        existing.setMenu(menu);
        existing.setJumlah(2);
        when(pesananTakeawayRepository.findWithDetailsByIdForUpdate(43L)).thenReturn(Optional.of(existing));

        BusinessConflictException ex = assertThrows(BusinessConflictException.class,
                () -> service.deletePesananTakeawayById(43L));
        assertTrue(ex.getMessage().contains("tidak dapat dihapus"));
        verify(pesananTakeawayRepository, never()).deleteById(43L);
        assertEquals(20, menu.getStok());
    }

    @Test
    void saveShouldSnapshotHistoricalPriceAndMenuName() throws ServiceException {
        when(pelangganRepository.findById(1L)).thenReturn(Optional.of(pelanggan));
        when(karyawanRepository.findById(2L)).thenReturn(Optional.of(karyawan));
        when(menuRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(menu));

        PesananTakeaway req = new PesananTakeaway();
        req.setPelanggan(pelanggan);
        req.setKaryawan(karyawan);
        req.setMenu(menu);
        req.setMetodeAmbil("GoFood");
        req.setJumlah(2);

        service.savePesananTakeaway(req);

        menu.setHarga(new BigDecimal("20000.00"));
        menu.setNama("Roti Bakar Spesial");

        PesananTakeawayDetail savedDetail = req.getDetails().get(0);
        assertEquals("Roti Bakar Cokelat Keju", savedDetail.getNamaMenu());
        assertEquals(0, new BigDecimal("15000.00").compareTo(savedDetail.getHargaSatuan()));
        assertEquals(0, new BigDecimal("30000.00").compareTo(savedDetail.getSubtotal()));
    }
}
