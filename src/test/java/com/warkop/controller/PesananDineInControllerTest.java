package com.warkop.controller;

import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.PesananDineIn;
import com.warkop.entity.enums.MetodePembayaran;
import com.warkop.entity.enums.StatusPembayaran;
import com.warkop.exception.GlobalExceptionHandler;
import com.warkop.service.BusinessConflictException;
import com.warkop.service.PesananDineInService;
import com.warkop.service.ResourceNotFoundException;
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
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PesananDineInControllerTest {

    @Mock
    private PesananDineInService pesananDineInService;

    @InjectMocks
    private PesananDineInController pesananDineInController;

    private MockMvc mockMvc;
    private PesananDineIn sample;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(pesananDineInController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setId(1L);
        pelanggan.setNama("Budi");

        Karyawan karyawan = new Karyawan();
        karyawan.setId(1L);
        karyawan.setNama("Andi");

        Menu menu = new Menu();
        menu.setId(1L);
        menu.setNama("Kopi Hitam");
        menu.setHarga(new BigDecimal("5000.00"));

        sample = new PesananDineIn();
        sample.setId(1L);
        sample.setNomorPesanan("DI-18122026-1234");
        sample.setTanggalPesanan(LocalDate.of(2026, 12, 18));
        sample.setPelanggan(pelanggan);
        sample.setKaryawan(karyawan);
        sample.setMenu(menu);
        sample.setNomorMeja("Meja 01");
        sample.setJumlah(2);
        sample.setTotalHarga(new BigDecimal("10000.00"));
        sample.setCatatan("Gula sedikit");
        sample.setStatusPembayaran(StatusPembayaran.BELUM_LUNAS);
    }

    @Test
    void getAllShouldReturnPaginatedOk() throws Exception {
        when(pesananDineInService.getPesananDineInPage(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(sample)));

        mockMvc.perform(get("/api/v1/pesanan-dine-in"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode").value(200))
                .andExpect(jsonPath("$.data.content[0].nomorPesanan").value("DI-18122026-1234"));
    }

    @Test
    void getByIdShouldReturnOk() throws Exception {
        when(pesananDineInService.getPesananDineInById(1L)).thenReturn(sample);

        mockMvc.perform(get("/api/v1/pesanan-dine-in/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nomorMeja").value("Meja 01"));
    }

    @Test
    void createShouldReturnCreatedWithLocation() throws Exception {
        when(pesananDineInService.savePesananDineIn(any(PesananDineIn.class))).thenReturn(sample);

        mockMvc.perform(post("/api/v1/pesanan-dine-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pelangganId\":1,\"karyawanId\":1,\"nomorMeja\":\"Meja 01\",\"details\":[{\"menuId\":1,\"jumlah\":2}]}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/pesanan-dine-in/1"))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void updateShouldReturnOk() throws Exception {
        when(pesananDineInService.updatePesananDineIn(eq(1L), any(PesananDineIn.class))).thenReturn(sample);

        mockMvc.perform(put("/api/v1/pesanan-dine-in/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pelangganId\":1,\"karyawanId\":1,\"nomorMeja\":\"Meja 02\",\"details\":[{\"menuId\":1,\"jumlah\":2}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode").value(200));
    }

    @Test
    void bayarShouldReturnOk() throws Exception {
        sample.setStatusPembayaran(StatusPembayaran.LUNAS);
        sample.setMetodePembayaran(MetodePembayaran.QRIS);
        when(pesananDineInService.bayarPesananDineIn(1L, "QRIS", null)).thenReturn(sample);

        mockMvc.perform(post("/api/v1/pesanan-dine-in/1/pembayaran")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"metodePembayaran\":\"QRIS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.statusPembayaran").value("LUNAS"));
    }

    @Test
    void deleteShouldReturnOk() throws Exception {
        doNothing().when(pesananDineInService).deletePesananDineInById(1L);

        mockMvc.perform(delete("/api/v1/pesanan-dine-in/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode").value(200));
    }

    @Test
    void createShouldReturnNotFoundWhenRelationMissing() throws Exception {
        when(pesananDineInService.savePesananDineIn(any(PesananDineIn.class)))
                .thenThrow(new ResourceNotFoundException("Pelanggan dengan id 99 tidak ditemukan"));

        mockMvc.perform(post("/api/v1/pesanan-dine-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pelangganId\":99,\"karyawanId\":1,\"nomorMeja\":\"Meja 01\",\"details\":[{\"menuId\":1,\"jumlah\":1}]}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Pelanggan dengan id 99 tidak ditemukan"));
    }

    @Test
    void bayarShouldReturnConflictWhenAlreadyLunas() throws Exception {
        when(pesananDineInService.bayarPesananDineIn(1L))
                .thenThrow(new BusinessConflictException("Pesanan sudah berstatus LUNAS"));

        mockMvc.perform(post("/api/v1/pesanan-dine-in/1/pembayaran"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Business Rule Conflict"));
    }
}
