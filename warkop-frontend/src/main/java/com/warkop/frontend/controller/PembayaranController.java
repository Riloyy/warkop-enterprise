package com.warkop.frontend.controller;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.Pembayaran;
import com.warkop.frontend.model.PembayaranSummary;
import com.warkop.frontend.process.PembayaranProcess;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/pembayaran")
public class PembayaranController {

    private final PembayaranProcess pembayaranProcess;

    public PembayaranController(PembayaranProcess pembayaranProcess) {
        this.pembayaranProcess = pembayaranProcess;
    }

    @GetMapping({"", "/"})
    public String getAllPembayaran(Model model,
                                   @RequestParam(required = false, defaultValue = "SEMUA") String metode) {
        String activeFilter = metode != null ? metode.trim().toUpperCase() : "SEMUA";
        if (!List.of("SEMUA", "TUNAI", "QRIS", "TRANSFER").contains(activeFilter)) {
            activeFilter = "SEMUA";
        }
        model.addAttribute("activePage", "pembayaran");
        model.addAttribute("activeFilter", activeFilter);

        try {
            List<Pembayaran> filtered = pembayaranProcess.getPembayaranByMetode(
                    "SEMUA".equals(activeFilter) ? null : activeFilter);
            PembayaranSummary summary = pembayaranProcess.getSummary();
            if (summary == null) {
                summary = new PembayaranSummary();
            }

            model.addAttribute("pembayarans", filtered != null ? filtered : Collections.emptyList());
            model.addAttribute("totalCount", summary.getTotalCount());
            model.addAttribute("countTunai", summary.getCountTunai());
            model.addAttribute("countQris", summary.getCountQris());
            model.addAttribute("countTransfer", summary.getCountTransfer());
            model.addAttribute("totalSemua", summary.getTotalSemua());
            model.addAttribute("totalTunai", summary.getTotalTunai());
            model.addAttribute("totalQris", summary.getTotalQris());
            model.addAttribute("totalTransfer", summary.getTotalTransfer());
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

    private void populateEmpty(Model model) {
        model.addAttribute("pembayarans", Collections.emptyList());
        model.addAttribute("totalCount", 0L);
        model.addAttribute("countTunai", 0L);
        model.addAttribute("countQris", 0L);
        model.addAttribute("countTransfer", 0L);
        model.addAttribute("totalSemua", BigDecimal.ZERO);
        model.addAttribute("totalTunai", BigDecimal.ZERO);
        model.addAttribute("totalQris", BigDecimal.ZERO);
        model.addAttribute("totalTransfer", BigDecimal.ZERO);
    }
}
