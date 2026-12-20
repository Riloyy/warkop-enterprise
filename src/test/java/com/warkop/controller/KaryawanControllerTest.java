package com.warkop.controller;

import com.warkop.entity.Karyawan;
import com.warkop.exception.GlobalExceptionHandler;
import com.warkop.service.KaryawanService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class KaryawanControllerTest {

    @Mock
    private KaryawanService karyawanService;

    @InjectMocks
    private KaryawanController karyawanController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(karyawanController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getKaryawanShouldReturnPaginatedOk() throws Exception {
        Karyawan karyawan = new Karyawan();
        karyawan.setId(1L);
        karyawan.setNama("Andi");
        when(karyawanService.getKaryawanPage(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(karyawan)));

        mockMvc.perform(get("/api/v1/karyawan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode").value(200))
                .andExpect(jsonPath("$.data.content[0].nama").value("Andi"));
    }

    @Test
    void createKaryawanShouldReturnCreated() throws Exception {
        Karyawan saved = new Karyawan();
        saved.setId(5L);
        saved.setNama("Andi");
        saved.setJabatan("Barista");
        saved.setNoHp("081234567890");
        saved.setGaji(new BigDecimal("3000000.00"));
        when(karyawanService.saveKaryawan(any(Karyawan.class))).thenReturn(saved);

        mockMvc.perform(post("/api/v1/karyawan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nama\":\"Andi\",\"jabatan\":\"Barista\",\"noHp\":\"081234567890\",\"gaji\":3000000}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/karyawan/5"))
                .andExpect(jsonPath("$.data.id").value(5));
    }

    @Test
    void createKaryawanShouldReturnBadRequestWhenValidationFails() throws Exception {
        mockMvc.perform(post("/api/v1/karyawan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nama\":\"\",\"noHp\":\"\",\"gaji\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }
}
