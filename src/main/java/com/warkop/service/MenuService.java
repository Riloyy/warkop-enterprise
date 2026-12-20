package com.warkop.service;

import com.warkop.entity.Menu;
import com.warkop.repository.MenuRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MenuService {
    private final MenuRepository menuRepository;

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Transactional(readOnly = true)
    public List<Menu> getAllMenu() {
        return menuRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Menu> getMenuPage(Pageable pageable) {
        return menuRepository.findAll(pageable);
    }

    @Transactional(rollbackFor = ServiceException.class)
    public Menu saveMenu(Menu menu) throws ServiceException {
        validate(menu);
        return menuRepository.save(menu);
    }

    @Transactional(readOnly = true)
    public Menu getMenuById(Long id) throws ServiceException {
        return menuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu dengan id " + id + " tidak ditemukan"));
    }

    @Transactional(rollbackFor = ServiceException.class)
    public Menu updateMenu(Long id, Menu menu) throws ServiceException {
        validate(menu);
        Menu existing = getMenuById(id);
        existing.setNama(menu.getNama().trim());
        existing.setKategori(menu.getKategori());
        existing.setHarga(menu.getHarga());
        existing.setStok(menu.getStok());
        return menuRepository.save(existing);
    }

    @Transactional(rollbackFor = ServiceException.class)
    public void deleteMenuById(Long id) throws ServiceException {
        if (!menuRepository.existsById(id)) {
            throw new ResourceNotFoundException("Menu dengan id " + id + " tidak ditemukan");
        }
        try {
            menuRepository.deleteById(id);
            menuRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new BusinessConflictException("Menu tidak dapat dihapus karena masih digunakan pada transaksi pesanan");
        }
    }

    private void validate(Menu menu) throws ServiceException {
        if (menu.getNama() == null || menu.getNama().trim().isEmpty()) {
            throw new ServiceException("Nama menu tidak boleh kosong");
        }
        if (menu.getHarga() == null || menu.getHarga().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("Harga menu harus lebih dari 0");
        }
        if (menu.getStok() == null || menu.getStok() < 0) {
            throw new ServiceException("Stok menu tidak boleh negatif");
        }
    }
}
