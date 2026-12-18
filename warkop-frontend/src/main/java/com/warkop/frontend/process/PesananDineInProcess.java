package com.warkop.frontend.process;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.ApiResponse;
import com.warkop.frontend.model.PesananDineIn;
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
public class PesananDineInProcess extends BaseProcess {

    public List<PesananDineIn> getAllPesananDineIn() throws Exception {
        String url = backendUrl + "/pesanan-dine-in/getAll";
        HttpEntity<?> entity = new HttpEntity<>(jsonHeaders());
        try {
            ResponseEntity<ApiResponse<List<PesananDineIn>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<ApiResponse<List<PesananDineIn>>>() {
                    });
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return Collections.emptyList();
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }

    public PesananDineIn getPesananDineInById(Long id) throws Exception {
        String url = backendUrl + "/pesanan-dine-in/getById/" + id;
        HttpEntity<?> entity = new HttpEntity<>(jsonHeaders());
        try {
            ResponseEntity<ApiResponse<PesananDineIn>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<ApiResponse<PesananDineIn>>() {
                    });
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            throw new ServiceException("Pesanan Dine-In tidak ditemukan");
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }

    public PesananDineIn savePesananDineIn(PesananDineIn pesanan) throws Exception {
        String url = backendUrl + "/pesanan-dine-in/add";
        HttpEntity<PesananDineIn> entity = new HttpEntity<>(pesanan, jsonHeaders());
        try {
            ResponseEntity<ApiResponse<PesananDineIn>> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<ApiResponse<PesananDineIn>>() {
                    });
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            throw new ServiceException("Pesanan tidak berhasil disimpan di backend");
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }

    public Status updatePesananDineIn(PesananDineIn pesanan) throws Exception {
        String url = backendUrl + "/pesanan-dine-in/update/" + pesanan.getId();
        HttpEntity<PesananDineIn> entity = new HttpEntity<>(pesanan, jsonHeaders());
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

    public Status bayarPesananDineIn(Long id) throws Exception {
        String url = backendUrl + "/pesanan-dine-in/bayar/" + id;
        HttpEntity<?> entity = new HttpEntity<>(jsonHeaders());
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

    public Status deletePesananDineInById(Long id) throws Exception {
        String url = backendUrl + "/pesanan-dine-in/deleteById/" + id;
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
