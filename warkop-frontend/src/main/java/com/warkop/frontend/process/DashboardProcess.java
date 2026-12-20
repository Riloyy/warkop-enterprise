package com.warkop.frontend.process;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.frontend.model.ApiResponse;
import com.warkop.frontend.model.DashboardSummary;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class DashboardProcess extends BaseProcess {

    public DashboardProcess(RestClient restClient, ObjectMapper objectMapper) {
        super(restClient, objectMapper);
    }

    public DashboardSummary getSummary() throws Exception {
        try {
            ApiResponse<DashboardSummary> response = restClient.get()
                    .uri("/api/v1/dashboard/summary")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            if (response != null && response.getData() != null) {
                return response.getData();
            }
            return new DashboardSummary();
        } catch (RestClientResponseException ex) {
            throw toServiceException(ex);
        } catch (ResourceAccessException ex) {
            throw toConnectionException(ex);
        }
    }
}
