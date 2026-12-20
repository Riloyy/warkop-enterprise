package com.warkop.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warkop.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.net.URI;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;
    private final List<String> allowedOrigins;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            ObjectMapper objectMapper,
            @Value("${warkop.cors.allowed-origins:http://localhost:8080}") String allowedOriginsCsv) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.objectMapper = objectMapper;
        this.allowedOrigins = Arrays.stream(allowedOriginsCsv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers
                        .frameOptions(frame -> frame.deny())
                        .contentTypeOptions(Customizer.withDefaults())
                        .referrerPolicy(rp -> rp.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                        .cacheControl(Customizer.withDefaults())
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, authEx) ->
                                writeProblem(res, HttpStatus.UNAUTHORIZED, "Unauthorized",
                                        "Autentikasi diperlukan. Silakan login terlebih dahulu.", req.getRequestURI()))
                        .accessDeniedHandler((req, res, accessEx) ->
                                writeProblem(res, HttpStatus.FORBIDDEN, "Forbidden",
                                        "Anda tidak memiliki hak akses untuk operasi ini.", req.getRequestURI()))
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/auth/me").authenticated()

                        // Dashboard
                        .requestMatchers(HttpMethod.GET, "/api/v1/dashboard/**").hasAnyRole("ADMIN", "KASIR", "DAPUR")

                        // Menu: baca semua role operasional, mutasi khusus ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/v1/menus/**").hasAnyRole("ADMIN", "KASIR", "DAPUR")
                        .requestMatchers("/api/v1/menus/**").hasRole("ADMIN")

                        // Karyawan: daftar nama/jabatan untuk dropdown kasir (gaji & noHp di-mask di controller); detail & mutasi khusus ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/v1/karyawan").hasAnyRole("ADMIN", "KASIR")
                        .requestMatchers("/api/v1/karyawan/**").hasRole("ADMIN")

                        // Pelanggan: baca semua operasional, tambah/ubah ADMIN & KASIR, hapus khusus ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/v1/pelanggan/**").hasAnyRole("ADMIN", "KASIR", "DAPUR")
                        .requestMatchers(HttpMethod.POST, "/api/v1/pelanggan/**").hasAnyRole("ADMIN", "KASIR")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/pelanggan/**").hasAnyRole("ADMIN", "KASIR")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/pelanggan/**").hasRole("ADMIN")

                        // Transaksi Dine-In & Takeaway: baca semua operasional, mutasi & pelunasan ADMIN & KASIR
                        .requestMatchers(HttpMethod.GET, "/api/v1/pesanan-dine-in/**", "/api/v1/pesanan-takeaway/**")
                        .hasAnyRole("ADMIN", "KASIR", "DAPUR")
                        .requestMatchers("/api/v1/pesanan-dine-in/**", "/api/v1/pesanan-takeaway/**")
                        .hasAnyRole("ADMIN", "KASIR")

                        // Riwayat Pembayaran: khusus ADMIN & KASIR
                        .requestMatchers("/api/v1/pembayaran/**").hasAnyRole("ADMIN", "KASIR")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setExposedHeaders(List.of("Location"));
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    private void writeProblem(HttpServletResponse response,
                              HttpStatus status,
                              String title,
                              String detail,
                              String instancePath) throws java.io.IOException {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        if (instancePath != null) {
            problem.setInstance(URI.create(instancePath));
        }
        problem.setProperty("timestamp", Instant.now().toString());
        problem.setProperty("responseCode", status.value());
        problem.setProperty("responseMessage", detail);

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), problem);
    }
}
