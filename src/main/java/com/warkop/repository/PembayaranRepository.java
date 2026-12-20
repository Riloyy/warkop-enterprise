package com.warkop.repository;

import com.warkop.entity.Pembayaran;
import com.warkop.entity.enums.JenisPesanan;
import com.warkop.entity.enums.MetodePembayaran;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PembayaranRepository extends JpaRepository<Pembayaran, Long> {
    List<Pembayaran> findByJenisPesananAndPesananId(JenisPesanan jenisPesanan, Long pesananId);

    Page<Pembayaran> findByMetodePembayaran(MetodePembayaran metodePembayaran, Pageable pageable);

    long countByMetodePembayaran(MetodePembayaran metodePembayaran);

    @Query("SELECT COALESCE(SUM(p.totalTagihan), 0) FROM Pembayaran p")
    BigDecimal sumTotalTagihan();

    @Query("SELECT COALESCE(SUM(p.totalTagihan), 0) FROM Pembayaran p WHERE p.metodePembayaran = :metode")
    BigDecimal sumTotalTagihanByMetode(@Param("metode") MetodePembayaran metode);
}
