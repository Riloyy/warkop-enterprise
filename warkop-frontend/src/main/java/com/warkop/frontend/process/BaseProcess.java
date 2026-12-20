package com.warkop.frontend.process;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.frontend.exception.ServiceException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

public abstract class BaseProcess {

    protected final RestClient restClient;
    protected final ObjectMapper objectMapper;

    protected BaseProcess(RestClient restClient, ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    protected ServiceException toServiceException(RestClientResponseException ex) {
        String body = ex.getResponseBodyAsString();
        if (body != null && !body.isBlank()) {
            try {
                JsonNode root = objectMapper.readTree(body);
                if (root.hasNonNull("detail") && !root.get("detail").asText().isBlank()) {
                    return new ServiceException(root.get("detail").asText());
                }
                if (root.hasNonNull("responseMessage") && !root.get("responseMessage").asText().isBlank()) {
                    return new ServiceException(root.get("responseMessage").asText());
                }
                if (root.has("status") && root.get("status").hasNonNull("responseMessage")) {
                    return new ServiceException(root.get("status").get("responseMessage").asText());
                }
            } catch (Exception ignored) {
                // fallback below
            }
        }
        return new ServiceException("Permintaan gagal (" + ex.getStatusCode().value() + ")");
    }

    protected ServiceException toConnectionException(ResourceAccessException ex) {
        return new ServiceException("Koneksi ke server backend gagal atau timeout. Pastikan layanan backend aktif.");
    }
}
