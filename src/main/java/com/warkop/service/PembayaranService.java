package com.warkop.service;

import com.warkop.entity.Pembayaran;
import com.warkop.repository.PembayaranRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

@Service
public class PembayaranService {

    public static final String STATUS_BERHASIL = "BERHASIL";
    public static final String JENIS_DINE_IN = "DINE_IN";
    public static final String JENIS_TAKEAWAY = "TAKEAWAY";

    @Autowired
    private PembayaranRepository pembayaranRepository;

    public List<Pembayaran> getAllPembayaran() {
        List<Pembayaran> list = new ArrayList<>(pembayaranRepository.findAll());
        list.sort(Comparator.comparing(Pembayaran::getId, Comparator.nullsLast(Comparator.reverseOrder())));
        return list;
    }

    public Pembayaran getPembayaranById(Long id) throws ServiceException {
        return pembayaranRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Pembayaran dengan id " + id + " tidak ditemukan"));
    }

    public List<Pembayaran> getPembayaranByPesanan(String jenisPesanan, Long pesananId) {
        if (jenisPesanan == null || pesananId == null) {
            return List.of();
        }
        return pembayaranRepository.findByJenisPesananAndPesananId(jenisPesanan.trim().toUpperCase(), pesananId);
    }

    @Transactional(rollbackFor = ServiceException.class)
    public Pembayaran catatPembayaranPesanan(
            String jenisPesanan,
            Long pesananId,
            String nomorPesanan,
            String namaPelanggan,
            String namaKasir,
            String metodePembayaran,
            Double totalTagihan,
            Double uangBayar,
            Double kembalian,
            String keterangan) {
        LocalDateTime now = LocalDateTime.now();
        String datePart = now.format(DateTimeFormatter.ofPattern("ddMMyyyy"));
        int randomNum = 1000 + new Random().nextInt(9000);

        Pembayaran p = new Pembayaran();
        p.setKodePembayaran("PAY-" + datePart + "-" + randomNum);
        p.setJenisPesanan(jenisPesanan);
        p.setPesananId(pesananId);
        p.setNomorPesanan(nomorPesanan != null ? nomorPesanan : "-");
        p.setNamaPelanggan(namaPelanggan != null ? namaPelanggan : "-");
        p.setNamaKasir(namaKasir != null ? namaKasir : "-");
        p.setMetodePembayaran(metodePembayaran != null && !metodePembayaran.isBlank() ? metodePembayaran : "QRIS");
        double total = totalTagihan != null ? totalTagihan : 0.0;
        p.setTotalTagihan(total);
        p.setUangBayar(uangBayar != null ? uangBayar : total);
        p.setKembalian(kembalian != null ? kembalian : 0.0);
        p.setStatus(STATUS_BERHASIL);
        p.setWaktuBayar(now);
        p.setKeterangan(keterangan);
        return pembayaranRepository.save(p);
    }
}
