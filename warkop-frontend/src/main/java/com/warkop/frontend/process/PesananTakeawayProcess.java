package com.warkop.frontend.process;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.ApiResponse;
import com.warkop.frontend.model.PesananTakeaway;
import com.warkop.frontend.model.Status;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PesananTakeawayProcess extends BaseProcess {

    public List<PesananTakeaway> getAllPesananTakeaway() throws Exception {
        String url = backendUrl + "/pesanan-takeaway/getAll";
        HttpEntity<?> entity = new HttpEntity<>(jsonHeaders());
        try {
            ResponseEntity<ApiResponse<List<PesananTakeaway>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<ApiResponse<List<PesananTakeaway>>>() {
                    });
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return Collections.emptyList();
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }

    public PesananTakeaway getPesananTakeawayById(Long id) throws Exception {
        String url = backendUrl + "/pesanan-takeaway/getById/" + id;
        HttpEntity<?> entity = new HttpEntity<>(jsonHeaders());
        try {
            ResponseEntity<ApiResponse<PesananTakeaway>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<ApiResponse<PesananTakeaway>>() {
                    });
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            throw new ServiceException("Pesanan Takeaway tidak ditemukan");
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }

    public Status savePesananTakeaway(PesananTakeaway pesanan) throws Exception {
        String url = backendUrl + "/pesanan-takeaway/add";
        HttpEntity<PesananTakeaway> entity = new HttpEntity<>(pesanan, jsonHeaders());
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

    public Status updatePesananTakeaway(PesananTakeaway pesanan) throws Exception {
        String url = backendUrl + "/pesanan-takeaway/update/" + pesanan.getId();
        HttpEntity<PesananTakeaway> entity = new HttpEntity<>(pesanan, jsonHeaders());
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

    public Status bayarPesananTakeaway(Long id) throws Exception {
        return bayarPesananTakeaway(id, "QRIS", null);
    }

    public Status bayarPesananTakeaway(Long id, String metodePembayaran, Double uangBayar) throws Exception {
        String url = backendUrl + "/pesanan-takeaway/bayar/" + id;
        Map<String, Object> payload = new HashMap<>();
        payload.put("metodePembayaran", metodePembayaran != null && !metodePembayaran.isBlank() ? metodePembayaran : "QRIS");
        if (uangBayar != null) {
            payload.put("uangBayar", uangBayar);
        }
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, jsonHeaders());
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

    public Status deletePesananTakeawayById(Long id) throws Exception {
        String url = backendUrl + "/pesanan-takeaway/deleteById/" + id;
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
