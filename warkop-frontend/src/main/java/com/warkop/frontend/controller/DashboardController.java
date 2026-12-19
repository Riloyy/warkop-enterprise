package com.warkop.frontend.controller;

import com.warkop.frontend.model.Karyawan;
import com.warkop.frontend.model.Menu;
import com.warkop.frontend.model.Pelanggan;
import com.warkop.frontend.model.Pembayaran;
import com.warkop.frontend.model.PesananDineIn;
import com.warkop.frontend.model.PesananTakeaway;
import com.warkop.frontend.process.KaryawanProcess;
import com.warkop.frontend.process.MenuProcess;
import com.warkop.frontend.process.PelangganProcess;
import com.warkop.frontend.process.PembayaranProcess;
import com.warkop.frontend.process.PesananDineInProcess;
import com.warkop.frontend.process.PesananTakeawayProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Controller
public class DashboardController {

    @Autowired
    private MenuProcess menuProcess;

    @Autowired
    private PelangganProcess pelangganProcess;

    @Autowired
    private KaryawanProcess karyawanProcess;

    @Autowired
    private PesananDineInProcess pesananDineInProcess;

    @Autowired
    private PesananTakeawayProcess pesananTakeawayProcess;

    @Autowired(required = false)
    private PembayaranProcess pembayaranProcess;

    @GetMapping("/")
    public String dashboard(Model model) {
        List<Menu> menus = Collections.emptyList();
        List<Pelanggan> pelanggans = Collections.emptyList();
        List<Karyawan> karyawans = Collections.emptyList();
        List<PesananDineIn> dineIns = Collections.emptyList();
        List<PesananTakeaway> takeaways = Collections.emptyList();
        List<Pembayaran> pembayarans = Collections.emptyList();
        boolean backendConnected = true;

        try {
            menus = menuProcess.getAllMenu();
            pelanggans = pelangganProcess.getAllPelanggan();
            karyawans = karyawanProcess.getAllKaryawan();
            dineIns = pesananDineInProcess.getAllPesananDineIn();
            takeaways = pesananTakeawayProcess.getAllPesananTakeaway();
            if (pembayaranProcess != null) {
                pembayarans = pembayaranProcess.getAllPembayaran();
            }
        } catch (Exception e) {
            backendConnected = false;
            model.addAttribute("backendError",
                    "Backend belum terhubung di http://localhost:8090. Jalankan server backend terlebih dahulu.");
        }

        double omzetDineIn = dineIns.stream()
                .mapToDouble(p -> p.getTotalHarga() != null ? p.getTotalHarga() : 0.0)
                .sum();
        double omzetTakeaway = takeaways.stream()
                .mapToDouble(p -> p.getTotalHarga() != null ? p.getTotalHarga() : 0.0)
                .sum();
        double totalOmzet = omzetDineIn + omzetTakeaway;
        int dineInPct = totalOmzet > 0 ? (int) Math.round((omzetDineIn / totalOmzet) * 100) : 50;
        int takeawayPct = totalOmzet > 0 ? (100 - dineInPct) : 50;

        long totalMember = pelanggans.stream().filter(Pelanggan::isMember).count();
        long totalNonMember = pelanggans.size() - totalMember;

        List<PesananDineIn> recentDineIn = dineIns.stream()
                .sorted(Comparator.comparing(PesananDineIn::getId, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(6)
                .toList();
        List<PesananTakeaway> recentTakeaway = takeaways.stream()
                .sorted(Comparator.comparing(PesananTakeaway::getId, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(6)
                .toList();

        double totalTerbayar = pembayarans.stream()
                .mapToDouble(p -> p.getTotalTagihan() != null ? p.getTotalTagihan() : 0.0)
                .sum();

        model.addAttribute("activePage", "dashboard");
        model.addAttribute("backendConnected", backendConnected);
        model.addAttribute("totalMenu", menus.size());
        model.addAttribute("totalPelanggan", pelanggans.size());
        model.addAttribute("totalPelangganMember", totalMember);
        model.addAttribute("totalPelangganNonMember", totalNonMember);
        model.addAttribute("totalKaryawan", karyawans.size());
        model.addAttribute("totalDineIn", dineIns.size());
        model.addAttribute("totalTakeaway", takeaways.size());
        model.addAttribute("totalPembayaran", pembayarans.size());
        model.addAttribute("totalTerbayar", totalTerbayar);
        model.addAttribute("omzetDineIn", omzetDineIn);
        model.addAttribute("omzetTakeaway", omzetTakeaway);
        model.addAttribute("totalOmzet", totalOmzet);
        model.addAttribute("dineInPct", dineInPct);
        model.addAttribute("takeawayPct", takeawayPct);
        model.addAttribute("recentDineIn", recentDineIn);
        model.addAttribute("recentTakeaway", recentTakeaway);
        return "dashboard";
    }

    @GetMapping({"/arc", "/arc/"})
    public String codeGraphVisualizer() {
        return "redirect:/arc/index.html";
    }
}
