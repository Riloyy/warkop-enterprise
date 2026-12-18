package com.warkop.frontend.process;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.ApiResponse;
import com.warkop.frontend.model.Karyawan;
import com.warkop.frontend.model.Status;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import java.util.Collections;
import java.util.List;

@Service
public class KaryawanProcess extends BaseProcess {

    public List<Karyawan> getAllKaryawan() throws Exception {
        String url = backendUrl + "/karyawan/getAll";
        HttpEntity<?> entity = new HttpEntity<>(jsonHeaders());
        try {
            ResponseEntity<ApiResponse<List<Karyawan>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<ApiResponse<List<Karyawan>>>() {
                    });
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return Collections.emptyList();
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }

    public Karyawan getKaryawanById(Long id) throws Exception {
        String url = backendUrl + "/karyawan/getById/" + id;
        HttpEntity<?> entity = new HttpEntity<>(jsonHeaders());
        try {
            ResponseEntity<ApiResponse<Karyawan>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<ApiResponse<Karyawan>>() {
                    });
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            throw new ServiceException("Karyawan tidak ditemukan");
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }

    public Status saveKaryawan(Karyawan karyawan) throws Exception {
        String url = backendUrl + "/karyawan/add";
        HttpEntity<Karyawan> entity = new HttpEntity<>(karyawan, jsonHeaders());
        try {
            ResponseEntity<Status> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    Status.class);
            return response.getBody();
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }

    public Status updateKaryawan(Karyawan karyawan) throws Exception {
        String url = backendUrl + "/karyawan/update/" + karyawan.getId();
        HttpEntity<Karyawan> entity = new HttpEntity<>(karyawan, jsonHeaders());
        try {
            ResponseEntity<Status> response = restTemplate.exchange(
                    url,
                    HttpMethod.PUT,
                    entity,
                    Status.class);
            return response.getBody();
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }

    public Status deleteKaryawanById(Long id) throws Exception {
        String url = backendUrl + "/karyawan/deleteById/" + id;
        HttpEntity<?> entity = new HttpEntity<>(jsonHeaders());
        try {
            ResponseEntity<Status> response = restTemplate.exchange(
                    url,
                    HttpMethod.DELETE,
                    entity,
                    Status.class);
            return response.getBody();
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }
}
