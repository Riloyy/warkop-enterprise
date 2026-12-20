package com.warkop.controller;

import com.warkop.entity.Menu;
import com.warkop.exception.GlobalExceptionHandler;
import com.warkop.service.MenuService;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MenuControllerTest {

    @Mock
    private MenuService menuService;

    @InjectMocks
    private MenuController menuController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(menuController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getMenusShouldReturnPaginatedOk() throws Exception {
        Menu menu = new Menu();
        menu.setId(1L);
        menu.setNama("Kopi Hitam");
        menu.setHarga(new BigDecimal("6000.00"));
        menu.setStok(50);
        when(menuService.getMenuPage(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(menu)));

        mockMvc.perform(get("/api/v1/menus"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode").value(200))
                .andExpect(jsonPath("$.data.content[0].nama").value("Kopi Hitam"));
    }

    @Test
    void createMenuShouldReturnCreatedWithLocation() throws Exception {
        Menu saved = new Menu();
        saved.setId(10L);
        saved.setNama("Kopi Hitam");
        saved.setKategori("Kopi");
        saved.setHarga(new BigDecimal("6000.00"));
        saved.setStok(50);
        when(menuService.saveMenu(any(Menu.class))).thenReturn(saved);

        mockMvc.perform(post("/api/v1/menus")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nama\":\"Kopi Hitam\",\"kategori\":\"Kopi\",\"harga\":6000,\"stok\":50}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/menus/10"))
                .andExpect(jsonPath("$.status.responseCode").value(201))
                .andExpect(jsonPath("$.data.id").value(10));
    }

    @Test
    void createMenuShouldReturnBadRequestOnBeanValidationFailure() throws Exception {
        mockMvc.perform(post("/api/v1/menus")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nama\":\"\",\"harga\":-100,\"stok\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors.nama").exists());
    }

    @Test
    void getByIdShouldReturnNotFoundWhenMissing() throws Exception {
        when(menuService.getMenuById(99L)).thenThrow(new ResourceNotFoundException("Menu dengan id 99 tidak ditemukan"));

        mockMvc.perform(get("/api/v1/menus/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Menu dengan id 99 tidak ditemukan"));
    }
}
