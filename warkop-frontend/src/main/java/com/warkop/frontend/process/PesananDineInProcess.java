package com.warkop.frontend.process;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.ApiResponse;
import com.warkop.frontend.model.PageResponse;
import com.warkop.frontend.model.PesananDineIn;
import com.warkop.frontend.model.PesananDineInDetail;
import com.warkop.frontend.model.Status;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PesananDineInProcess extends BaseProcess {

    public PesananDineInProcess(RestClient restClient, ObjectMapper objectMapper) {
        super(restClient, objectMapper);
    }

    public List<PesananDineIn> getAllPesananDineIn() throws Exception {
        try {
            ApiResponse<PageResponse<PesananDineIn>> response = restClient.get()
                    .uri("/api/v1/pesanan-dine-in?page=0&size=200")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            if (response != null && response.getData() != null) {
                return response.getData().getContent();
            }
            return Collections.emptyList();
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }

    public PesananDineIn getPesananDineInById(Long id) throws Exception {
        try {
            ApiResponse<PesananDineIn> response = restClient.get()
                    .uri("/api/v1/pesanan-dine-in/{id}", id)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            if (response != null && response.getData() != null) {
                return response.getData();
            }
            throw new ServiceException("Pesanan Dine-In tidak ditemukan");
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }

    public Status savePesananDineIn(PesananDineIn pesanan) throws Exception {
        try {
            ApiResponse<PesananDineIn> response = restClient.post()
                    .uri("/api/v1/pesanan-dine-in")
                    .body(toRequestPayload(pesanan))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            return response != null ? response.getStatus() : null;
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }

    public Status updatePesananDineIn(PesananDineIn pesanan) throws Exception {
        try {
            ApiResponse<PesananDineIn> response = restClient.put()
                    .uri("/api/v1/pesanan-dine-in/{id}", pesanan.getId())
                    .body(toRequestPayload(pesanan))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            return response != null ? response.getStatus() : null;
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }

    public Status bayarPesananDineIn(Long id) throws Exception {
        return bayarPesananDineIn(id, "QRIS", null);
    }

    public Status bayarPesananDineIn(Long id, String metodePembayaran, BigDecimal uangBayar) throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("metodePembayaran", metodePembayaran != null && !metodePembayaran.isBlank() ? metodePembayaran : "QRIS");
        if (uangBayar != null) {
            payload.put("uangBayar", uangBayar);
        }
        try {
            ApiResponse<PesananDineIn> response = restClient.post()
                    .uri("/api/v1/pesanan-dine-in/{id}/pembayaran", id)
                    .body(payload)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            return response != null ? response.getStatus() : null;
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }

    public Status deletePesananDineInById(Long id) throws Exception {
        try {
            ApiResponse<Void> response = restClient.delete()
                    .uri("/api/v1/pesanan-dine-in/{id}", id)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            return response != null ? response.getStatus() : null;
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }

    private Map<String, Object> toRequestPayload(PesananDineIn pesanan) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("pelangganId", pesanan.getPelanggan() != null ? pesanan.getPelanggan().getId() : null);
        payload.put("karyawanId", pesanan.getKaryawan() != null ? pesanan.getKaryawan().getId() : null);
        payload.put("nomorMeja", pesanan.getNomorMeja());
        payload.put("catatan", pesanan.getCatatan());
        payload.put("statusPembayaran", pesanan.getStatusPembayaran());
        payload.put("metodePembayaran", pesanan.getMetodePembayaran());
        payload.put("uangBayar", pesanan.getUangBayar());

        List<Map<String, Object>> details = new ArrayList<>();
        if (pesanan.getDetails() != null && !pesanan.getDetails().isEmpty()) {
            for (PesananDineInDetail d : pesanan.getDetails()) {
                if (d.getMenu() != null && d.getMenu().getId() != null && d.getJumlah() != null && d.getJumlah() > 0) {
                    details.add(Map.of("menuId", d.getMenu().getId(), "jumlah", d.getJumlah()));
                }
            }
        } else if (pesanan.getMenu() != null && pesanan.getMenu().getId() != null
                && pesanan.getJumlah() != null && pesanan.getJumlah() > 0) {
            details.add(Map.of("menuId", pesanan.getMenu().getId(), "jumlah", pesanan.getJumlah()));
        }
        payload.put("details", details);
        return payload;
    }
}
