package com.warkop.controller;

import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.PesananTakeaway;
import com.warkop.entity.enums.StatusPembayaran;
import com.warkop.exception.GlobalExceptionHandler;
import com.warkop.service.PesananTakeawayService;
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
class PesananTakeawayControllerTest {

    @Mock
    private PesananTakeawayService pesananTakeawayService;

    @InjectMocks
    private PesananTakeawayController pesananTakeawayController;

    private MockMvc mockMvc;
    private PesananTakeaway sample;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(pesananTakeawayController)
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
        menu.setNama("Indomie Goreng Telur");
        menu.setHarga(new BigDecimal("14000.00"));

        sample = new PesananTakeaway();
        sample.setId(1L);
        sample.setNomorPesanan("TA-18122026-5678");
        sample.setTanggalPesanan(LocalDate.of(2026, 12, 18));
        sample.setPelanggan(pelanggan);
        sample.setKaryawan(karyawan);
        sample.setMenu(menu);
        sample.setMetodeAmbil("GoFood");
        sample.setJumlah(2);
        sample.setTotalHarga(new BigDecimal("28000.00"));
        sample.setCatatan("Sambal pisah");
        sample.setStatusPembayaran(StatusPembayaran.BELUM_LUNAS);
    }

    @Test
    void getAllShouldReturnPaginatedOk() throws Exception {
        when(pesananTakeawayService.getPesananTakeawayPage(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(sample)));

        mockMvc.perform(get("/api/v1/pesanan-takeaway"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode").value(200))
                .andExpect(jsonPath("$.data.content[0].nomorPesanan").value("TA-18122026-5678"));
    }

    @Test
    void getByIdShouldReturnOk() throws Exception {
        when(pesananTakeawayService.getPesananTakeawayById(1L)).thenReturn(sample);

        mockMvc.perform(get("/api/v1/pesanan-takeaway/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.metodeAmbil").value("GoFood"));
    }

    @Test
    void createShouldReturnCreatedWithLocation() throws Exception {
        when(pesananTakeawayService.savePesananTakeaway(any(PesananTakeaway.class))).thenReturn(sample);

        mockMvc.perform(post("/api/v1/pesanan-takeaway")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pelangganId\":1,\"karyawanId\":1,\"metodeAmbil\":\"GoFood\",\"details\":[{\"menuId\":1,\"jumlah\":2}]}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/pesanan-takeaway/1"))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void updateShouldReturnOk() throws Exception {
        when(pesananTakeawayService.updatePesananTakeaway(eq(1L), any(PesananTakeaway.class))).thenReturn(sample);

        mockMvc.perform(put("/api/v1/pesanan-takeaway/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pelangganId\":1,\"karyawanId\":1,\"metodeAmbil\":\"GrabFood\",\"details\":[{\"menuId\":1,\"jumlah\":2}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode").value(200));
    }

    @Test
    void deleteShouldReturnOk() throws Exception {
        doNothing().when(pesananTakeawayService).deletePesananTakeawayById(1L);

        mockMvc.perform(delete("/api/v1/pesanan-takeaway/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode").value(200));
    }

    @Test
    void updateShouldReturnNotFoundWhenMissing() throws Exception {
        when(pesananTakeawayService.updatePesananTakeaway(eq(99L), any(PesananTakeaway.class)))
                .thenThrow(new ResourceNotFoundException("Pesanan Takeaway dengan id 99 tidak ditemukan"));

        mockMvc.perform(put("/api/v1/pesanan-takeaway/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pelangganId\":1,\"karyawanId\":1,\"metodeAmbil\":\"GoFood\",\"details\":[{\"menuId\":1,\"jumlah\":1}]}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Pesanan Takeaway dengan id 99 tidak ditemukan"));
    }
}
