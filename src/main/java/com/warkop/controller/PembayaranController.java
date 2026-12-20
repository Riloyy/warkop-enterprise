package com.warkop.controller;

import com.warkop.dto.PageResponse;
import com.warkop.dto.PembayaranResponse;
import com.warkop.dto.PembayaranSummaryResponse;
import com.warkop.entity.enums.MetodePembayaran;
import com.warkop.model.ApiResponse;
import com.warkop.service.PembayaranService;
import com.warkop.service.ServiceException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pembayaran")
public class PembayaranController {

    private final PembayaranService pembayaranService;

    public PembayaranController(PembayaranService pembayaranService) {
        this.pembayaranService = pembayaranService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PembayaranResponse>>> getPembayaran(
            @RequestParam(required = false) String metode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        MetodePembayaran filterMetode = MetodePembayaran.fromStringOrNull(metode);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 500),
                Sort.by(Sort.Direction.DESC, "id"));
        Page<PembayaranResponse> result = pembayaranService.getPembayaranPage(filterMetode, pageable)
                .map(PembayaranResponse::from);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<PembayaranSummaryResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.ok(pembayaranService.getSummary()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PembayaranResponse>> getPembayaranById(@PathVariable Long id) throws ServiceException {
        return ResponseEntity.ok(ApiResponse.ok(PembayaranResponse.from(pembayaranService.getPembayaranById(id))));
    }

    @GetMapping("/by-pesanan")
    public ResponseEntity<ApiResponse<List<PembayaranResponse>>> getPembayaranByPesanan(
            @RequestParam String jenis,
            @RequestParam Long pesananId) {
        List<PembayaranResponse> result = pembayaranService.getPembayaranByPesanan(jenis, pesananId).stream()
                .map(PembayaranResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
