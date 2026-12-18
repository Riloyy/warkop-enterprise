package com.warkop.controller;

import com.warkop.entity.Karyawan;
import com.warkop.entity.Menu;
import com.warkop.entity.Pelanggan;
import com.warkop.entity.PesananDineIn;
import com.warkop.model.ApiResponse;
import com.warkop.model.Status;
import com.warkop.service.PesananDineInService;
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
class PesananDineInControllerTest {

    @Mock
    private PesananDineInService pesananDineInService;

    @InjectMocks
    private PesananDineInController pesananDineInController;

    private PesananDineIn sample;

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
        menu.setNama("Kopi Hitam");
        menu.setHarga(5000.0);

        sample = new PesananDineIn();
        sample.setId(1L);
        sample.setNomorPesanan("DI-18122026-1234");
        sample.setTanggalPesanan(LocalDate.of(2026, 12, 18));
        sample.setPelanggan(pelanggan);
        sample.setKaryawan(karyawan);
        sample.setMenu(menu);
        sample.setNomorMeja("Meja 01");
        sample.setJumlah(2);
        sample.setTotalHarga(10000.0);
        sample.setCatatan("Gula sedikit");
    }

    @Test
    void getAllShouldReturnOk() {
        when(pesananDineInService.getAllPesananDineIn()).thenReturn(List.of(sample));

        ResponseEntity<?> response = (ResponseEntity<?>) pesananDineInController.getAllPesananDineIn();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertNotNull(body);
        assertEquals(200, body.getStatus().getResponseCode());
        assertNotNull(body.getData());
    }

    @Test
    void getByIdShouldReturnOk() throws ServiceException {
        when(pesananDineInService.getPesananDineInById(1L)).thenReturn(sample);

        ResponseEntity<?> response = (ResponseEntity<?>) pesananDineInController.getPesananDineInById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertNotNull(body);
        assertEquals(200, body.getStatus().getResponseCode());
    }

    @Test
    void addShouldReturnOk() throws ServiceException {
        doNothing().when(pesananDineInService).savePesananDineIn(any(PesananDineIn.class));

        ResponseEntity<?> response = (ResponseEntity<?>) pesananDineInController.addPesananDineIn(sample);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertNotNull(status);
        assertEquals(200, status.getResponseCode());
        assertEquals("Success", status.getResponseMessage());
    }

    @Test
    void updateShouldReturnOk() throws ServiceException {
        doNothing().when(pesananDineInService).updatePesananDineIn(eq(1L), any(PesananDineIn.class));

        ResponseEntity<?> response = (ResponseEntity<?>) pesananDineInController.updatePesananDineIn(1L, sample);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertNotNull(status);
        assertEquals("Success", status.getResponseMessage());
    }

    @Test
    void deleteShouldReturnOk() throws ServiceException {
        doNothing().when(pesananDineInService).deletePesananDineInById(1L);

        ResponseEntity<?> response = (ResponseEntity<?>) pesananDineInController.deletePesananDineInById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertNotNull(status);
        assertEquals("Success", status.getResponseMessage());
    }

    @Test
    void addShouldReturnBadRequestWhenRelationInvalid() throws ServiceException {
        doThrow(new ServiceException("Pelanggan dengan id 99 tidak ditemukan"))
                .when(pesananDineInService).savePesananDineIn(any(PesananDineIn.class));

        ResponseEntity<?> response = (ResponseEntity<?>) pesananDineInController.addPesananDineIn(sample);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertNotNull(status);
        assertEquals(400, status.getResponseCode());
        assertEquals("Pelanggan dengan id 99 tidak ditemukan", status.getResponseMessage());
    }
}
