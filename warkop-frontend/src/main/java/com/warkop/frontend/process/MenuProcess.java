package com.warkop.frontend.process;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.ApiResponse;
import com.warkop.frontend.model.Menu;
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
public class MenuProcess extends BaseProcess {

    public MenuProcess(RestClient restClient, ObjectMapper objectMapper) {
        super(restClient, objectMapper);
    }

    public List<Menu> getAllMenu() throws Exception {
        try {
            ApiResponse<PageResponse<Menu>> response = restClient.get()
                    .uri("/api/v1/menus?page=0&size=500")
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

    public Menu getMenuById(Long id) throws Exception {
        try {
            ApiResponse<Menu> response = restClient.get()
                    .uri("/api/v1/menus/{id}", id)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            if (response != null && response.getData() != null) {
                return response.getData();
            }
            throw new ServiceException("Menu tidak ditemukan");
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }

    public Status saveMenu(Menu menu) throws Exception {
        try {
            ApiResponse<Menu> response = restClient.post()
                    .uri("/api/v1/menus")
                    .body(toRequestPayload(menu))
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

    public Status updateMenu(Menu menu) throws Exception {
        try {
            ApiResponse<Menu> response = restClient.put()
                    .uri("/api/v1/menus/{id}", menu.getId())
                    .body(toRequestPayload(menu))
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

    public Status deleteMenuById(Long id) throws Exception {
        try {
            ApiResponse<Void> response = restClient.delete()
                    .uri("/api/v1/menus/{id}", id)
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

    private Map<String, Object> toRequestPayload(Menu menu) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("nama", menu.getNama());
        payload.put("kategori", menu.getKategori());
        payload.put("harga", menu.getHarga());
        payload.put("stok", menu.getStok());
        return payload;
    }
}
