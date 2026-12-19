package com.warkop.frontend.controller;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.GabunganPesanan;
import com.warkop.frontend.model.Menu;
import com.warkop.frontend.model.PesananTakeaway;
import com.warkop.frontend.model.Status;
import com.warkop.frontend.process.KaryawanProcess;
import com.warkop.frontend.process.MenuProcess;
import com.warkop.frontend.process.PelangganProcess;
import com.warkop.frontend.process.PesananTakeawayProcess;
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
@RequestMapping("/pesanan-takeaway")
public class PesananTakeawayController {

    private static final String STATUS_BELUM_LUNAS = "BELUM_LUNAS";

    @Autowired
    private PesananTakeawayProcess pesananTakeawayProcess;

    @Autowired
    private PelangganProcess pelangganProcess;

    @Autowired
    private KaryawanProcess karyawanProcess;

    @Autowired
    private MenuProcess menuProcess;

    @GetMapping({"", "/"})
    public String getAllPesananTakeaway(Model model,
                                     @RequestParam(required = false) Long openQrisId) {
        model.addAttribute("activePage", "takeaway");
        try {
            List<PesananTakeaway> raw = pesananTakeawayProcess.getAllPesananTakeaway();
            // Gabungkan baris yang memiliki pelanggan, karyawan, tanggal, dan context sama
            List<GabunganPesanan> gabung = gabungBarisTakeaway(raw);
            model.addAttribute("pesanansGabungan", gabung);
            // Jika ada openQrisId, ambil detail pesanan untuk trigger modal
            if (openQrisId != null) {
                PesananTakeaway detail = pesananTakeawayProcess.getPesananTakeawayById(openQrisId);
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
            model.addAttribute("backendError", "Tidak dapat memuat data pesanan takeaway dari server backend.");
        }
        return "takeaway/showAll";
    }

    /**
     * Menggabungkan daftar PesananTakeaway berdasarkan kunci:
     * pelanggan.id | karyawan.id | tanggalPesanan | metodeAmbil.
     * Setiap grup menjadi satu GabunganPesanan.
     */
    private List<GabunganPesanan> gabungBarisTakeaway(List<PesananTakeaway> raw) {
        if (raw == null || raw.isEmpty()) return Collections.emptyList();
        java.util.Map<String, GabunganPesanan> map = new java.util.LinkedHashMap<>();
        for (PesananTakeaway p : raw) {
            // kunci gabungan: pelanggan + karyawan + tanggal + metode
            String key = (p.getPelanggan() != null ? p.getPelanggan().getId() : "-") + "|"
                    + (p.getKaryawan() != null ? p.getKaryawan().getId() : "-") + "|"
                    + p.getTanggalPesanan() + "|"
                    + (p.getMetodeAmbil() != null ? p.getMetodeAmbil() : "ambil");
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
                gbaru.setContextValue(p.getMetodeAmbil() != null ? p.getMetodeAmbil() : "-");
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
        model.addAttribute("activePage", "takeaway");
        try {
            PesananTakeaway pesanan = new PesananTakeaway();
            pesanan.setTanggalPesanan(LocalDate.now());
            pesanan.setJumlah(1);
            model.addAttribute("pesanan", pesanan);
            model.addAttribute("tanggalHariIni", LocalDate.now());
            loadMasterOptions(model);
            return "takeaway/add";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage",
                    "Gagal mengambil data master (pelanggan, karyawan, menu) dari backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-takeaway/";
        }
    }

    @PostMapping("/add")
    public String addPesananTakeaway(@ModelAttribute PesananTakeaway pesanan,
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

            java.util.List<PesananFormHelper.CartItem> items = PesananFormHelper.parseCartItems(cartItems);
            if (items.isEmpty() && pesanan.getMenu() != null && pesanan.getMenu().getId() != null
                    && pesanan.getJumlah() != null && pesanan.getJumlah() > 0) {
                PesananFormHelper.CartItem single = new PesananFormHelper.CartItem();
                single.setMenuId(pesanan.getMenu().getId());
                single.setJumlah(pesanan.getJumlah());
                items = java.util.List.of(single);
            }
            if (items.isEmpty()) {
                throw new ServiceException("Pilih minimal 1 menu terlebih dahulu dengan mengeklik kartu menu di panel samping");
            }

            // Buat SATU pesanan gabungan (model backend: 1 pesanan = 1 menu referensi).
            PesananTakeaway gabungan = new PesananTakeaway();
            gabungan.setPelanggan(pesanan.getPelanggan());
            gabungan.setKaryawan(pesanan.getKaryawan());
            gabungan.setMetodeAmbil(pesanan.getMetodeAmbil());
            gabungan.setCatatan(pesanan.getCatatan());
            gabungan.setTanggalPesanan(LocalDate.now());
            gabungan.setStatusPembayaran(STATUS_BELUM_LUNAS);
            PesananFormHelper.CartItem first = items.get(0);
            Menu menu = new Menu();
            menu.setId(first.getMenuId());
            gabungan.setMenu(menu);
            gabungan.setJumlah(jumlah > 0 ? jumlah : first.getJumlah());

            pesananTakeawayProcess.savePesananTakeaway(gabungan);
            redirectAttributes.addFlashAttribute("toastMessage",
                    "Pesanan Takeaway berhasil dibuat untuk hari ini");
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
        return "redirect:/pesanan-takeaway/";
    }

    @GetMapping("/detail")
    public String detailPesananTakeaway(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "takeaway");
        try {
            model.addAttribute("pesanan", pesananTakeawayProcess.getPesananTakeawayById(id));
            return "takeaway/detail";
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-takeaway/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Data pesanan takeaway tidak ditemukan.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-takeaway/";
        }
    }

    @GetMapping("/struk")
    public String strukPesananTakeaway(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "takeaway");
        try {
            PesananTakeaway pesanan = pesananTakeawayProcess.getPesananTakeawayById(id);
            model.addAttribute("jenisTransaksi", "Takeaway");
            model.addAttribute("contextLabel", "Metode Pengambilan");
            model.addAttribute("contextValue", pesanan.getMetodeAmbil());
            model.addAttribute("backUrl", "/pesanan-takeaway/");
            model.addAttribute("detailUrl", "/pesanan-takeaway/detail?id=" + pesanan.getId());
            model.addAttribute("payActionUrl", "/pesanan-takeaway/bayar");
            model.addAttribute("strukUrl", "/pesanan-takeaway/struk?id=" + pesanan.getId());
            model.addAttribute("pesanan", pesanan);
            return "struk/print";
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-takeaway/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Data struk pesanan takeaway tidak ditemukan.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-takeaway/";
        }
    }

    @GetMapping("/update")
    public String showEditForm(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "takeaway");
        try {
            PesananTakeaway pesanan = pesananTakeawayProcess.getPesananTakeawayById(id);
            model.addAttribute("pesanan", pesanan);
            model.addAttribute("pelangganNama", pesanan.getPelanggan() != null ? pesanan.getPelanggan().getNama() : "");
            loadMasterOptions(model);
            return "takeaway/edit";
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-takeaway/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Data pesanan takeaway tidak ditemukan.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pesanan-takeaway/";
        }
    }

    @PostMapping("/update")
    public String updatePesananTakeaway(@ModelAttribute PesananTakeaway pesanan,
                                        @RequestParam(required = false) String pelangganNama,
                                        RedirectAttributes redirectAttributes) {
        try {
            if (pelangganNama != null && !pelangganNama.isBlank()) {
                pesanan.getPelanggan().setId(
                        PesananFormHelper.resolveOrCreatePelangganId(pelangganProcess, pelangganNama));
            }
            Status status = pesananTakeawayProcess.updatePesananTakeaway(pesanan);
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Pesanan Takeaway berhasil diperbarui");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/pesanan-takeaway/";
    }

    @PostMapping("/bayar")
    public String bayarPesananTakeaway(
            @RequestParam Long id,
            @RequestParam(required = false) String redirectTo,
            RedirectAttributes redirectAttributes) {
        try {
            Status status = pesananTakeawayProcess.bayarPesananTakeaway(id);
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Pembayaran pesanan Takeaway dikonfirmasi Lunas");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        String target = (redirectTo != null && redirectTo.startsWith("/pesanan-takeaway/"))
                ? redirectTo : "/pesanan-takeaway/";
        return "redirect:" + target;
    }

    @PostMapping("/delete")
    public String deletePesananTakeaway(@ModelAttribute PesananTakeaway pesanan, RedirectAttributes redirectAttributes) {
        try {
            Status status = pesananTakeawayProcess.deletePesananTakeawayById(pesanan.getId());
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Pesanan Takeaway berhasil dihapus");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/pesanan-takeaway/";
    }

    private void loadMasterOptions(Model model) throws Exception {
        model.addAttribute("pelanggans", pelangganProcess.getAllPelanggan());
        model.addAttribute("karyawans", karyawanProcess.getAllKaryawan());
        model.addAttribute("menus", menuProcess.getAllMenu());
    }
}
