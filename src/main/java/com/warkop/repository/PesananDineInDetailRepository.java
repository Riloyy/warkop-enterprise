package com.warkop.repository;

import com.warkop.entity.PesananDineInDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PesananDineInDetailRepository extends JpaRepository<PesananDineInDetail, Long> {
}
