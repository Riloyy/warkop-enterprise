package com.warkop.repository;

import com.warkop.entity.PesananDineIn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PesananDineInRepository extends JpaRepository<PesananDineIn, Long> {
}
