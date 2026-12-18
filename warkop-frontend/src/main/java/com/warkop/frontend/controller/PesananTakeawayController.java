package com.warkop.frontend.controller;

import com.warkop.frontend.exception.ServiceException;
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

@Controller
@RequestMapping("/pesanan-takeaway")
public class PesananTakeawayController {

    @Autowired
    private PesananTakeawayProcess pesananTakeawayProcess;

    @Autowired
    private PelangganProcess pelangganProcess;

    @Autowired
    private KaryawanProcess karyawanProcess;

    @Autowired
    private MenuProcess menuProcess;

    @GetMapping({"", "/"})
    public String getAllPesananTakeaway(Model model) {
        model.addAttribute("activePage", "takeaway");
        try {
            model.addAttribute("pesanans", pesananTakeawayProcess.getAllPesananTakeaway());
        } catch (ServiceException se) {
            model.addAttribute("pesanans", Collections.emptyList());
            model.addAttribute("backendError", se.getMessage());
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
    public String addPesananTakeaway(@ModelAttribute PesananTakeaway pesanan, RedirectAttributes redirectAttributes) {
        try {
            Status status = pesananTakeawayProcess.savePesananTakeaway(pesanan);
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Pesanan Takeaway berhasil ditambahkan");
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
            model.addAttribute("contextLabel", "Metode Ambil");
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
            model.addAttribute("pesanan", pesananTakeawayProcess.getPesananTakeawayById(id));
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
    public String updatePesananTakeaway(@ModelAttribute PesananTakeaway pesanan, RedirectAttributes redirectAttributes) {
        try {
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
