package com.warkop.controller;

import com.warkop.dto.OrderItemRequest;
import com.warkop.dto.PageResponse;
import com.warkop.dto.PesananTakeawayRequest;
import com.warkop.dto.PesananTakeawayResponse;
import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.PesananTakeaway;
import com.warkop.entity.PesananTakeawayDetail;
import com.warkop.entity.enums.StatusPembayaran;
import com.warkop.model.ApiResponse;
import com.warkop.model.PaymentRequest;
import com.warkop.service.PesananTakeawayService;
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
@RequestMapping("/api/v1/pesanan-takeaway")
public class PesananTakeawayController {

    private final PesananTakeawayService pesananTakeawayService;

    public PesananTakeawayController(PesananTakeawayService pesananTakeawayService) {
        this.pesananTakeawayService = pesananTakeawayService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PesananTakeawayResponse>>> getPesananTakeaway(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 500),
                Sort.by(Sort.Direction.DESC, "id"));
        Page<PesananTakeawayResponse> result = pesananTakeawayService.getPesananTakeawayPage(pageable)
                .map(PesananTakeawayResponse::from);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PesananTakeawayResponse>> getPesananTakeawayById(@PathVariable Long id) throws ServiceException {
        PesananTakeaway pesanan = pesananTakeawayService.getPesananTakeawayById(id);
        return ResponseEntity.ok(ApiResponse.ok(PesananTakeawayResponse.from(pesanan)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PesananTakeawayResponse>> createPesananTakeaway(
            @Valid @RequestBody PesananTakeawayRequest request) throws ServiceException {
        PesananTakeaway saved = pesananTakeawayService.savePesananTakeaway(toEntity(request));
        PesananTakeawayResponse response = PesananTakeawayResponse.from(saved);
        URI location = saved != null && saved.getId() != null
                ? URI.create("/api/v1/pesanan-takeaway/" + saved.getId())
                : URI.create("/api/v1/pesanan-takeaway");
        return ResponseEntity.created(location).body(ApiResponse.created(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PesananTakeawayResponse>> updatePesananTakeaway(
            @PathVariable Long id,
            @Valid @RequestBody PesananTakeawayRequest request) throws ServiceException {
        PesananTakeaway updated = pesananTakeawayService.updatePesananTakeaway(id, toEntity(request));
        return ResponseEntity.ok(ApiResponse.ok("Pesanan Takeaway berhasil diperbarui", PesananTakeawayResponse.from(updated)));
    }

    @PostMapping("/{id}/pembayaran")
    public ResponseEntity<ApiResponse<PesananTakeawayResponse>> bayarPesananTakeaway(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) PaymentRequest paymentRequest) throws ServiceException {
        PesananTakeaway updated = (paymentRequest == null)
                ? pesananTakeawayService.bayarPesananTakeaway(id)
                : pesananTakeawayService.bayarPesananTakeaway(
                        id, paymentRequest.getMetodePembayaran(), paymentRequest.getUangBayar());
        String metodeLabel = updated.getMetodePembayaran() != null ? " via " + updated.getMetodePembayaran().name() : "";
        String message = "Pembayaran pesanan " + updated.getNomorPesanan() + metodeLabel + " berhasil dikonfirmasi Lunas";
        return ResponseEntity.ok(ApiResponse.ok(message, PesananTakeawayResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePesananTakeawayById(@PathVariable Long id) throws ServiceException {
        pesananTakeawayService.deletePesananTakeawayById(id);
        return ResponseEntity.ok(ApiResponse.message(HttpStatus.OK, "Pesanan Takeaway berhasil dihapus"));
    }

    private PesananTakeaway toEntity(PesananTakeawayRequest request) throws ServiceException {
        PesananTakeaway entity = new PesananTakeaway();
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setId(request.pelangganId());
        entity.setPelanggan(pelanggan);

        Karyawan karyawan = new Karyawan();
        karyawan.setId(request.karyawanId());
        entity.setKaryawan(karyawan);

        entity.setMetodeAmbil(request.metodeAmbil().trim());
        entity.setCatatan(request.catatan());

        StatusPembayaran status = StatusPembayaran.fromString(request.statusPembayaran(), StatusPembayaran.BELUM_LUNAS);
        entity.setStatusPembayaran(status);
        if (StatusPembayaran.LUNAS.equals(status)) {
            entity.setMetodePembayaran(pesananTakeawayService.resolveMetodePembayaran(request.metodePembayaran()));
            entity.setUangBayar(request.uangBayar());
        }

        List<PesananTakeawayDetail> details = new ArrayList<>();
        for (OrderItemRequest item : request.details()) {
            Menu m = new Menu();
            m.setId(item.menuId());
            details.add(new PesananTakeawayDetail(entity, m, item.jumlah(), BigDecimal.ZERO));
        }
        entity.setDetails(details);
        return entity;
    }
}
