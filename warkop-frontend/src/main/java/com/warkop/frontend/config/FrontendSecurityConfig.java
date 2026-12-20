package com.warkop.frontend.config;

import com.warkop.frontend.security.BackendJwtAuthenticationProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

@Configuration
@EnableWebSecurity
public class FrontendSecurityConfig {

    private static final String CSP_POLICY =
            "default-src 'self'; "
                    + "script-src 'self' https://cdn.jsdelivr.net; "
                    + "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://fonts.googleapis.com; "
                    + "font-src 'self' https://fonts.gstatic.com; "
                    + "img-src 'self' data:; "
                    + "connect-src 'self'; "
                    + "object-src 'none'; "
                    + "base-uri 'self'; "
                    + "form-action 'self'; "
                    + "frame-ancestors 'none'";

    private final BackendJwtAuthenticationProvider authenticationProvider;

    public FrontendSecurityConfig(BackendJwtAuthenticationProvider authenticationProvider) {
        this.authenticationProvider = authenticationProvider;
    }

    @Bean
    public SecurityFilterChain frontendSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authenticationProvider(authenticationProvider)
                .headers(headers -> headers
                        .frameOptions(frame -> frame.deny())
                        .contentTypeOptions(Customizer.withDefaults())
                        .referrerPolicy(rp -> rp.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                        .contentSecurityPolicy(csp -> csp.policyDirectives(CSP_POLICY))
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/access-denied", "/css/**", "/js/**").permitAll()

                        // Blokir penuh jalur artefak internal & lindungi HR Karyawan khusus ADMIN
                        .requestMatchers("/arc/**").denyAll()
                        .requestMatchers("/karyawan/**").hasRole("ADMIN")

                        // Mutasi master Menu & hapus Pelanggan khusus ADMIN
                        .requestMatchers("/menu/add", "/menu/update", "/menu/delete").hasRole("ADMIN")
                        .requestMatchers("/pelanggan/delete").hasRole("ADMIN")

                        // Mutasi Pelanggan, Pesanan & Riwayat Pembayaran khusus ADMIN & KASIR
                        .requestMatchers(
                                "/pelanggan/add", "/pelanggan/update",
                                "/pesanan-dine-in/add", "/pesanan-dine-in/update",
                                "/pesanan-dine-in/bayar", "/pesanan-dine-in/delete",
                                "/pesanan-takeaway/add", "/pesanan-takeaway/update",
                                "/pesanan-takeaway/bayar", "/pesanan-takeaway/delete",
                                "/pembayaran/**"
                        ).hasAnyRole("ADMIN", "KASIR")

                        // Semua halaman baca (Dashboard, daftar menu/pesanan/detail/struk) wajib login
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"))
                .sessionManagement(sm -> sm.sessionFixation().migrateSession());

        return http.build();
    }
}
