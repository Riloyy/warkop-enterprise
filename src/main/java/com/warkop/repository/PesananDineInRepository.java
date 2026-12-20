package com.warkop.repository;

import com.warkop.entity.PesananDineIn;
import com.warkop.entity.enums.StatusPembayaran;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PesananDineInRepository extends JpaRepository<PesananDineIn, Long> {

    @EntityGraph(attributePaths = {"pelanggan", "karyawan", "menu", "details", "details.menu"})
    Optional<PesananDineIn> findWithDetailsById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"pelanggan", "karyawan", "menu", "details", "details.menu"})
    @Query("SELECT p FROM PesananDineIn p WHERE p.id = :id")
    Optional<PesananDineIn> findWithDetailsByIdForUpdate(@Param("id") Long id);

    @Query("SELECT p.id FROM PesananDineIn p")
    Page<Long> findPageIds(Pageable pageable);

    @EntityGraph(attributePaths = {"pelanggan", "karyawan", "menu", "details", "details.menu"})
    List<PesananDineIn> findWithDetailsByIdIn(List<Long> ids);

    @EntityGraph(attributePaths = {"pelanggan", "karyawan", "menu"})
    List<PesananDineIn> findTop6ByOrderByIdDesc();

    @Query("SELECT COALESCE(SUM(p.totalHarga), 0) FROM PesananDineIn p WHERE p.statusPembayaran = :status")
    BigDecimal sumTotalHargaByStatus(@Param("status") StatusPembayaran status);

    @Query("SELECT COALESCE(SUM(p.totalHarga), 0) FROM PesananDineIn p WHERE p.statusPembayaran <> :status")
    BigDecimal sumTotalHargaByStatusNot(@Param("status") StatusPembayaran status);

    long countByStatusPembayaranNot(StatusPembayaran status);
}
