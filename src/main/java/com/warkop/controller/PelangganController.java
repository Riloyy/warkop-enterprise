package com.warkop.controller;

import com.warkop.dto.PageResponse;
import com.warkop.dto.PelangganRequest;
import com.warkop.dto.PelangganResponse;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.enums.TipePelanggan;
import com.warkop.model.ApiResponse;
import com.warkop.service.PelangganService;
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

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pelanggan")
public class PelangganController {

    private final PelangganService pelangganService;

    public PelangganController(PelangganService pelangganService) {
        this.pelangganService = pelangganService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PelangganResponse>>> getPelanggan(
            @RequestParam(required = false) String tipe,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        TipePelanggan filterTipe = (tipe != null && !tipe.isBlank())
                ? TipePelanggan.fromString(tipe, null)
                : null;
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 500),
                Sort.by(Sort.Direction.ASC, "id"));
        Page<PelangganResponse> result = pelangganService.getPelangganPage(filterTipe, pageable)
                .map(PelangganResponse::from);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<PelangganResponse>>> searchByNama(@RequestParam String nama) {
        List<PelangganResponse> result = pelangganService.findByNama(nama).stream()
                .map(PelangganResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PelangganResponse>> getPelangganById(@PathVariable Long id) throws ServiceException {
        Pelanggan pelanggan = pelangganService.getPelangganById(id);
        return ResponseEntity.ok(ApiResponse.ok(PelangganResponse.from(pelanggan)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PelangganResponse>> createPelanggan(
            @Valid @RequestBody PelangganRequest request) throws ServiceException {
        Pelanggan saved = pelangganService.savePelanggan(toEntity(request));
        PelangganResponse response = PelangganResponse.from(saved);
        URI location = saved != null && saved.getId() != null
                ? URI.create("/api/v1/pelanggan/" + saved.getId())
                : URI.create("/api/v1/pelanggan");
        return ResponseEntity.created(location).body(ApiResponse.created(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PelangganResponse>> updatePelanggan(
            @PathVariable Long id,
            @Valid @RequestBody PelangganRequest request) throws ServiceException {
        Pelanggan updated = pelangganService.updatePelanggan(id, toEntity(request));
        return ResponseEntity.ok(ApiResponse.ok("Pelanggan berhasil diperbarui", PelangganResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePelangganById(@PathVariable Long id) throws ServiceException {
        pelangganService.deletePelangganById(id);
        return ResponseEntity.ok(ApiResponse.message(HttpStatus.OK, "Pelanggan berhasil dihapus"));
    }

    private Pelanggan toEntity(PelangganRequest request) {
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setNama(request.nama().trim());
        pelanggan.setNoHp(request.noHp());
        pelanggan.setAlamat(request.alamat());
        pelanggan.setTanggalDaftar(request.tanggalDaftar());
        if (request.tipePelanggan() != null && !request.tipePelanggan().isBlank()) {
            pelanggan.setTipePelanggan(TipePelanggan.fromString(request.tipePelanggan(), TipePelanggan.MEMBER));
        } else {
            pelanggan.setTipePelanggan(null);
        }
        return pelanggan;
    }
}
