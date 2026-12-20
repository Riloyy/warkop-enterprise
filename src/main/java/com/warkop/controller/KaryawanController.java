package com.warkop.controller;

import com.warkop.dto.KaryawanRequest;
import com.warkop.dto.KaryawanResponse;
import com.warkop.dto.PageResponse;
import com.warkop.entity.Karyawan;
import com.warkop.model.ApiResponse;
import com.warkop.service.KaryawanService;
import com.warkop.service.ServiceException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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

@RestController
@RequestMapping("/api/v1/karyawan")
public class KaryawanController {

    private final KaryawanService karyawanService;

    public KaryawanController(KaryawanService karyawanService) {
        this.karyawanService = karyawanService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<KaryawanResponse>>> getKaryawan(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            Authentication authentication) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 500),
                Sort.by(Sort.Direction.ASC, "id"));
        boolean isAdmin = authentication == null || authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        Page<KaryawanResponse> result = karyawanService.getKaryawanPage(pageable)
                .map(k -> isAdmin
                        ? KaryawanResponse.from(k)
                        : new KaryawanResponse(k.getId(), k.getNama(), k.getJabatan(), null, null));
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<KaryawanResponse>> getKaryawanById(@PathVariable Long id) throws ServiceException {
        Karyawan karyawan = karyawanService.getKaryawanById(id);
        return ResponseEntity.ok(ApiResponse.ok(KaryawanResponse.from(karyawan)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<KaryawanResponse>> createKaryawan(
            @Valid @RequestBody KaryawanRequest request) throws ServiceException {
        Karyawan saved = karyawanService.saveKaryawan(toEntity(request));
        KaryawanResponse response = KaryawanResponse.from(saved);
        URI location = saved != null && saved.getId() != null
                ? URI.create("/api/v1/karyawan/" + saved.getId())
                : URI.create("/api/v1/karyawan");
        return ResponseEntity.created(location).body(ApiResponse.created(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<KaryawanResponse>> updateKaryawan(
            @PathVariable Long id,
            @Valid @RequestBody KaryawanRequest request) throws ServiceException {
        Karyawan updated = karyawanService.updateKaryawan(id, toEntity(request));
        return ResponseEntity.ok(ApiResponse.ok("Karyawan berhasil diperbarui", KaryawanResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteKaryawanById(@PathVariable Long id) throws ServiceException {
        karyawanService.deleteKaryawanById(id);
        return ResponseEntity.ok(ApiResponse.message(HttpStatus.OK, "Karyawan berhasil dihapus"));
    }

    private Karyawan toEntity(KaryawanRequest request) {
        Karyawan karyawan = new Karyawan();
        karyawan.setNama(request.nama().trim());
        karyawan.setJabatan(request.jabatan());
        karyawan.setNoHp(request.noHp().trim());
        karyawan.setGaji(request.gaji());
        return karyawan;
    }
}
