package com.warkop.controller;

import com.warkop.entity.Pelanggan;
import com.warkop.entity.enums.TipePelanggan;
import com.warkop.exception.GlobalExceptionHandler;
import com.warkop.service.PelangganService;
import com.warkop.service.ServiceException;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PelangganControllerTest {

    @Mock
    private PelangganService pelangganService;

    @InjectMocks
    private PelangganController pelangganController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(pelangganController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getPelangganShouldReturnPaginatedOk() throws Exception {
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setId(1L);
        pelanggan.setNama("Budi");
        pelanggan.setTipePelanggan(TipePelanggan.MEMBER);
        when(pelangganService.getPelangganPage(any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(pelanggan)));

        mockMvc.perform(get("/api/v1/pelanggan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode").value(200))
                .andExpect(jsonPath("$.data.content[0].nama").value("Budi"));
    }

    @Test
    void createPelangganShouldReturnCreatedWithEntity() throws Exception {
        Pelanggan saved = new Pelanggan();
        saved.setId(9L);
        saved.setNama("Budi");
        saved.setNoHp("081234567890");
        saved.setTipePelanggan(TipePelanggan.MEMBER);
        when(pelangganService.savePelanggan(any(Pelanggan.class))).thenReturn(saved);

        mockMvc.perform(post("/api/v1/pelanggan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nama\":\"Budi\",\"noHp\":\"081234567890\",\"tipePelanggan\":\"MEMBER\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/pelanggan/9"))
                .andExpect(jsonPath("$.data.id").value(9));
    }

    @Test
    void createPelangganShouldReturnBadRequestWhenInvalid() throws Exception {
        when(pelangganService.savePelanggan(any(Pelanggan.class)))
                .thenThrow(new ServiceException("No HP pelanggan member tidak boleh kosong"));

        mockMvc.perform(post("/api/v1/pelanggan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nama\":\"Budi\",\"noHp\":\"-\",\"tipePelanggan\":\"MEMBER\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("No HP pelanggan member tidak boleh kosong"));
    }
}
