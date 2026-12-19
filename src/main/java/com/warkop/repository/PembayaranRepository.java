package com.warkop.repository;

import com.warkop.entity.Pembayaran;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PembayaranRepository extends JpaRepository<Pembayaran, Long> {
    List<Pembayaran> findByJenisPesananAndPesananId(String jenisPesanan, Long pesananId);
}
