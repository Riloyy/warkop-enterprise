package com.warkop.repository;

import com.warkop.entity.PesananTakeawayDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PesananTakeawayDetailRepository extends JpaRepository<PesananTakeawayDetail, Long> {
}
