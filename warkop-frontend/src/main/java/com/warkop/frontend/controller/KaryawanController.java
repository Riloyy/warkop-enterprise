package com.warkop.frontend.controller;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.Karyawan;
import com.warkop.frontend.model.Status;
import com.warkop.frontend.process.KaryawanProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;

@Controller
@RequestMapping("/karyawan")
public class KaryawanController {

    @Autowired
    private KaryawanProcess karyawanProcess;

    @GetMapping({"", "/"})
    public String getAllKaryawan(Model model) {
        model.addAttribute("activePage", "karyawan");
        try {
            model.addAttribute("karyawans", karyawanProcess.getAllKaryawan());
        } catch (ServiceException se) {
            model.addAttribute("karyawans", Collections.emptyList());
            model.addAttribute("backendError", se.getMessage());
        } catch (Exception e) {
            model.addAttribute("karyawans", Collections.emptyList());
            model.addAttribute("backendError", "Tidak dapat memuat data karyawan dari server backend.");
        }
        return "karyawan/showAll";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("activePage", "karyawan");
        model.addAttribute("karyawan", new Karyawan());
        return "karyawan/add";
    }

    @PostMapping("/add")
    public String addKaryawan(@ModelAttribute Karyawan karyawan, RedirectAttributes redirectAttributes) {
        try {
            Status status = karyawanProcess.saveKaryawan(karyawan);
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Karyawan berhasil ditambahkan");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/karyawan/";
    }

    @GetMapping("/detail")
    public String detailKaryawan(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "karyawan");
        try {
            model.addAttribute("karyawan", karyawanProcess.getKaryawanById(id));
            return "karyawan/detail";
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/karyawan/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Data karyawan tidak ditemukan.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/karyawan/";
        }
    }

    @GetMapping("/update")
    public String showEditForm(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "karyawan");
        try {
            model.addAttribute("karyawan", karyawanProcess.getKaryawanById(id));
            return "karyawan/edit";
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/karyawan/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Data karyawan tidak ditemukan.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/karyawan/";
        }
    }

    @PostMapping("/update")
    public String updateKaryawan(@ModelAttribute Karyawan karyawan, RedirectAttributes redirectAttributes) {
        try {
            Status status = karyawanProcess.updateKaryawan(karyawan);
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Karyawan berhasil diperbarui");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/karyawan/";
    }

    @PostMapping("/delete")
    public String deleteKaryawan(@ModelAttribute Karyawan karyawan, RedirectAttributes redirectAttributes) {
        try {
            Status status = karyawanProcess.deleteKaryawanById(karyawan.getId());
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Karyawan berhasil dihapus");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/karyawan/";
    }
}
