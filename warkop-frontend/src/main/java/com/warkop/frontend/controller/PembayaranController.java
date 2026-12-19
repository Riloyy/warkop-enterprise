package com.warkop.frontend.controller;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.Pembayaran;
import com.warkop.frontend.process.PembayaranProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/pembayaran")
public class PembayaranController {

    @Autowired
    private PembayaranProcess pembayaranProcess;

    @GetMapping({"", "/"})
    public String getAllPembayaran(Model model,
                                   @RequestParam(required = false, defaultValue = "SEMUA") String metode) {
        String activeFilter = metode != null ? metode.trim().toUpperCase() : "SEMUA";
        if (!List.of("SEMUA", "TUNAI", "QRIS", "TRANSFER").contains(activeFilter)) {
            activeFilter = "SEMUA";
        }
        final String filterKey = activeFilter;
        model.addAttribute("activePage", "pembayaran");
        model.addAttribute("activeFilter", filterKey);

        try {
            List<Pembayaran> all = new ArrayList<>(pembayaranProcess.getAllPembayaran());
            all.sort(Comparator.comparing(Pembayaran::getId, Comparator.nullsLast(Comparator.reverseOrder())));

            double totalSemua = sumByMethod(all, null);
            double totalTunai = sumByMethod(all, "TUNAI");
            double totalQris = sumByMethod(all, "QRIS");
            double totalTransfer = sumByMethod(all, "TRANSFER");

            long countTunai = countByMethod(all, "TUNAI");
            long countQris = countByMethod(all, "QRIS");
            long countTransfer = countByMethod(all, "TRANSFER");

            List<Pembayaran> filtered = "SEMUA".equals(filterKey)
                    ? all
                    : all.stream()
                    .filter(p -> filterKey.equalsIgnoreCase(p.getMetodePembayaran()))
                    .toList();

            model.addAttribute("pembayarans", filtered);
            model.addAttribute("totalCount", all.size());
            model.addAttribute("countTunai", countTunai);
            model.addAttribute("countQris", countQris);
            model.addAttribute("countTransfer", countTransfer);
            model.addAttribute("totalSemua", totalSemua);
            model.addAttribute("totalTunai", totalTunai);
            model.addAttribute("totalQris", totalQris);
            model.addAttribute("totalTransfer", totalTransfer);
        } catch (ServiceException se) {
            populateEmpty(model);
            model.addAttribute("backendError", se.getMessage());
        } catch (Exception e) {
            populateEmpty(model);
            model.addAttribute("backendError", "Tidak dapat memuat riwayat pembayaran dari server backend.");
        }
        return "pembayaran/showAll";
    }

    @GetMapping("/detail")
    public String detailPembayaran(@RequestParam Long id, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("activePage", "pembayaran");
        try {
            model.addAttribute("pembayaran", pembayaranProcess.getPembayaranById(id));
            return "pembayaran/detail";
        } catch (ServiceException se) {
            redirectAttributes.addFlashAttribute("toastMessage", se.getMessage());
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pembayaran/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("toastMessage", "Data bukti pembayaran tidak ditemukan.");
            redirectAttributes.addFlashAttribute("toastType", "failed");
            return "redirect:/pembayaran/";
        }
    }

    private double sumByMethod(List<Pembayaran> list, String metode) {
        return list.stream()
                .filter(p -> metode == null || metode.equalsIgnoreCase(p.getMetodePembayaran()))
                .mapToDouble(p -> p.getTotalTagihan() != null ? p.getTotalTagihan() : 0.0)
                .sum();
    }

    private long countByMethod(List<Pembayaran> list, String metode) {
        return list.stream()
                .filter(p -> metode.equalsIgnoreCase(p.getMetodePembayaran()))
                .count();
    }

    private void populateEmpty(Model model) {
        model.addAttribute("pembayarans", Collections.emptyList());
        model.addAttribute("totalCount", 0);
        model.addAttribute("countTunai", 0L);
        model.addAttribute("countQris", 0L);
        model.addAttribute("countTransfer", 0L);
        model.addAttribute("totalSemua", 0.0);
        model.addAttribute("totalTunai", 0.0);
        model.addAttribute("totalQris", 0.0);
        model.addAttribute("totalTransfer", 0.0);
    }
}
