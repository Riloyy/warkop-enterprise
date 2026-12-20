package com.warkop.security;

import com.warkop.config.SecurityConfig;
import com.warkop.config.TimeConfig;
import com.warkop.controller.KaryawanController;
import com.warkop.controller.MenuController;
import com.warkop.controller.PembayaranController;
import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.enums.Role;
import com.warkop.exception.GlobalExceptionHandler;
import com.warkop.service.KaryawanService;
import com.warkop.service.MenuService;
import com.warkop.service.PembayaranService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {MenuController.class, KaryawanController.class, PembayaranController.class})
@Import({SecurityConfig.class, JwtTokenProvider.class, JwtAuthenticationFilter.class, TimeConfig.class, GlobalExceptionHandler.class})
class SecurityRbacTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private MenuService menuService;

    @MockBean
    private KaryawanService karyawanService;

    @MockBean
    private PembayaranService pembayaranService;

    @Test
    void unauthenticatedRequestShouldReturn401ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/menus"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    void kasirShouldBeForbiddenFromMutatingMenusAndDeletingKaryawan() throws Exception {
        String kasirJwt = jwtTokenProvider.generateToken("kasir", "Rina", Role.KASIR);

        mockMvc.perform(post("/api/v1/menus")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + kasirJwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nama\":\"Kopi\",\"harga\":6000,\"stok\":10}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));

        mockMvc.perform(delete("/api/v1/karyawan/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + kasirJwt))
                .andExpect(status().isForbidden());
    }

    @Test
    void kasirListingKaryawanShouldHaveSalaryAndPhoneMasked() throws Exception {
        Karyawan k = new Karyawan();
        k.setId(1L);
        k.setNama("Andi Pratama");
        k.setJabatan("Barista");
        k.setNoHp("081234567890");
        k.setGaji(new BigDecimal("3500000.00"));
        when(karyawanService.getKaryawanPage(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(k)));

        String kasirJwt = jwtTokenProvider.generateToken("kasir", "Rina", Role.KASIR);
        mockMvc.perform(get("/api/v1/karyawan")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + kasirJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].nama").value("Andi Pratama"))
                .andExpect(jsonPath("$.data.content[0].gaji").doesNotExist())
                .andExpect(jsonPath("$.data.content[0].noHp").doesNotExist());

        String adminJwt = jwtTokenProvider.generateToken("admin", "Admin", Role.ADMIN);
        mockMvc.perform(get("/api/v1/karyawan")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].gaji").value(3500000.0))
                .andExpect(jsonPath("$.data.content[0].noHp").value("081234567890"));
    }

    @Test
    void dapurShouldReadMenusButBeForbiddenFromPembayaran() throws Exception {
        Menu m = new Menu();
        m.setId(1L);
        m.setNama("Kopi Hitam");
        m.setHarga(new BigDecimal("6000.00"));
        m.setStok(20);
        when(menuService.getMenuPage(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(m)));

        String dapurJwt = jwtTokenProvider.generateToken("dapur", "Fajar", Role.DAPUR);

        mockMvc.perform(get("/api/v1/menus")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + dapurJwt))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/pembayaran")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + dapurJwt))
                .andExpect(status().isForbidden());
    }
}
