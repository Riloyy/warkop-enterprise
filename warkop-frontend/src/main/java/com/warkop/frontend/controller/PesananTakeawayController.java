package com.warkop.frontend.controller;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.Menu;
import com.warkop.frontend.model.PesananTakeaway;
import com.warkop.frontend.model.PesananTakeawayDetail;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/pesanan-takeaway")
public class PesananTakeawayController {

    private static final String STATUS_LUNAS = "LUNAS";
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
            List<PesananTakeaway> sorted = new ArrayList<>(raw);
            sorted.sort(Comparator.comparing(PesananTakeaway::getId, Comparator.nullsLast(Comparator.reverseOrder())));
            model.addAttribute("pesanans", sorted);
            if (openQrisId != null) {
                PesananTakeaway detail = pesananTakeawayProcess.getPesananTakeawayById(openQrisId);
                model.addAttribute("openQrisPesanan", detail);
            }
        } catch (ServiceException se) {
            model.addAttribute("pesanans", Collections.emptyList());
            model.addAttribute("backendError", se.getMessage());
        } catch (RuntimeException re) {
            model.addAttribute("pesanans", Collections.emptyList());
            model.addAttribute("backendError", "Error saat memproses data: " + re.getMessage());
        } catch (Exception e) {
            model.addAttribute("pesanans", Collections.emptyList());
            model.addAttribute("backendError", "Tidak dapat memuat data pesanan takeaway dari server backend.");
        }
        return "takeaway/showAll";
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
                                     @RequestParam(required = false, defaultValue = "QRIS") String metodePembayaran,
                                     @RequestParam(required = false) BigDecimal uangBayar,
                                     RedirectAttributes redirectAttributes) {
        try {
            // Pelanggan: ketik nama saja; yang belum ada dibuat otomatis sebagai NON_MEMBER.
            if (pelangganNama != null && !pelangganNama.isBlank()) {
                pesanan.getPelanggan().setId(
                        PesananFormHelper.resolveOrCreatePelangganId(pelangganProcess, pelangganNama));
            }
            // Tanggal selalu hari ini.
            pesanan.setTanggalPesanan(LocalDate.now());

            List<PesananFormHelper.CartItem> items = PesananFormHelper.parseCartItems(cartItems);
            if (items.isEmpty() && pesanan.getMenu() != null && pesanan.getMenu().getId() != null
                    && pesanan.getJumlah() != null && pesanan.getJumlah() > 0) {
                items = List.of(new PesananFormHelper.CartItem(pesanan.getMenu().getId(), pesanan.getJumlah()));
            }
            if (items.isEmpty()) {
                throw new ServiceException("Pilih minimal 1 menu terlebih dahulu dengan mengeklik kartu menu di panel samping");
            }

            PesananTakeaway baru = new PesananTakeaway();
            baru.setPelanggan(pesanan.getPelanggan());
            baru.setKaryawan(pesanan.getKaryawan());
            baru.setMetodeAmbil(pesanan.getMetodeAmbil());
            baru.setCatatan(pesanan.getCatatan());
            baru.setTanggalPesanan(LocalDate.now());

            String metode = metodePembayaran != null ? metodePembayaran.trim().toUpperCase() : "QRIS";
            boolean bayarNanti = "BAYAR_NANTI".equals(metode);
            if (bayarNanti) {
                baru.setStatusPembayaran(STATUS_BELUM_LUNAS);
            } else {
                baru.setStatusPembayaran(STATUS_LUNAS);
                baru.setMetodePembayaran(metode);
                baru.setUangBayar(uangBayar);
            }

            List<PesananTakeawayDetail> details = new ArrayList<>();
            int totalQty = 0;
            for (PesananFormHelper.CartItem item : items) {
                Menu m = new Menu();
                m.setId(item.getMenuId());
                details.add(new PesananTakeawayDetail(m, item.getJumlah(), BigDecimal.ZERO));
                totalQty += item.getJumlah();
            }
            baru.setDetails(details);
            baru.setMenu(details.get(0).getMenu());
            baru.setJumlah(totalQty);

            pesananTakeawayProcess.savePesananTakeaway(baru);
            String statusNote = bayarNanti ? "Belum Lunas — bayar di kasir" : ("Lunas via " + baru.getMetodePembayaranLabel());
            redirectAttributes.addFlashAttribute("toastMessage",
                    "Pesanan Takeaway berhasil dicatat (" + items.size() + " jenis menu, " + statusNote + ")");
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
            if (STATUS_LUNAS.equalsIgnoreCase(pesanan.getStatusPembayaran())) {
                redirectAttributes.addFlashAttribute("toastMessage",
                        "Pesanan Takeaway " + pesanan.getNomorPesanan() + " sudah berstatus LUNAS dan tidak dapat diubah.");
                redirectAttributes.addFlashAttribute("toastType", "failed");
                return "redirect:/pesanan-takeaway/";
            }
            model.addAttribute("pesanan", pesanan);
            model.addAttribute("pelangganNama", pesanan.getPelanggan() != null ? pesanan.getPelanggan().getNama() : "");
            model.addAttribute("initialCartItemsJson", PesananFormHelper.toInitialCartJson(pesanan));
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
                                        @RequestParam(required = false) String cartItems,
                                        RedirectAttributes redirectAttributes) {
        try {
            if (pelangganNama != null && !pelangganNama.isBlank()) {
                pesanan.getPelanggan().setId(
                        PesananFormHelper.resolveOrCreatePelangganId(pelangganProcess, pelangganNama));
            }
            List<PesananFormHelper.CartItem> items = PesananFormHelper.parseCartItems(cartItems);
            if (!items.isEmpty()) {
                List<PesananTakeawayDetail> details = new ArrayList<>();
                int totalQty = 0;
                for (PesananFormHelper.CartItem item : items) {
                    Menu m = new Menu();
                    m.setId(item.getMenuId());
                    details.add(new PesananTakeawayDetail(m, item.getJumlah(), BigDecimal.ZERO));
                    totalQty += item.getJumlah();
                }
                pesanan.setDetails(details);
                pesanan.setMenu(details.get(0).getMenu());
                pesanan.setJumlah(totalQty);
            }
            // Pastikan statusPembayaran tidak pernah di-override melalui form edit.
            pesanan.setStatusPembayaran(STATUS_BELUM_LUNAS);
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
            @RequestParam(required = false) String metodePembayaran,
            @RequestParam(required = false) BigDecimal uangBayar,
            @RequestParam(required = false) String redirectTo,
            RedirectAttributes redirectAttributes) {
        try {
            Status status = (metodePembayaran == null && uangBayar == null)
                    ? pesananTakeawayProcess.bayarPesananTakeaway(id)
                    : pesananTakeawayProcess.bayarPesananTakeaway(id, metodePembayaran, uangBayar);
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
