package com.warkop.frontend.process;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.frontend.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

public abstract class BaseProcess {

    @Autowired
    protected RestTemplate restTemplate;

    @Value("${warkop.backend.url}")
    protected String backendUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    protected HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    protected ServiceException toServiceException(HttpStatusCodeException he) {
        String body = he.getResponseBodyAsString();
        if (body != null && !body.isBlank()) {
            try {
                JsonNode root = objectMapper.readTree(body);
                if (root.hasNonNull("responseMessage")) {
                    return new ServiceException(root.get("responseMessage").asText());
                }
                if (root.has("status") && root.get("status").hasNonNull("responseMessage")) {
                    return new ServiceException(root.get("status").get("responseMessage").asText());
                }
            } catch (Exception ignored) {
                // fallback below
            }
        }
        return new ServiceException("Permintaan gagal: " + he.getStatusCode());
    }
}
