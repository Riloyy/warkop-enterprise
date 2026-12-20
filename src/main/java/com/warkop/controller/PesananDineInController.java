package com.warkop.controller;

import com.warkop.dto.OrderItemRequest;
import com.warkop.dto.PageResponse;
import com.warkop.dto.PesananDineInRequest;
import com.warkop.dto.PesananDineInResponse;
import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.PesananDineIn;
import com.warkop.entity.PesananDineInDetail;
import com.warkop.entity.enums.StatusPembayaran;
import com.warkop.model.ApiResponse;
import com.warkop.model.PaymentRequest;
import com.warkop.service.PesananDineInService;
import com.warkop.service.ServiceException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pesanan-dine-in")
public class PesananDineInController {

    private final PesananDineInService pesananDineInService;

    public PesananDineInController(PesananDineInService pesananDineInService) {
        this.pesananDineInService = pesananDineInService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PesananDineInResponse>>> getPesananDineIn(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 500),
                Sort.by(Sort.Direction.DESC, "id"));
        Page<PesananDineInResponse> result = pesananDineInService.getPesananDineInPage(pageable)
                .map(PesananDineInResponse::from);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PesananDineInResponse>> getPesananDineInById(@PathVariable Long id) throws ServiceException {
        PesananDineIn pesanan = pesananDineInService.getPesananDineInById(id);
        return ResponseEntity.ok(ApiResponse.ok(PesananDineInResponse.from(pesanan)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PesananDineInResponse>> createPesananDineIn(
            @Valid @RequestBody PesananDineInRequest request) throws ServiceException {
        PesananDineIn saved = pesananDineInService.savePesananDineIn(toEntity(request));
        PesananDineInResponse response = PesananDineInResponse.from(saved);
        URI location = saved != null && saved.getId() != null
                ? URI.create("/api/v1/pesanan-dine-in/" + saved.getId())
                : URI.create("/api/v1/pesanan-dine-in");
        return ResponseEntity.created(location).body(ApiResponse.created(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PesananDineInResponse>> updatePesananDineIn(
            @PathVariable Long id,
            @Valid @RequestBody PesananDineInRequest request) throws ServiceException {
        PesananDineIn updated = pesananDineInService.updatePesananDineIn(id, toEntity(request));
        return ResponseEntity.ok(ApiResponse.ok("Pesanan Dine-In berhasil diperbarui", PesananDineInResponse.from(updated)));
    }

    @PostMapping("/{id}/pembayaran")
    public ResponseEntity<ApiResponse<PesananDineInResponse>> bayarPesananDineIn(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) PaymentRequest paymentRequest) throws ServiceException {
        PesananDineIn updated = (paymentRequest == null)
                ? pesananDineInService.bayarPesananDineIn(id)
                : pesananDineInService.bayarPesananDineIn(
                        id, paymentRequest.getMetodePembayaran(), paymentRequest.getUangBayar());
        String metodeLabel = updated.getMetodePembayaran() != null ? " via " + updated.getMetodePembayaran().name() : "";
        String message = "Pembayaran pesanan " + updated.getNomorPesanan() + metodeLabel + " berhasil dikonfirmasi Lunas";
        return ResponseEntity.ok(ApiResponse.ok(message, PesananDineInResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePesananDineInById(@PathVariable Long id) throws ServiceException {
        pesananDineInService.deletePesananDineInById(id);
        return ResponseEntity.ok(ApiResponse.message(HttpStatus.OK, "Pesanan Dine-In berhasil dihapus"));
    }

    private PesananDineIn toEntity(PesananDineInRequest request) throws ServiceException {
        PesananDineIn entity = new PesananDineIn();
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setId(request.pelangganId());
        entity.setPelanggan(pelanggan);

        Karyawan karyawan = new Karyawan();
        karyawan.setId(request.karyawanId());
        entity.setKaryawan(karyawan);

        entity.setNomorMeja(request.nomorMeja().trim());
        entity.setCatatan(request.catatan());

        StatusPembayaran status = StatusPembayaran.fromString(request.statusPembayaran(), StatusPembayaran.BELUM_LUNAS);
        entity.setStatusPembayaran(status);
        if (StatusPembayaran.LUNAS.equals(status)) {
            entity.setMetodePembayaran(pesananDineInService.resolveMetodePembayaran(request.metodePembayaran()));
            entity.setUangBayar(request.uangBayar());
        }

        List<PesananDineInDetail> details = new ArrayList<>();
        for (OrderItemRequest item : request.details()) {
            Menu m = new Menu();
            m.setId(item.menuId());
            details.add(new PesananDineInDetail(entity, m, item.jumlah(), BigDecimal.ZERO));
        }
        entity.setDetails(details);
        return entity;
    }
}
