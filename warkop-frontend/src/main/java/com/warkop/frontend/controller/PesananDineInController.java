package com.warkop.frontend.controller;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.GabunganPesanan;
import com.warkop.frontend.model.Menu;
import com.warkop.frontend.model.PesananDineIn;
import com.warkop.frontend.model.Status;
import com.warkop.frontend.process.KaryawanProcess;
import com.warkop.frontend.process.MenuProcess;
import com.warkop.frontend.process.PelangganProcess;
import com.warkop.frontend.process.PesananDineInProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/pesanan-dine-in")
public class PesananDineInController {

    private static final String STATUS_BELUM_LUNAS = "BELUM_LUNAS";

    @Autowired
    private PesananDineInProcess pesananDineInProcess;

    @Autowired
    private PelangganProcess pelangganProcess;

    @Autowired
    private KaryawanProcess karyawanProcess;

    @Autowired
    private MenuProcess menuProcess;

    @GetMapping({"", "/"})
    public String getAllPesananDineIn(Model model,
                                     @RequestParam(required = false) Long openQrisId) {
        model.addAttribute("activePage", "dine-in");
        try {
            List<PesananDineIn> raw = pesananDineInProcess.getAllPesananDineIn();
            // Gabungkan baris yang memiliki pelanggan, karyawan, tanggal, dan context sama
            List<GabunganPesanan> gabung = gabungBarisDineIn(raw);
            model.addAttribute("pesanansGabungan", gabung);
            // Jika ada openQrisId, ambil detail pesanan untuk trigger modal
            if (openQrisId != null) {
                PesananDineIn detail = pesananDineInProcess.getPesananDineInById(openQrisId);
                model.addAttribute("openQrisPesanan", detail);
            }
        } catch (ServiceException se) {
            model.addAttribute("pesanansGabungan", Collections.emptyList());
            model.addAttribute("backendError", se.getMessage());
        } catch (RuntimeException re) {
            model.addAttribute("pesanansGabungan", Collections.emptyList());
            model.addAttribute("backendError", "Error saat memproses data: " + re.getMessage());
        } catch (Exception e) {
            model.addAttribute("pesanansGabungan", Collections.emptyList());
            model.addAttribute("backendError", "Tidak dapat memuat data pesanan dine-in dari server backend.");
        }
        return "dinein/showAll";
    }

    /**
     * Menggabungkan daftar PesananDineIn berdasarkan kunci:
     * pelanggan.id | karyawan.id | tanggalPesanan | contextValue (nomorMeja/metode).
     * Setiap grup menjadi satu GabunganPesanan.
     */
    private List<GabunganPesanan> gabungBarisDineIn(List<PesananDineIn> raw) {
        if (raw == null || raw.isEmpty()) return Collections.emptyList();
        java.util.Map<String, GabunganPesanan> map = new java.util.LinkedHashMap<>();
        for (PesananDineIn p : raw) {
            // kunci gabungan: pelanggan + karyawan + tanggal + konteks
            String key = (p.getPelanggan() != null ? p.getPelanggan().getId() : "-") + "|"
                    + (p.getKaryawan() != null ? p.getKaryawan().getId() : "-") + "|"
                    + p.getTanggalPesanan() + "|"
                    + (p.getNomorMeja() != null ? p.getNomorMeja() : "meja-biasa");
            int qty = p.getJumlah() != null ? p.getJumlah() : 1;
            String menuName = p.getMenu() != null ? p.getMenu().getNama() : null;
            GabunganPesanan g = map.get(key);
            if (g == null) {
                GabunganPesanan gbaru = new GabunganPesanan();
                gbaru.setId(p.getId());
                gbaru.setNomorPesanan(p.getNomorPesanan());
                gbaru.setTanggalPesanan(p.getTanggalPesanan());
                gbaru.setPelangganNama(p.getPelanggan() != null ? p.getPelanggan().getNama() : "-");
                gbaru.setKaryawanNama(p.getKaryawan() != null ? p.getKaryawan().getNama() : "-");
                gbaru.setContextValue(p.getNomorMeja() != null ? p.getNomorMeja() : "-");
                gbaru.addMenu(menuName, qty);
                gbaru.setJumlahTotal(qty);
                gbaru.setTotalHargaTotal(p.getTotalHarga() != null ? p.getTotalHarga() : 0.0);
                gbaru.setStatusPembayaran(p.getStatusPembayaran() != null ? p.getStatusPembayaran() : "BELUM_LUNAS");
                map.put(key, gbaru);
            } else {
                // gabungkan menu, jumlah, total
                g.addMenu(menuName, qty);
                g.setJumlahTotal(g.getJumlahTotal() + qty);
                g.setTotalHargaTotal(g.getTotalHargaTotal() + (p.getTotalHarga() != null ? p.getTotalHarga() : 0.0));
                // status: jika ada LUNAS, tampil LUNAS
                if ("LUNAS".equals(p.getStatusPembayaran())) {
                    g.setStatusPembayaran("LUNAS");
                }
            }
        }
        return new java.util.ArrayList<>(map.values());
    }

    @GetMapping("/add")
    public String showAddForm(Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "dine-in");
        try {
            PesananDineIn pesanan = new PesananDineIn();
            pesanan.setTanggalPesanan(LocalDate.now());
            pesanan.setJumlah(1);
            model.addAttribute("pesanan", pesanan);
            model.addAttribute("tanggalHariIni", LocalDate.now());
            loadMasterOptions(model);
            return "dinein/add";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage",
                    "Gagal mengambil data master (pelanggan, karyawan, menu) dari backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-dine-in/";
        }
    }

    @PostMapping("/add")
    public String addPesananDineIn(@ModelAttribute PesananDineIn pesanan,
                                   @RequestParam(required = false) String pelangganNama,
                                   @RequestParam(required = false) String cartItems,
                                   RedirectAttributes redirectAttributes,
                                     @RequestParam(required = false, defaultValue = "1") int jumlah) {
        try {
            // Pelanggan: ketik nama saja; yang belum ada dibuat otomatis ke daftar pelanggan.
            if (pelangganNama != null && !pelangganNama.isBlank()) {
                pesanan.getPelanggan().setId(
                        PesananFormHelper.resolveOrCreatePelangganId(pelangganProcess, pelangganNama));
            }
            // Tanggal selalu hari ini.
            pesanan.setTanggalPesanan(LocalDate.now());

            // 1 pelanggan bisa memesan banyak menu: daftar pesanan di panel samping dikirim sebagai JSON,
            // tiap item menu dibuat jadi 1 pesanan (model backend tetap 1 pesanan = 1 menu).
            java.util.List<PesananFormHelper.CartItem> items = PesananFormHelper.parseCartItems(cartItems);
            if (items.isEmpty() && pesanan.getMenu() != null && pesanan.getMenu().getId() != null
                    && pesanan.getJumlah() != null && pesanan.getJumlah() > 0) {
                // Fallback form lama (1 menu) bila cart kosong.
                PesananFormHelper.CartItem single = new PesananFormHelper.CartItem();
                single.setMenuId(pesanan.getMenu().getId());
                single.setJumlah(pesanan.getJumlah());
                items = java.util.List.of(single);
            }
            if (items.isEmpty()) {
                throw new ServiceException("Pilih minimal 1 menu terlebih dahulu dengan mengeklik kartu menu di panel samping");
            }

            // Buat SATU pesanan gabungan (model backend: 1 pesanan = 1 menu referensi).
            PesananDineIn gabungan = new PesananDineIn();
            gabungan.setPelanggan(pesanan.getPelanggan());
            gabungan.setKaryawan(pesanan.getKaryawan());
            gabungan.setNomorMeja(pesanan.getNomorMeja());
            gabungan.setCatatan(pesanan.getCatatan());
            gabungan.setTanggalPesanan(LocalDate.now());
            gabungan.setStatusPembayaran(STATUS_BELUM_LUNAS);
            PesananFormHelper.CartItem first = items.get(0);
            Menu menu = new Menu();
            menu.setId(first.getMenuId());
            gabungan.setMenu(menu);
            gabungan.setJumlah(jumlah > 0 ? jumlah : first.getJumlah());

            pesananDineInProcess.savePesananDineIn(gabungan);
            redirectAttributes.addFlashAttribute("toastMessage",
                    "Pesanan Dine-In berhasil dibuat untuk hari ini");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", "Gagal menyimpan pesanan: " + se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (RuntimeException re) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi kesalahan: " + re.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/pesanan-dine-in/";
    }

    @GetMapping("/detail")
    public String detailPesananDineIn(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "dine-in");
        try {
            model.addAttribute("pesanan", pesananDineInProcess.getPesananDineInById(id));
            return "dinein/detail";
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-dine-in/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Data pesanan dine-in tidak ditemukan.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-dine-in/";
        }
    }

    @GetMapping("/struk")
    public String strukPesananDineIn(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "dine-in");
        try {
            PesananDineIn pesanan = pesananDineInProcess.getPesananDineInById(id);
            model.addAttribute("jenisTransaksi", "Dine-In");
            model.addAttribute("contextLabel", "Nomor Meja");
            model.addAttribute("contextValue", pesanan.getNomorMeja());
            model.addAttribute("backUrl", "/pesanan-dine-in/");
            model.addAttribute("detailUrl", "/pesanan-dine-in/detail?id=" + pesanan.getId());
            model.addAttribute("payActionUrl", "/pesanan-dine-in/bayar");
            model.addAttribute("strukUrl", "/pesanan-dine-in/struk?id=" + pesanan.getId());
            model.addAttribute("pesanan", pesanan);
            return "struk/print";
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-dine-in/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Data struk pesanan dine-in tidak ditemukan.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-dine-in/";
        }
    }

    @GetMapping("/update")
    public String showEditForm(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "dine-in");
        try {
            PesananDineIn pesanan = pesananDineInProcess.getPesananDineInById(id);
            model.addAttribute("pesanan", pesanan);
            model.addAttribute("pelangganNama", pesanan.getPelanggan() != null ? pesanan.getPelanggan().getNama() : "");
            loadMasterOptions(model);
            return "dinein/edit";
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-dine-in/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Data pesanan dine-in tidak ditemukan.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-dine-in/";
        }
    }

    @PostMapping("/update")
    public String updatePesananDineIn(@ModelAttribute PesananDineIn pesanan,
                                      @RequestParam(required = false) String pelangganNama,
                                      RedirectAttributes redirectAttributes) {
        try {
            if (pelangganNama != null && !pelangganNama.isBlank()) {
                pesanan.getPelanggan().setId(
                        PesananFormHelper.resolveOrCreatePelangganId(pelangganProcess, pelangganNama));
            }
            Status status = pesananDineInProcess.updatePesananDineIn(pesanan);
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Pesanan Dine-In berhasil diperbarui");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/pesanan-dine-in/";
    }

    @PostMapping("/bayar")
    public String bayarPesananDineIn(
            @RequestParam Long id,
            @RequestParam(required = false) String redirectTo,
            RedirectAttributes redirectAttributes) {
        try {
            Status status = pesananDineInProcess.bayarPesananDineIn(id);
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Pembayaran pesanan Dine-In dikonfirmasi Lunas");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        String target = (redirectTo != null && redirectTo.startsWith("/pesanan-dine-in/"))
                ? redirectTo : "/pesanan-dine-in/";
        return "redirect:" + target;
    }

    @PostMapping("/delete")
    public String deletePesananDineIn(@ModelAttribute PesananDineIn pesanan, RedirectAttributes redirectAttributes) {
        try {
            Status status = pesananDineInProcess.deletePesananDineInById(pesanan.getId());
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Pesanan Dine-In berhasil dihapus");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/pesanan-dine-in/";
    }

    private void loadMasterOptions(Model model) throws Exception {
        model.addAttribute("pelanggans", pelangganProcess.getAllPelanggan());
        model.addAttribute("karyawans", karyawanProcess.getAllKaryawan());
        model.addAttribute("menus", menuProcess.getAllMenu());
    }
}
