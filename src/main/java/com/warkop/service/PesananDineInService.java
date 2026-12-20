package com.warkop.service;

import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.PesananDineIn;
import com.warkop.entity.PesananDineInDetail;
import com.warkop.entity.enums.JenisPesanan;
import com.warkop.entity.enums.MetodePembayaran;
import com.warkop.entity.enums.StatusPembayaran;
import com.warkop.repository.KaryawanRepository;
import com.warkop.repository.MenuRepository;
import com.warkop.repository.PelangganRepository;
import com.warkop.repository.PesananDineInRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PesananDineInService {

    public static final String STATUS_BELUM_LUNAS = StatusPembayaran.BELUM_LUNAS.name();
    public static final String STATUS_LUNAS = StatusPembayaran.LUNAS.name();
    public static final String METODE_QRIS = MetodePembayaran.QRIS.name();
    public static final String METODE_TUNAI = MetodePembayaran.TUNAI.name();
    public static final String METODE_TRANSFER = MetodePembayaran.TRANSFER.name();

    private final PesananDineInRepository pesananDineInRepository;
    private final PelangganRepository pelangganRepository;
    private final KaryawanRepository karyawanRepository;
    private final MenuRepository menuRepository;
    private final PembayaranService pembayaranService;
    private final TransactionCodeGenerator codeGenerator;
    private final Clock clock;

    public PesananDineInService(PesananDineInRepository pesananDineInRepository,
                                PelangganRepository pelangganRepository,
                                KaryawanRepository karyawanRepository,
                                MenuRepository menuRepository,
                                PembayaranService pembayaranService,
                                TransactionCodeGenerator codeGenerator,
                                Clock clock) {
        this.pesananDineInRepository = pesananDineInRepository;
        this.pelangganRepository = pelangganRepository;
        this.karyawanRepository = karyawanRepository;
        this.menuRepository = menuRepository;
        this.pembayaranService = pembayaranService;
        this.codeGenerator = codeGenerator;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<PesananDineIn> getAllPesananDineIn() {
        List<PesananDineIn> list = new ArrayList<>(pesananDineInRepository.findAll());
        list.sort(Comparator.comparing(PesananDineIn::getId, Comparator.nullsLast(Comparator.reverseOrder())));
        return list;
    }

    @Transactional(readOnly = true)
    public Page<PesananDineIn> getPesananDineInPage(Pageable pageable) {
        Page<Long> idPage = pesananDineInRepository.findPageIds(pageable);
        if (idPage.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, idPage.getTotalElements());
        }
        Map<Long, PesananDineIn> byId = pesananDineInRepository.findWithDetailsByIdIn(idPage.getContent()).stream()
                .collect(Collectors.toMap(PesananDineIn::getId, Function.identity(), (a, b) -> a));
        List<PesananDineIn> ordered = new ArrayList<>(idPage.getContent().size());
        for (Long id : idPage.getContent()) {
            PesananDineIn item = byId.get(id);
            if (item != null) {
                ordered.add(item);
            }
        }
        return new PageImpl<>(ordered, pageable, idPage.getTotalElements());
    }

    @Transactional(readOnly = true)
    public PesananDineIn getPesananDineInById(Long id) throws ServiceException {
        return pesananDineInRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pesanan Dine-In dengan id " + id + " tidak ditemukan"));
    }

    @Transactional(rollbackFor = ServiceException.class)
    public PesananDineIn savePesananDineIn(PesananDineIn pesanan) throws ServiceException {
        validateBasicFields(pesanan);
        attachValidatedRelations(pesanan);

        // TreeMap mengurutkan menuId secara ascending agar urutan PESSIMISTIC_WRITE lock deterministik (bebas deadlock).
        Map<Long, Integer> requestedItems = extractNormalizedItemsSorted(pesanan);
        List<PesananDineInDetail> resolvedDetails = new ArrayList<>();
        BigDecimal totalHarga = BigDecimal.ZERO;
        int totalJumlah = 0;
        Menu firstMenu = null;

        for (Map.Entry<Long, Integer> entry : requestedItems.entrySet()) {
            Long menuId = entry.getKey();
            int qty = entry.getValue();
            Menu menu = menuRepository.findByIdForUpdate(menuId)
                    .orElseThrow(() -> new ResourceNotFoundException("Menu dengan id " + menuId + " tidak ditemukan"));

            int stokTersedia = menu.getStok() != null ? menu.getStok() : 0;
            if (stokTersedia < qty) {
                throw new BusinessConflictException("Stok menu " + menu.getNama() + " tidak mencukupi (tersisa " + stokTersedia + ")");
            }
            menu.setStok(stokTersedia - qty);
            menuRepository.save(menu);

            BigDecimal hargaSatuan = safeAmount(menu.getHarga());
            BigDecimal subtotal = hargaSatuan.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);
            resolvedDetails.add(new PesananDineInDetail(pesanan, menu, menu.getNama(), hargaSatuan, qty, subtotal));
            totalHarga = totalHarga.add(subtotal);
            totalJumlah += qty;
            if (firstMenu == null) {
                firstMenu = menu;
            }
        }

        // Tanggal pesanan selalu hari ini sesuai timezone aplikasi, abaikan tanggal dari input.
        LocalDate today = LocalDate.now(clock);
        pesanan.setTanggalPesanan(today);
        StatusPembayaran status = pesanan.getStatusPembayaran() != null
                ? pesanan.getStatusPembayaran()
                : StatusPembayaran.BELUM_LUNAS;

        pesanan.setNomorPesanan(codeGenerator.generate("DI", today));
        pesanan.setMenu(firstMenu);
        pesanan.setJumlah(totalJumlah);
        pesanan.setTotalHarga(totalHarga.setScale(2, RoundingMode.HALF_UP));
        pesanan.setDetails(resolvedDetails);
        applyPaymentFields(pesanan, status, pesanan.getMetodePembayaran(), pesanan.getUangBayar(), pesanan.getTotalHarga());

        PesananDineIn saved = pesananDineInRepository.save(pesanan);
        PesananDineIn result = saved != null ? saved : pesanan;
        if (StatusPembayaran.LUNAS.equals(result.getStatusPembayaran()) && pembayaranService != null) {
            pembayaranService.catatPembayaranPesanan(
                    JenisPesanan.DINE_IN,
                    result.getId(),
                    result.getNomorPesanan(),
                    result.getPelanggan() != null ? result.getPelanggan().getNama() : "-",
                    result.getKaryawan() != null ? result.getKaryawan().getNama() : "-",
                    result.getMetodePembayaran(),
                    result.getTotalHarga(),
                    result.getUangBayar(),
                    result.getKembalian(),
                    "Meja: " + result.getNomorMeja());
        }
        return result;
    }

    @Transactional(rollbackFor = ServiceException.class)
    public PesananDineIn updatePesananDineIn(Long id, PesananDineIn pesanan) throws ServiceException {
        PesananDineIn existing = getPesananDineInByIdForUpdate(id);
        if (StatusPembayaran.LUNAS.equals(existing.getStatusPembayaran())) {
            throw new BusinessConflictException("Pesanan Dine-In " + existing.getNomorPesanan()
                    + " sudah berstatus LUNAS dan tidak dapat diubah");
        }

        validateBasicFields(pesanan);
        attachValidatedRelations(pesanan);

        Map<Long, Integer> requestedItems = extractNormalizedItemsSorted(pesanan);
        Map<Long, Integer> oldItems = extractExistingItemQuantities(existing);

        // Kunci seluruh menu yang terlibat (lama + baru) dalam urutan ID ascending untuk mencegah deadlock.
        Set<Long> allMenuIds = new TreeSet<>();
        allMenuIds.addAll(oldItems.keySet());
        allMenuIds.addAll(requestedItems.keySet());

        Map<Long, Menu> lockedMenus = new LinkedHashMap<>();
        for (Long menuId : allMenuIds) {
            Menu locked = menuRepository.findByIdForUpdate(menuId)
                    .orElseThrow(() -> new ResourceNotFoundException("Menu dengan id " + menuId + " tidak ditemukan"));
            lockedMenus.put(menuId, locked);
        }

        // Kembalikan stok dari item pesanan lama terlebih dahulu.
        for (Map.Entry<Long, Integer> oldEntry : oldItems.entrySet()) {
            Menu m = lockedMenus.get(oldEntry.getKey());
            m.setStok((m.getStok() != null ? m.getStok() : 0) + oldEntry.getValue());
        }

        List<PesananDineInDetail> newDetails = new ArrayList<>();
        BigDecimal totalHarga = BigDecimal.ZERO;
        int totalJumlah = 0;
        Menu firstMenu = null;

        for (Map.Entry<Long, Integer> entry : requestedItems.entrySet()) {
            Long menuId = entry.getKey();
            int qty = entry.getValue();
            Menu menu = lockedMenus.get(menuId);

            int stokTersedia = menu.getStok() != null ? menu.getStok() : 0;
            if (stokTersedia < qty) {
                throw new BusinessConflictException("Stok menu " + menu.getNama() + " tidak mencukupi (tersisa " + stokTersedia + ")");
            }
            menu.setStok(stokTersedia - qty);

            BigDecimal hargaSatuan = safeAmount(menu.getHarga());
            BigDecimal subtotal = hargaSatuan.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);
            newDetails.add(new PesananDineInDetail(existing, menu, menu.getNama(), hargaSatuan, qty, subtotal));
            totalHarga = totalHarga.add(subtotal);
            totalJumlah += qty;
            if (firstMenu == null) {
                firstMenu = menu;
            }
        }

        for (Menu m : lockedMenus.values()) {
            menuRepository.save(m);
        }

        existing.setPelanggan(pesanan.getPelanggan());
        existing.setKaryawan(pesanan.getKaryawan());
        existing.setNomorMeja(pesanan.getNomorMeja());
        existing.setCatatan(pesanan.getCatatan());
        existing.setMenu(firstMenu);
        existing.setJumlah(totalJumlah);
        existing.setTotalHarga(totalHarga.setScale(2, RoundingMode.HALF_UP));
        // Status pembayaran tidak boleh diubah lewat endpoint update (pelunasan wajib lewat endpoint pembayaran).
        existing.setStatusPembayaran(StatusPembayaran.BELUM_LUNAS);
        existing.setMetodePembayaran(null);
        existing.setUangBayar(null);
        existing.setKembalian(null);

        existing.getDetails().clear();
        existing.getDetails().addAll(newDetails);

        PesananDineIn saved = pesananDineInRepository.save(existing);
        return saved != null ? saved : existing;
    }

    @Transactional(rollbackFor = ServiceException.class)
    public PesananDineIn bayarPesananDineIn(Long id) throws ServiceException {
        return bayarPesananDineIn(id, METODE_QRIS, null);
    }

    @Transactional(rollbackFor = ServiceException.class)
    public PesananDineIn bayarPesananDineIn(Long id, String metodePembayaran, BigDecimal uangBayar) throws ServiceException {
        PesananDineIn existing = getPesananDineInByIdForUpdate(id);
        if (StatusPembayaran.LUNAS.equals(existing.getStatusPembayaran())) {
            throw new BusinessConflictException("Pesanan Dine-In " + existing.getNomorPesanan()
                    + " sudah berstatus LUNAS dan tidak dapat dibayar ulang");
        }
        MetodePembayaran metode = resolveMetodePembayaran(metodePembayaran);
        BigDecimal total = safeAmount(existing.getTotalHarga());
        applyPaymentFields(existing, StatusPembayaran.LUNAS, metode, uangBayar, total);
        pesananDineInRepository.save(existing);
        if (pembayaranService != null) {
            pembayaranService.catatPembayaranPesanan(
                    JenisPesanan.DINE_IN,
                    existing.getId(),
                    existing.getNomorPesanan(),
                    existing.getPelanggan() != null ? existing.getPelanggan().getNama() : "-",
                    existing.getKaryawan() != null ? existing.getKaryawan().getNama() : "-",
                    existing.getMetodePembayaran(),
                    existing.getTotalHarga(),
                    existing.getUangBayar(),
                    existing.getKembalian(),
                    "Pelunasan Dine-In (" + existing.getNomorMeja() + ")");
        }
        return existing;
    }

    @Transactional(rollbackFor = ServiceException.class)
    public void deletePesananDineInById(Long id) throws ServiceException {
        PesananDineIn existing = getPesananDineInByIdForUpdate(id);
        if (StatusPembayaran.LUNAS.equals(existing.getStatusPembayaran())) {
            throw new BusinessConflictException("Pesanan Dine-In " + existing.getNomorPesanan()
                    + " sudah berstatus LUNAS dan tidak dapat dihapus");
        }

        Map<Long, Integer> oldItems = extractExistingItemQuantities(existing);
        for (Map.Entry<Long, Integer> entry : oldItems.entrySet()) {
            Menu locked = menuRepository.findByIdForUpdate(entry.getKey()).orElse(null);
            if (locked != null) {
                locked.setStok((locked.getStok() != null ? locked.getStok() : 0) + entry.getValue());
                menuRepository.save(locked);
            }
        }
        pesananDineInRepository.deleteById(id);
    }

    private PesananDineIn getPesananDineInByIdForUpdate(Long id) throws ServiceException {
        return pesananDineInRepository.findWithDetailsByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pesanan Dine-In dengan id " + id + " tidak ditemukan"));
    }

    private Map<Long, Integer> extractExistingItemQuantities(PesananDineIn existing) {
        Map<Long, Integer> items = new TreeMap<>();
        if (existing.getDetails() != null && !existing.getDetails().isEmpty()) {
            for (PesananDineInDetail detail : existing.getDetails()) {
                Menu m = detail.getMenu();
                int qty = detail.getJumlah() != null ? detail.getJumlah() : 0;
                if (m != null && m.getId() != null && qty > 0) {
                    items.merge(m.getId(), qty, Integer::sum);
                }
            }
        } else if (existing.getMenu() != null && existing.getMenu().getId() != null
                && existing.getJumlah() != null && existing.getJumlah() > 0) {
            items.merge(existing.getMenu().getId(), existing.getJumlah(), Integer::sum);
        }
        return items;
    }

    private void validateBasicFields(PesananDineIn pesanan) throws ServiceException {
        if (pesanan.getPelanggan() == null || pesanan.getPelanggan().getId() == null) {
            throw new ServiceException("Pelanggan wajib dipilih");
        }
        if (pesanan.getKaryawan() == null || pesanan.getKaryawan().getId() == null) {
            throw new ServiceException("Karyawan wajib dipilih");
        }
        if (pesanan.getNomorMeja() == null || pesanan.getNomorMeja().trim().isEmpty()) {
            throw new ServiceException("Nomor meja tidak boleh kosong");
        }
        boolean hasDetails = pesanan.getDetails() != null && !pesanan.getDetails().isEmpty();
        if (!hasDetails) {
            if (pesanan.getMenu() == null || pesanan.getMenu().getId() == null) {
                throw new ServiceException("Menu wajib dipilih");
            }
            if (pesanan.getJumlah() == null || pesanan.getJumlah() <= 0) {
                throw new ServiceException("Jumlah pesanan harus lebih dari 0");
            }
        }
    }

    private Map<Long, Integer> extractNormalizedItemsSorted(PesananDineIn pesanan) throws ServiceException {
        Map<Long, Integer> items = new TreeMap<>();
        if (pesanan.getDetails() != null && !pesanan.getDetails().isEmpty()) {
            for (PesananDineInDetail detail : pesanan.getDetails()) {
                if (detail.getMenu() == null || detail.getMenu().getId() == null) {
                    throw new ServiceException("Menu wajib dipilih");
                }
                if (detail.getJumlah() == null || detail.getJumlah() <= 0) {
                    throw new ServiceException("Jumlah pesanan harus lebih dari 0");
                }
                items.merge(detail.getMenu().getId(), detail.getJumlah(), Integer::sum);
            }
        } else {
            items.put(pesanan.getMenu().getId(), pesanan.getJumlah());
        }
        return items;
    }

    public MetodePembayaran resolveMetodePembayaran(String metode) throws ServiceException {
        if (metode == null || metode.trim().isEmpty()) {
            return MetodePembayaran.QRIS;
        }
        MetodePembayaran parsed = MetodePembayaran.fromStringOrNull(metode);
        if (parsed == null) {
            throw new ServiceException("Metode pembayaran tidak valid: " + metode + " (pilih QRIS, TUNAI, atau TRANSFER)");
        }
        return parsed;
    }

    private void applyPaymentFields(PesananDineIn target, StatusPembayaran status, MetodePembayaran metodeInput,
                                    BigDecimal uangBayarInput, BigDecimal totalHarga) throws ServiceException {
        if (StatusPembayaran.LUNAS.equals(status)) {
            MetodePembayaran metode = metodeInput != null ? metodeInput : MetodePembayaran.QRIS;
            BigDecimal uangBayar;
            BigDecimal kembalian;
            if (MetodePembayaran.TUNAI.equals(metode)) {
                if (uangBayarInput == null || uangBayarInput.compareTo(totalHarga) < 0) {
                    throw new ServiceException("Uang bayar tunai kurang dari total pesanan (Rp "
                            + totalHarga.setScale(0, RoundingMode.HALF_UP) + ")");
                }
                uangBayar = uangBayarInput.setScale(2, RoundingMode.HALF_UP);
                kembalian = uangBayarInput.subtract(totalHarga).setScale(2, RoundingMode.HALF_UP);
            } else {
                uangBayar = totalHarga.setScale(2, RoundingMode.HALF_UP);
                kembalian = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }
            target.setStatusPembayaran(StatusPembayaran.LUNAS);
            target.setMetodePembayaran(metode);
            target.setUangBayar(uangBayar);
            target.setKembalian(kembalian);
        } else {
            target.setStatusPembayaran(StatusPembayaran.BELUM_LUNAS);
            target.setMetodePembayaran(null);
            target.setUangBayar(null);
            target.setKembalian(null);
        }
    }

    private void attachValidatedRelations(PesananDineIn pesanan) throws ServiceException {
        Pelanggan existingPelanggan = pelangganRepository.findById(pesanan.getPelanggan().getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pelanggan dengan id " + pesanan.getPelanggan().getId() + " tidak ditemukan"));
        Karyawan existingKaryawan = karyawanRepository.findById(pesanan.getKaryawan().getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Karyawan dengan id " + pesanan.getKaryawan().getId() + " tidak ditemukan"));

        pesanan.setPelanggan(existingPelanggan);
        pesanan.setKaryawan(existingKaryawan);
    }

    private BigDecimal safeAmount(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
