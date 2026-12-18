package com.warkop.frontend.process;

import com.warkop.frontend.exception.ServiceException;
import com.warkop.frontend.model.ApiResponse;
import com.warkop.frontend.model.Menu;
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
public class MenuProcess extends BaseProcess {

    public List<Menu> getAllMenu() throws Exception {
        String url = backendUrl + "/menu/getAll";
        HttpEntity<?> entity = new HttpEntity<>(jsonHeaders());
        try {
            ResponseEntity<ApiResponse<List<Menu>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<ApiResponse<List<Menu>>>() {
                    });
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return Collections.emptyList();
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }

    public Menu getMenuById(Long id) throws Exception {
        String url = backendUrl + "/menu/getById/" + id;
        HttpEntity<?> entity = new HttpEntity<>(jsonHeaders());
        try {
            ResponseEntity<ApiResponse<Menu>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<ApiResponse<Menu>>() {
                    });
            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            throw new ServiceException("Menu tidak ditemukan");
        } catch (HttpClientErrorException | HttpServerErrorException he) {
            throw toServiceException(he);
        }
    }

    public Status saveMenu(Menu menu) throws Exception {
        String url = backendUrl + "/menu/add";
        HttpEntity<Menu> entity = new HttpEntity<>(menu, jsonHeaders());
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

    public Status updateMenu(Menu menu) throws Exception {
        String url = backendUrl + "/menu/update/" + menu.getId();
        HttpEntity<Menu> entity = new HttpEntity<>(menu, jsonHeaders());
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

    public Status deleteMenuById(Long id) throws Exception {
        String url = backendUrl + "/menu/deleteById/" + id;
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
