package com.ecothread.repository;

import com.ecothread.model.EcoScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EcoScoreRepository extends JpaRepository<EcoScore, Long> {

    List<EcoScore> findBySupplierId(Long supplierId);

    List<EcoScore> findByMonth(String month);
}