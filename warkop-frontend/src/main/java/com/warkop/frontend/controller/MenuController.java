package com.warkop.frontend.controller;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.Menu;
import com.warkop.frontend.model.Status;
import com.warkop.frontend.process.MenuProcess;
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
@RequestMapping("/menu")
public class MenuController {

    @Autowired
    private MenuProcess menuProcess;

    @GetMapping({"", "/"})
    public String getAllMenu(Model model) {
        model.addAttribute("activePage", "menu");
        try {
            model.addAttribute("menus", menuProcess.getAllMenu());
        } catch (ServiceException se) {
            model.addAttribute("menus", Collections.emptyList());
            model.addAttribute("backendError", se.getMessage());
        } catch (Exception e) {
            model.addAttribute("menus", Collections.emptyList());
            model.addAttribute("backendError", "Tidak dapat memuat data menu dari server backend.");
        }
        return "menu/showAll";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("activePage", "menu");
        model.addAttribute("menu", new Menu());
        return "menu/add";
    }

    @PostMapping("/add")
    public String addMenu(@ModelAttribute Menu menu, RedirectAttributes redirectAttributes) {
        try {
            Status status = menuProcess.saveMenu(menu);
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Menu berhasil ditambahkan");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/menu/";
    }

    @GetMapping("/detail")
    public String detailMenu(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "menu");
        try {
            model.addAttribute("menu", menuProcess.getMenuById(id));
            return "menu/detail";
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/menu/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Data menu tidak ditemukan.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/menu/";
        }
    }

    @GetMapping("/update")
    public String showEditForm(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "menu");
        try {
            model.addAttribute("menu", menuProcess.getMenuById(id));
            return "menu/edit";
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/menu/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Data menu tidak ditemukan.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/menu/";
        }
    }

    @PostMapping("/update")
    public String updateMenu(@ModelAttribute Menu menu, RedirectAttributes redirectAttributes) {
        try {
            Status status = menuProcess.updateMenu(menu);
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Menu berhasil diperbarui");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/menu/";
    }

    @PostMapping("/delete")
    public String deleteMenu(@ModelAttribute Menu menu, RedirectAttributes redirectAttributes) {
        try {
            Status status = menuProcess.deleteMenuById(menu.getId());
            redirectAttributes.addFlashAttribute("toastMessage",
                    status != null ? status.getResponseMessage() : "Menu berhasil dihapus");
            redirectAttributes.addFlashAttribute("toastType", "success");
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Terjadi gangguan pada server backend.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
        }
        return "redirect:/menu/";
    }
}
