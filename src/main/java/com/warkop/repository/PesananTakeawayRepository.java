package com.warkop.repository;

import com.warkop.entity.PesananTakeaway;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PesananTakeawayRepository extends JpaRepository<PesananTakeaway, Long> {
}
