package com.warkop.frontend.process;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.ApiResponse;
import com.warkop.frontend.model.Pembayaran;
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
public class PembayaranProcess extends BaseProcess {

    public List<Pembayaran> getAllPembayaran() throws Exception {
        String url = backendUrl + "/pembayaran/getAll";
        HttpEntity<?> entity = new HttpEntity<>(jsonHeaders());
        try {
            ResponseEntity<ApiResponse<List<Pembayaran>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<ApiResponse<List<Pembayaran>>>() {
                    });
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return Collections.emptyList();
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }

    public Pembayaran getPembayaranById(Long id) throws Exception {
        String url = backendUrl + "/pembayaran/getById/" + id;
        HttpEntity<?> entity = new HttpEntity<>(jsonHeaders());
        try {
            ResponseEntity<ApiResponse<Pembayaran>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<ApiResponse<Pembayaran>>() {
                    });
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            throw new ServiceException("Data pembayaran tidak ditemukan");
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }
}
