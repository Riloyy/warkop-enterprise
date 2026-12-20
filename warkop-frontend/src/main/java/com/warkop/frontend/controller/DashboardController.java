package com.warkop.frontend.controller;

import com.warkop.frontend.model.DashboardSummary;
import com.warkop.frontend.process.DashboardProcess;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardProcess dashboardProcess;
    private final String backendUrl;

    public DashboardController(DashboardProcess dashboardProcess,
                               @Value("${warkop.backend.url}") String backendUrl) {
        this.dashboardProcess = dashboardProcess;
        this.backendUrl = backendUrl;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        DashboardSummary summary = new DashboardSummary();
        boolean backendConnected = true;

        try {
            DashboardSummary fetched = dashboardProcess.getSummary();
            if (fetched != null) {
                summary = fetched;
            }
        } catch (Exception e) {
            backendConnected = false;
            model.addAttribute("backendError",
                    "Backend belum terhubung di " + backendUrl + ". Jalankan server backend terlebih dahulu.");
        }

        model.addAttribute("activePage", "dashboard");
        model.addAttribute("backendConnected", backendConnected);
        model.addAttribute("totalMenu", summary.getTotalMenu());
        model.addAttribute("totalPelanggan", summary.getTotalPelanggan());
        model.addAttribute("totalPelangganMember", summary.getTotalPelangganMember());
        model.addAttribute("totalPelangganNonMember", summary.getTotalPelangganNonMember());
        model.addAttribute("totalKaryawan", summary.getTotalKaryawan());
        model.addAttribute("totalDineIn", summary.getTotalDineIn());
        model.addAttribute("totalTakeaway", summary.getTotalTakeaway());
        model.addAttribute("totalPembayaran", summary.getTotalPembayaran());
        model.addAttribute("totalTerbayar", summary.getTotalTerbayar());
        model.addAttribute("omzetDineIn", summary.getOmzetDineIn());
        model.addAttribute("omzetTakeaway", summary.getOmzetTakeaway());
        model.addAttribute("totalOmzet", summary.getTotalOmzet());
        model.addAttribute("totalBelumLunas", summary.getTotalBelumLunas());
        model.addAttribute("countBelumLunas", summary.getCountBelumLunas());
        model.addAttribute("dineInPct", summary.getDineInPct());
        model.addAttribute("takeawayPct", summary.getTakeawayPct());
        model.addAttribute("recentDineIn", summary.getRecentDineIn());
        model.addAttribute("recentTakeaway", summary.getRecentTakeaway());
        return "dashboard";
    }
}
