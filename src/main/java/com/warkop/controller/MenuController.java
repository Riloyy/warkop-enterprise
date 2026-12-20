package com.warkop.controller;

import com.warkop.dto.MenuRequest;
import com.warkop.dto.MenuResponse;
import com.warkop.dto.PageResponse;
import com.warkop.entity.Menu;
import com.warkop.model.ApiResponse;
import com.warkop.service.MenuService;
import com.warkop.service.ServiceException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/menus")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<MenuResponse>>> getMenus(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 500),
                Sort.by(Sort.Direction.ASC, "id"));
        Page<MenuResponse> result = menuService.getMenuPage(pageable).map(MenuResponse::from);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MenuResponse>> getMenuById(@PathVariable Long id) throws ServiceException {
        Menu menu = menuService.getMenuById(id);
        return ResponseEntity.ok(ApiResponse.ok(MenuResponse.from(menu)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MenuResponse>> createMenu(@Valid @RequestBody MenuRequest request) throws ServiceException {
        Menu entity = toEntity(request);
        Menu saved = menuService.saveMenu(entity);
        MenuResponse response = MenuResponse.from(saved);
        URI location = saved != null && saved.getId() != null
                ? URI.create("/api/v1/menus/" + saved.getId())
                : URI.create("/api/v1/menus");
        return ResponseEntity.created(location).body(ApiResponse.created(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MenuResponse>> updateMenu(
            @PathVariable Long id,
            @Valid @RequestBody MenuRequest request) throws ServiceException {
        Menu updated = menuService.updateMenu(id, toEntity(request));
        return ResponseEntity.ok(ApiResponse.ok("Menu berhasil diperbarui", MenuResponse.from(updated)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMenuById(@PathVariable Long id) throws ServiceException {
        menuService.deleteMenuById(id);
        return ResponseEntity.ok(ApiResponse.message(HttpStatus.OK, "Menu berhasil dihapus"));
    }

    private Menu toEntity(MenuRequest request) {
        Menu menu = new Menu();
        menu.setNama(request.nama().trim());
        menu.setKategori(request.kategori());
        menu.setHarga(request.harga());
        menu.setStok(request.stok());
        return menu;
    }
}
