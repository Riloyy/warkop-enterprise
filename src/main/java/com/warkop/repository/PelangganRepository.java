package com.warkop.repository;

import com.warkop.entity.Pelanggan;
import com.warkop.entity.enums.TipePelanggan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PelangganRepository extends JpaRepository<Pelanggan, Long> {
    long countByTipePelanggan(TipePelanggan tipePelanggan);

    Page<Pelanggan> findByTipePelanggan(TipePelanggan tipePelanggan, Pageable pageable);

    List<Pelanggan> findByNamaIgnoreCase(String nama);
}
