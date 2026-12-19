package com.warkop.frontend.controller;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.Pelanggan;
import com.warkop.frontend.model.Status;
import com.warkop.frontend.process.PelangganProcess;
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
@RequestMapping("/pelanggan")
public class PelangganController {

    @Autowired
    private PelangganProcess pelangganProcess;

    @GetMapping({"", "/"})
    public String getAllPelanggan(Model model,
                                  @RequestParam(required = false, defaultValue = "member") String tab) {
        model.addAttribute("activePage", "pelanggan");
        model.addAttribute("activeTab", "non-member".equalsIgnoreCase(tab) ? "non-member" : "member");
        try {
            List<Pelanggan> all = pelangganProcess.getAllPelanggan();
            List<Pelanggan> members = all.stream().filter(Pelanggan::isMember).toList();
            List<Pelanggan> nonMembers = all.stream().filter(p -> !p.isMember()).toList();
            model.addAttribute("pelanggans", all);
            model.addAttribute("pelangganMembers", members);
            model.addAttribute("pelangganNonMembers", nonMembers);
        } catch (ServiceException se) {
            model.addAttribute("pelanggans", Collections.emptyList());
            model.addAttribute("pelangganMembers", Collections.emptyList());
            model.addAttribute("pelangganNonMembers", Collections.emptyList());
            model.addAttribute("backendError", se.getMessage());
        } catch (Exception e) {
            model.addAttribute("pelanggans", Collections.emptyList());
            model.addAttribute("pelangganMembers", Collections.emptyList());
            model.addAttribute("pelangganNonMembers", Collections.emptyList());
            model.addAttribute("backendError", "Tidak dapat memuat data pelanggan dari server backend.");
        }
        return "pelanggan/showAll";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("activePage", "pelanggan");
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setTanggalDaftar(LocalDate.now());
        pelanggan.setTipePelanggan(Pelanggan.TIPE_MEMBER);
        model.addAttribute("pelanggan", pelanggan);
        return "pelanggan/add";
    }

    @PostMapping("/add")
    public String addPelanggan(@ModelAttribute Pelanggan pelanggan, RedirectAttributes redirectAttributes) {
        try {
            pelanggan.setTipePelanggan(Pelanggan.TIPE_MEMBER);
            Status status = pelangganProcess.savePelanggan(pelanggan);
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Pelanggan Member berhasil ditambahkan");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/pelanggan/";
    }

    @GetMapping("/detail")
    public String detailPelanggan(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "pelanggan");
        try {
            model.addAttribute("pelanggan", pelangganProcess.getPelangganById(id));
            return "pelanggan/detail";
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pelanggan/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Data pelanggan tidak ditemukan.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pelanggan/";
        }
    }

    @GetMapping("/update")
    public String showEditForm(@RequestParam Long id,
                               @RequestParam(required = false, defaultValue = "false") boolean promote,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "pelanggan");
        try {
            Pelanggan pelanggan = pelangganProcess.getPelangganById(id);
            if (promote) {
                pelanggan.setTipePelanggan(Pelanggan.TIPE_MEMBER);
                if ("-".equals(pelanggan.getNoHp())) {
                    pelanggan.setNoHp("");
                }
                if ("-".equals(pelanggan.getAlamat())) {
                    pelanggan.setAlamat("");
                }
            } else {
                pelanggan.setTipePelanggan(pelanggan.getEffectiveTipePelanggan());
            }
            model.addAttribute("pelanggan", pelanggan);
            model.addAttribute("promoteMode", promote);
            return "pelanggan/edit";
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pelanggan/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Data pelanggan tidak ditemukan.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pelanggan/";
        }
    }

    @PostMapping("/update")
    public String updatePelanggan(@ModelAttribute Pelanggan pelanggan, RedirectAttributes redirectAttributes) {
        String targetTab = Pelanggan.TIPE_NON_MEMBER.equalsIgnoreCase(pelanggan.getTipePelanggan())
                ? "non-member" : "member";
        try {
            Status status = pelangganProcess.updatePelanggan(pelanggan);
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Pelanggan berhasil diperbarui");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/pelanggan/?tab=" + targetTab;
    }

    @PostMapping("/delete")
    public String deletePelanggan(@ModelAttribute Pelanggan pelanggan,
                                  @RequestParam(required = false, defaultValue = "member") String activeTab,
                                  RedirectAttributes redirectAttributes) {
        String targetTab = "non-member".equalsIgnoreCase(activeTab) ? "non-member" : "member";
        try {
            Status status = pelangganProcess.deletePelangganById(pelanggan.getId());
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Pelanggan berhasil dihapus");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/pelanggan/?tab=" + targetTab;
    }
}
