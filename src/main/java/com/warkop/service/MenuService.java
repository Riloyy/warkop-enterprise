package com.warkop.service;

import com.warkop.entity.Menu;
import com.warkop.repository.MenuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuService {
    @Autowired
    private MenuRepository menuRepository;

    public List<Menu> getAllMenu() {
        return menuRepository.findAll();
    }

    public void saveMenu(Menu menu) throws ServiceException {
        validate(menu);
        menuRepository.save(menu);
    }

    public Menu getMenuById(Long id) throws ServiceException {
        return menuRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Menu dengan id " + id + " tidak ditemukan"));
    }

    public void updateMenu(Long id, Menu menu) throws ServiceException {
        validate(menu);
        Menu existing = getMenuById(id);
        menu.setId(existing.getId());
        menuRepository.save(menu);
    }

    public void deleteMenuById(Long id) throws ServiceException {
        if (!menuRepository.existsById(id)) {
            throw new ServiceException("Menu dengan id " + id + " tidak ditemukan");
        }
        try {
            menuRepository.deleteById(id);
            menuRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Menu tidak dapat dihapus karena masih digunakan pada transaksi pesanan");
        }
    }

    private void validate(Menu menu) throws ServiceException {
        if (menu.getNama() == null || menu.getNama().trim().isEmpty()) {
            throw new ServiceException("Nama menu tidak boleh kosong");
        }
        if (menu.getHarga() == null || menu.getHarga() <= 0) {
            throw new ServiceException("Harga menu harus lebih dari 0");
        }
        if (menu.getStok() == null || menu.getStok() < 0) {
            throw new ServiceException("Stok menu tidak boleh negatif");
        }
    }
}
