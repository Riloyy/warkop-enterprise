package com.warkop.frontend.process;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.ApiResponse;
import com.warkop.frontend.model.PageResponse;
import com.warkop.frontend.model.Pelanggan;
import com.warkop.frontend.model.Status;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PelangganProcess extends BaseProcess {

    public PelangganProcess(RestClient restClient, ObjectMapper objectMapper) {
        super(restClient, objectMapper);
    }

    public List<Pelanggan> getAllPelanggan() throws Exception {
        try {
            ApiResponse<PageResponse<Pelanggan>> response = restClient.get()
                    .uri("/api/v1/pelanggan?page=0&size=500")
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

    public List<Pelanggan> findByNama(String nama) throws Exception {
        try {
            ApiResponse<List<Pelanggan>> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/v1/pelanggan/search").queryParam("nama", nama).build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            if (response != null && response.getData() != null) {
                return response.getData();
            }
            return Collections.emptyList();
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }

    public Pelanggan getPelangganById(Long id) throws Exception {
        try {
            ApiResponse<Pelanggan> response = restClient.get()
                    .uri("/api/v1/pelanggan/{id}", id)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            if (response != null && response.getData() != null) {
                return response.getData();
            }
            throw new ServiceException("Pelanggan tidak ditemukan");
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }

    public Pelanggan createPelanggan(Pelanggan pelanggan) throws Exception {
        try {
            ApiResponse<Pelanggan> response = restClient.post()
                    .uri("/api/v1/pelanggan")
                    .body(toRequestPayload(pelanggan))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            return response != null ? response.getData() : null;
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }

    public Status savePelanggan(Pelanggan pelanggan) throws Exception {
        try {
            ApiResponse<Pelanggan> response = restClient.post()
                    .uri("/api/v1/pelanggan")
                    .body(toRequestPayload(pelanggan))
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

    public Status updatePelanggan(Pelanggan pelanggan) throws Exception {
        try {
            ApiResponse<Pelanggan> response = restClient.put()
                    .uri("/api/v1/pelanggan/{id}", pelanggan.getId())
                    .body(toRequestPayload(pelanggan))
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

    public Status deletePelangganById(Long id) throws Exception {
        try {
            ApiResponse<Void> response = restClient.delete()
                    .uri("/api/v1/pelanggan/{id}", id)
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

    private Map<String, Object> toRequestPayload(Pelanggan pelanggan) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("nama", pelanggan.getNama());
        payload.put("noHp", pelanggan.getNoHp());
        payload.put("alamat", pelanggan.getAlamat());
        payload.put("tanggalDaftar", pelanggan.getTanggalDaftar());
        payload.put("tipePelanggan", pelanggan.getTipePelanggan());
        return payload;
    }
}
