package com.warkop.controller;

import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.PesananTakeaway;
import com.warkop.model.ApiResponse;
import com.warkop.model.Status;
import com.warkop.service.PesananTakeawayService;
import com.warkop.service.ServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PesananTakeawayControllerTest {

    @Mock
    private PesananTakeawayService pesananTakeawayService;

    @InjectMocks
    private PesananTakeawayController pesananTakeawayController;

    private PesananTakeaway sample;

    @BeforeEach
    void setUp() {
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setId(1L);
        pelanggan.setNama("Budi");

        Karyawan karyawan = new Karyawan();
        karyawan.setId(1L);
        karyawan.setNama("Andi");

        Menu menu = new Menu();
        menu.setId(1L);
        menu.setNama("Indomie Goreng Telur");
        menu.setHarga(14000.0);

        sample = new PesananTakeaway();
        sample.setId(1L);
        sample.setNomorPesanan("TA-18122026-5678");
        sample.setTanggalPesanan(LocalDate.of(2026, 12, 18));
        sample.setPelanggan(pelanggan);
        sample.setKaryawan(karyawan);
        sample.setMenu(menu);
        sample.setMetodeAmbil("GoFood");
        sample.setJumlah(2);
        sample.setTotalHarga(28000.0);
        sample.setCatatan("Sambal pisah");
    }

    @Test
    void getAllShouldReturnOk() {
        when(pesananTakeawayService.getAllPesananTakeaway()).thenReturn(List.of(sample));

        ResponseEntity<?> response = (ResponseEntity<?>) pesananTakeawayController.getAllPesananTakeaway();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertNotNull(body);
        assertEquals(200, body.getStatus().getResponseCode());
        assertNotNull(body.getData());
    }

    @Test
    void getByIdShouldReturnOk() throws ServiceException {
        when(pesananTakeawayService.getPesananTakeawayById(1L)).thenReturn(sample);

        ResponseEntity<?> response = (ResponseEntity<?>) pesananTakeawayController.getPesananTakeawayById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertNotNull(body);
        assertEquals(200, body.getStatus().getResponseCode());
    }

    @Test
    void addShouldReturnOk() throws ServiceException {
        doNothing().when(pesananTakeawayService).savePesananTakeaway(any(PesananTakeaway.class));

        ResponseEntity<?> response = (ResponseEntity<?>) pesananTakeawayController.addPesananTakeaway(sample);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertNotNull(status);
        assertEquals(200, status.getResponseCode());
        assertEquals("Success", status.getResponseMessage());
    }

    @Test
    void updateShouldReturnOk() throws ServiceException {
        doNothing().when(pesananTakeawayService).updatePesananTakeaway(eq(1L), any(PesananTakeaway.class));

        ResponseEntity<?> response = (ResponseEntity<?>) pesananTakeawayController.updatePesananTakeaway(1L, sample);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertNotNull(status);
        assertEquals("Success", status.getResponseMessage());
    }

    @Test
    void deleteShouldReturnOk() throws ServiceException {
        doNothing().when(pesananTakeawayService).deletePesananTakeawayById(1L);

        ResponseEntity<?> response = (ResponseEntity<?>) pesananTakeawayController.deletePesananTakeawayById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertNotNull(status);
        assertEquals("Success", status.getResponseMessage());
    }

    @Test
    void updateShouldReturnBadRequestWhenNotFound() throws ServiceException {
        doThrow(new ServiceException("Pesanan Takeaway dengan id 99 tidak ditemukan"))
                .when(pesananTakeawayService).updatePesananTakeaway(eq(99L), any(PesananTakeaway.class));

        ResponseEntity<?> response = (ResponseEntity<?>) pesananTakeawayController.updatePesananTakeaway(99L, sample);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertNotNull(status);
        assertEquals(400, status.getResponseCode());
        assertEquals("Pesanan Takeaway dengan id 99 tidak ditemukan", status.getResponseMessage());
    }
}
