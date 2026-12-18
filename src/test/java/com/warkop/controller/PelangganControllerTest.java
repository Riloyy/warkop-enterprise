package com.warkop.controller;

import com.warkop.entity.Pelanggan;
import com.warkop.model.ApiResponse;
import com.warkop.model.Status;
import com.warkop.service.PelangganService;
import com.warkop.service.ServiceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PelangganControllerTest {

    @Mock
    private PelangganService pelangganService;

    @InjectMocks
    private PelangganController pelangganController;

    @Test
    void getAllShouldReturnOk() throws ServiceException {
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setId(1L);
        pelanggan.setNama("Budi");
        when(pelangganService.getAllPelanggan()).thenReturn(List.of(pelanggan));

        ResponseEntity<?> response = (ResponseEntity<?>) pelangganController.getAllPelanggan();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertNotNull(body);
        assertNotNull(body.getData());
        assertEquals(200, body.getStatus().getResponseCode());
    }

    @Test
    void addShouldReturnOk() throws ServiceException {
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setNama("Budi");
        pelanggan.setNoHp("08123");

        ResponseEntity<?> response = (ResponseEntity<?>) pelangganController.addPelanggan(pelanggan);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertEquals(200, status.getResponseCode());
        assertEquals("Success", status.getResponseMessage());
    }

    @Test
    void addShouldReturnBadRequestWhenServiceThrows() throws ServiceException {
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setNama("");
        doThrow(new ServiceException("Nama pelanggan tidak boleh kosong")).when(pelangganService).savePelanggan(any());

        ResponseEntity<?> response = (ResponseEntity<?>) pelangganController.addPelanggan(pelanggan);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertEquals(400, status.getResponseCode());
        assertEquals("Nama pelanggan tidak boleh kosong", status.getResponseMessage());
    }
}
