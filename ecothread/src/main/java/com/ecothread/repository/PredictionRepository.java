package com.ecothread.repository;

import com.ecothread.model.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    List<Prediction> findBySupplierId(Long supplierId);

    List<Prediction> findByRiskLevel(String riskLevel);

    List<Prediction> findByPredictedMonth(String month);
}