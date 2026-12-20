package com.warkop.controller;

import com.warkop.dto.PembayaranSummaryResponse;
import com.warkop.entity.Pembayaran;
import com.warkop.entity.enums.JenisPesanan;
import com.warkop.entity.enums.MetodePembayaran;
import com.warkop.entity.enums.StatusTransaksiPembayaran;
import com.warkop.exception.GlobalExceptionHandler;
import com.warkop.service.PembayaranService;
import com.warkop.service.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PembayaranControllerTest {

    @Mock
    private PembayaranService pembayaranService;

    @InjectMocks
    private PembayaranController pembayaranController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(pembayaranController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getPembayaranShouldReturnPaginatedOk() throws Exception {
        Pembayaran p = new Pembayaran();
        p.setId(1L);
        p.setKodePembayaran("PAY-19122026-1001");
        p.setJenisPesanan(JenisPesanan.DINE_IN);
        p.setMetodePembayaran(MetodePembayaran.QRIS);
        p.setStatus(StatusTransaksiPembayaran.BERHASIL);
        when(pembayaranService.getPembayaranPage(any(), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(p)));

        mockMvc.perform(get("/api/v1/pembayaran"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode").value(200))
                .andExpect(jsonPath("$.data.content[0].kodePembayaran").value("PAY-19122026-1001"));
    }

    @Test
    void getSummaryShouldReturnOk() throws Exception {
        when(pembayaranService.getSummary())
                .thenReturn(new PembayaranSummaryResponse(3, 1, 1, 1,
                        new BigDecimal("60000.00"), new BigDecimal("12000.00"),
                        new BigDecimal("28000.00"), new BigDecimal("20000.00")));

        mockMvc.perform(get("/api/v1/pembayaran/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalSemua").value(60000.0));
    }

    @Test
    void getByIdShouldReturnNotFoundWhenMissing() throws Exception {
        when(pembayaranService.getPembayaranById(99L))
                .thenThrow(new ResourceNotFoundException("Pembayaran dengan id 99 tidak ditemukan"));

        mockMvc.perform(get("/api/v1/pembayaran/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Pembayaran dengan id 99 tidak ditemukan"));
    }
}
