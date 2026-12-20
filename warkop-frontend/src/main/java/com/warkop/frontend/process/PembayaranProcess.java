package com.warkop.frontend.process;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.ApiResponse;
import com.warkop.frontend.model.PageResponse;
import com.warkop.frontend.model.Pembayaran;
import com.warkop.frontend.model.PembayaranSummary;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Collections;
import java.util.List;

@Service
public class PembayaranProcess extends BaseProcess {

    public PembayaranProcess(RestClient restClient, ObjectMapper objectMapper) {
        super(restClient, objectMapper);
    }

    public List<Pembayaran> getAllPembayaran() throws Exception {
        return getPembayaranByMetode(null);
    }

    public List<Pembayaran> getPembayaranByMetode(String metode) throws Exception {
        try {
            ApiResponse<PageResponse<Pembayaran>> response = restClient.get()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder.path("/api/v1/pembayaran")
                                .queryParam("page", 0)
                                .queryParam("size", 200);
                        if (metode != null && !metode.isBlank() && !"SEMUA".equalsIgnoreCase(metode)) {
                            builder.queryParam("metode", metode.trim().toUpperCase());
                        }
                        return builder.build();
                    })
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

    public PembayaranSummary getSummary() throws Exception {
        try {
            ApiResponse<PembayaranSummary> response = restClient.get()
                    .uri("/api/v1/pembayaran/summary")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            if (response != null && response.getData() != null) {
                return response.getData();
            }
            return new PembayaranSummary();
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }

    public Pembayaran getPembayaranById(Long id) throws Exception {
        try {
            ApiResponse<Pembayaran> response = restClient.get()
                    .uri("/api/v1/pembayaran/{id}", id)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            if (response != null && response.getData() != null) {
                return response.getData();
            }
            throw new ServiceException("Data pembayaran tidak ditemukan");
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }
}
