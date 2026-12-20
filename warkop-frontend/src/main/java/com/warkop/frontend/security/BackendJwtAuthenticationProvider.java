package com.warkop.frontend.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;

@Component
public class BackendJwtAuthenticationProvider implements AuthenticationProvider {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public BackendJwtAuthenticationProvider(RestClient restClient, ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String password = authentication.getCredentials() != null ? authentication.getCredentials().toString() : "";

        try {
            String rawJson = restClient.post()
                    .uri("/api/v1/auth/login")
                    .body(Map.of("username", username, "password", password))
                    .retrieve()
                    .body(String.class);

            if (rawJson == null || rawJson.isBlank()) {
                throw new BadCredentialsException("Respons login dari server backend kosong");
            }

            JsonNode root = objectMapper.readTree(rawJson);
            JsonNode data = root.path("data");
            String token = data.path("accessToken").asText("");
            String resolvedUsername = data.path("username").asText(username);
            String fullName = data.path("fullName").asText(resolvedUsername);
            String role = data.path("role").asText("");

            if (token.isBlank() || role.isBlank()) {
                throw new BadCredentialsException("Token autentikasi tidak valid");
            }

            WarkopUserPrincipal principal = new WarkopUserPrincipal(resolvedUsername, fullName, role, token);
            return new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
            );
        } catch (RestClientResponseException ex) {
            throw new BadCredentialsException("Username atau password salah");
        } catch (ResourceAccessException ex) {
            throw new AuthenticationServiceException("Server backend tidak dapat dihubungi saat login", ex);
        } catch (AuthenticationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AuthenticationServiceException("Gagal memproses login", ex);
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
