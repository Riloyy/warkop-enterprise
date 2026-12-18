package com.warkop.controller;

import com.warkop.entity.Karyawan;
import com.warkop.model.ApiResponse;
import com.warkop.model.Status;
import com.warkop.service.KaryawanService;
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
class KaryawanControllerTest {

    @Mock
    private KaryawanService karyawanService;

    @InjectMocks
    private KaryawanController karyawanController;

    @Test
    void getAllShouldReturnOk() throws ServiceException {
        Karyawan karyawan = new Karyawan();
        karyawan.setId(1L);
        karyawan.setNama("Andi");
        when(karyawanService.getAllKaryawan()).thenReturn(List.of(karyawan));

        ResponseEntity<?> response = (ResponseEntity<?>) karyawanController.getAllKaryawan();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertNotNull(body);
        assertNotNull(body.getData());
        assertEquals(200, body.getStatus().getResponseCode());
    }

    @Test
    void addShouldReturnOk() throws ServiceException {
        Karyawan karyawan = new Karyawan();
        karyawan.setNama("Andi");
        karyawan.setNoHp("08123");
        karyawan.setGaji(3000000.0);

        ResponseEntity<?> response = (ResponseEntity<?>) karyawanController.addKaryawan(karyawan);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertEquals(200, status.getResponseCode());
        assertEquals("Success", status.getResponseMessage());
    }

    @Test
    void addShouldReturnBadRequestWhenServiceThrows() throws ServiceException {
        Karyawan karyawan = new Karyawan();
        karyawan.setNama("");
        doThrow(new ServiceException("Nama karyawan tidak boleh kosong")).when(karyawanService).saveKaryawan(any());

        ResponseEntity<?> response = (ResponseEntity<?>) karyawanController.addKaryawan(karyawan);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertEquals(400, status.getResponseCode());
        assertEquals("Nama karyawan tidak boleh kosong", status.getResponseMessage());
    }
}
