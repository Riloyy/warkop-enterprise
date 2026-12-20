package com.warkop.frontend;

import com.warkop.frontend.security.WarkopUserPrincipal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@SpringBootApplication
public class WarkopFrontendApplication {

    public static void main(String[] args) {
        SpringApplication.run(WarkopFrontendApplication.class, args);
    }

    @Bean
    public RestClient backendRestClient(
            @Value("${warkop.backend.url}") String backendUrl,
            @Value("${warkop.backend.connect-timeout-ms:3000}") long connectTimeoutMs,
            @Value("${warkop.backend.read-timeout-ms:10000}") long readTimeoutMs) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(connectTimeoutMs))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        return RestClient.builder()
                .baseUrl(backendUrl)
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .requestInterceptor((request, body, execution) -> {
                    String path = request.getURI().getPath();
                    if (path == null || !path.endsWith("/api/v1/auth/login")) {
                        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                        if (auth != null && auth.getPrincipal() instanceof WarkopUserPrincipal principal
                                && principal.getAccessToken() != null && !principal.getAccessToken().isBlank()) {
                            request.getHeaders().setBearerAuth(principal.getAccessToken());
                        }
                    }
                    return execution.execute(request, body);
                })
                .build();
    }
}
