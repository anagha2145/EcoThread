package com.ecothread.repository;

import com.ecothread.model.EmissionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmissionResultRepository extends JpaRepository<EmissionResult, Long> {
}