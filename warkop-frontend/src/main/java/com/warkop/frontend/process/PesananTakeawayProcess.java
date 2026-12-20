package com.warkop.frontend.process;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.ApiResponse;
import com.warkop.frontend.model.PageResponse;
import com.warkop.frontend.model.PesananTakeaway;
import com.warkop.frontend.model.PesananTakeawayDetail;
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
public class PesananTakeawayProcess extends BaseProcess {

    public PesananTakeawayProcess(RestClient restClient, ObjectMapper objectMapper) {
        super(restClient, objectMapper);
    }

    public List<PesananTakeaway> getAllPesananTakeaway() throws Exception {
        try {
            ApiResponse<PageResponse<PesananTakeaway>> response = restClient.get()
                    .uri("/api/v1/pesanan-takeaway?page=0&size=200")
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

    public PesananTakeaway getPesananTakeawayById(Long id) throws Exception {
        try {
            ApiResponse<PesananTakeaway> response = restClient.get()
                    .uri("/api/v1/pesanan-takeaway/{id}", id)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            if (response != null && response.getData() != null) {
                return response.getData();
            }
            throw new ServiceException("Pesanan Takeaway tidak ditemukan");
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }

    public Status savePesananTakeaway(PesananTakeaway pesanan) throws Exception {
        try {
            ApiResponse<PesananTakeaway> response = restClient.post()
                    .uri("/api/v1/pesanan-takeaway")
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

    public Status updatePesananTakeaway(PesananTakeaway pesanan) throws Exception {
        try {
            ApiResponse<PesananTakeaway> response = restClient.put()
                    .uri("/api/v1/pesanan-takeaway/{id}", pesanan.getId())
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

    public Status bayarPesananTakeaway(Long id) throws Exception {
        return bayarPesananTakeaway(id, "QRIS", null);
    }

    public Status bayarPesananTakeaway(Long id, String metodePembayaran, BigDecimal uangBayar) throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("metodePembayaran", metodePembayaran != null && !metodePembayaran.isBlank() ? metodePembayaran : "QRIS");
        if (uangBayar != null) {
            payload.put("uangBayar", uangBayar);
        }
        try {
            ApiResponse<PesananTakeaway> response = restClient.post()
                    .uri("/api/v1/pesanan-takeaway/{id}/pembayaran", id)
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

    public Status deletePesananTakeawayById(Long id) throws Exception {
        try {
            ApiResponse<Void> response = restClient.delete()
                    .uri("/api/v1/pesanan-takeaway/{id}", id)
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

    private Map<String, Object> toRequestPayload(PesananTakeaway pesanan) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("pelangganId", pesanan.getPelanggan() != null ? pesanan.getPelanggan().getId() : null);
        payload.put("karyawanId", pesanan.getKaryawan() != null ? pesanan.getKaryawan().getId() : null);
        payload.put("metodeAmbil", pesanan.getMetodeAmbil());
        payload.put("catatan", pesanan.getCatatan());
        payload.put("statusPembayaran", pesanan.getStatusPembayaran());
        payload.put("metodePembayaran", pesanan.getMetodePembayaran());
        payload.put("uangBayar", pesanan.getUangBayar());

        List<Map<String, Object>> details = new ArrayList<>();
        if (pesanan.getDetails() != null && !pesanan.getDetails().isEmpty()) {
            for (PesananTakeawayDetail d : pesanan.getDetails()) {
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
