package com.warkop.controller;

import com.warkop.entity.Pembayaran;
import com.warkop.model.ApiResponse;
import com.warkop.service.PembayaranService;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PembayaranControllerTest {

    @Mock
    private PembayaranService pembayaranService;

    @InjectMocks
    private PembayaranController pembayaranController;

    @Test
    void getAllShouldReturnOk() {
        Pembayaran p = new Pembayaran();
        p.setId(1L);
        p.setKodePembayaran("PAY-19122026-1001");
        when(pembayaranService.getAllPembayaran()).thenReturn(List.of(p));

        ResponseEntity<?> response = (ResponseEntity<?>) pembayaranController.getAllPembayaran();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertNotNull(body);
        assertEquals(200, body.getStatus().getResponseCode());
    }

    @Test
    void getByIdShouldReturnBadRequestWhenNotFound() throws ServiceException {
        when(pembayaranService.getPembayaranById(99L))
                .thenThrow(new ServiceException("Pembayaran dengan id 99 tidak ditemukan"));

        ResponseEntity<?> response = (ResponseEntity<?>) pembayaranController.getPembayaranById(99L);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
