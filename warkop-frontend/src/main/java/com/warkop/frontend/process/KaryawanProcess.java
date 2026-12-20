package com.warkop.frontend.process;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.ApiResponse;
import com.warkop.frontend.model.Karyawan;
import com.warkop.frontend.model.PageResponse;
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
public class KaryawanProcess extends BaseProcess {

    public KaryawanProcess(RestClient restClient, ObjectMapper objectMapper) {
        super(restClient, objectMapper);
    }

    public List<Karyawan> getAllKaryawan() throws Exception {
        try {
            ApiResponse<PageResponse<Karyawan>> response = restClient.get()
                    .uri("/api/v1/karyawan?page=0&size=500")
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

    public Karyawan getKaryawanById(Long id) throws Exception {
        try {
            ApiResponse<Karyawan> response = restClient.get()
                    .uri("/api/v1/karyawan/{id}", id)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            if (response != null && response.getData() != null) {
                return response.getData();
            }
            throw new ServiceException("Karyawan tidak ditemukan");
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }

    public Status saveKaryawan(Karyawan karyawan) throws Exception {
        try {
            ApiResponse<Karyawan> response = restClient.post()
                    .uri("/api/v1/karyawan")
                    .body(toRequestPayload(karyawan))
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

    public Status updateKaryawan(Karyawan karyawan) throws Exception {
        try {
            ApiResponse<Karyawan> response = restClient.put()
                    .uri("/api/v1/karyawan/{id}", karyawan.getId())
                    .body(toRequestPayload(karyawan))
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

    public Status deleteKaryawanById(Long id) throws Exception {
        try {
            ApiResponse<Void> response = restClient.delete()
                    .uri("/api/v1/karyawan/{id}", id)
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

    private Map<String, Object> toRequestPayload(Karyawan karyawan) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("nama", karyawan.getNama());
        payload.put("jabatan", karyawan.getJabatan());
        payload.put("noHp", karyawan.getNoHp());
        payload.put("gaji", karyawan.getGaji());
        return payload;
    }
}
