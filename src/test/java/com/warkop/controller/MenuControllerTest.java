package com.warkop.controller;

import com.warkop.entity.Menu;
import com.warkop.model.ApiResponse;
import com.warkop.model.Status;
import com.warkop.service.MenuService;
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
class MenuControllerTest {

    @Mock
    private MenuService menuService;

    @InjectMocks
    private MenuController menuController;

    @Test
    void getAllShouldReturnOk() throws ServiceException {
        Menu menu = new Menu();
        menu.setId(1L);
        menu.setNama("Kopi Hitam");
        when(menuService.getAllMenu()).thenReturn(List.of(menu));

        ResponseEntity<?> response = (ResponseEntity<?>) menuController.getAllMenu();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertNotNull(body);
        assertNotNull(body.getData());
        assertEquals(200, body.getStatus().getResponseCode());
    }

    @Test
    void addShouldReturnOk() throws ServiceException {
        Menu menu = new Menu();
        menu.setNama("Kopi Hitam");
        menu.setHarga(5000.0);
        menu.setStok(10);

        ResponseEntity<?> response = (ResponseEntity<?>) menuController.addMenu(menu);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertEquals(200, status.getResponseCode());
        assertEquals("Success", status.getResponseMessage());
    }

    @Test
    void addShouldReturnBadRequestWhenServiceThrows() throws ServiceException {
        Menu menu = new Menu();
        menu.setNama("");
        doThrow(new ServiceException("Nama menu tidak boleh kosong")).when(menuService).saveMenu(any());

        ResponseEntity<?> response = (ResponseEntity<?>) menuController.addMenu(menu);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Status status = (Status) response.getBody();
        assertEquals(400, status.getResponseCode());
        assertEquals("Nama menu tidak boleh kosong", status.getResponseMessage());
    }
}
