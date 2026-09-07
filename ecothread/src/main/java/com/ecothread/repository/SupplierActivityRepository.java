package com.ecothread.repository;

import com.ecothread.model.SupplierActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupplierActivityRepository extends JpaRepository<SupplierActivity, Long> {
}