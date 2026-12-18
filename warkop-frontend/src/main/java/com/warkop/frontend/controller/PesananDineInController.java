package com.warkop.frontend.controller;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.Menu;
import com.warkop.frontend.model.PesananDineIn;
import com.warkop.frontend.model.PesananDineInDetail;
import com.warkop.frontend.model.Status;
import com.warkop.frontend.process.KaryawanProcess;
import com.warkop.frontend.process.MenuProcess;
import com.warkop.frontend.process.PelangganProcess;
import com.warkop.frontend.process.PesananDineInProcess;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger log = LoggerFactory.getLogger(PesananDineInController.class);

    @Autowired
    private PesananDineInProcess pesananDineInProcess;

    @Autowired
    private PelangganProcess pelangganProcess;

    @Autowired
    private KaryawanProcess karyawanProcess;

    @Autowired
    private MenuProcess menuProcess;

    @GetMapping({"", "/"})
    public String getAllPesananDineIn(Model model) {
        model.addAttribute("activePage", "dine-in");
        try {
            model.addAttribute("pesanans", pesananDineInProcess.getAllPesananDineIn());
        } catch (ServiceException se) {
            model.addAttribute("pesanans", Collections.emptyList());
            model.addAttribute("backendError", se.getMessage());
        } catch (Exception e) {
            model.addAttribute("pesanans", Collections.emptyList());
            model.addAttribute("backendError", "Tidak dapat memuat data pesanan dine-in dari server backend.");
        }
        return "dinein/showAll";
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
                                   RedirectAttributes redirectAttributes) {
        try {
            // Resolve pelanggan
            if (pelangganNama != null && !pelangganNama.isBlank()) {
                pesanan.getPelanggan().setId(
                        PesananFormHelper.resolveOrCreatePelangganId(pelangganProcess, pelangganNama));
            }
            
            // Parse cart items dari JSON
            List<PesananFormHelper.CartItem> items = PesananFormHelper.parseCartItems(cartItems);
            if (items.isEmpty()) {
                throw new ServiceException("Pilih minimal 1 menu terlebih dahulu dengan mengeklik kartu menu di panel samping");
            }

            // Build single pesanan dengan multiple details
            pesanan.setTanggalPesanan(LocalDate.now());
            List<PesananDineInDetail> details = new java.util.ArrayList<>();
            
            for (PesananFormHelper.CartItem item : items) {
                PesananDineInDetail detail = new PesananDineInDetail();
                Menu menu = new Menu();
                menu.setId(item.getMenuId());
                detail.setMenu(menu);
                detail.setJumlah(item.getJumlah());
                details.add(detail);
            }
            pesanan.setDetails(details);

            // Send pesanan (dengan array details) ke backend
            PesananDineIn saved = pesananDineInProcess.savePesananDineIn(pesanan);
            
            if (saved != null && saved.getId() != null) {
                redirectAttributes.addFlashAttribute("toastMessage", 
                        "Pesanan " + saved.getNomorPesanan() + " berhasil dibuat! Silahkan lakukan pembayaran.");
                redirectAttributes.addFlashAttribute("toastType", "success");
                // Redirect ke detail dengan modal parameter
                return "redirect:/pesanan-dine-in/detail?id=" + saved.getId() + "&showQris=true";
            } else {
                throw new ServiceException("Gagal membuat pesanan - tidak ada response dari backend");
            }
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend: " + e.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/pesanan-dine-in/";
    }

    @GetMapping("/detail")
    public String detailPesananDineIn(@RequestParam Long id, 
                                      @RequestParam(required = false, defaultValue = "false") Boolean showQris,
                                      Model model, 
                                      RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "dine-in");
        try {
            model.addAttribute("pesanan", pesananDineInProcess.getPesananDineInById(id));
            model.addAttribute("showQrisModal", showQris);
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
