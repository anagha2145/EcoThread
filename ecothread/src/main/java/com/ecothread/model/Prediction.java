package com.ecothread.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "predictions")
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long supplierId;
    private String supplierName;
    private String predictedMonth;
    private double predictedEmission;
    private double currentEmission;
    private String riskLevel;
    private String trend;
}