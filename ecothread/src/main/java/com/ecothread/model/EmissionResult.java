package com.ecothread.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "emission_results")
public class EmissionResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long supplierId;
    private String month;
    private double electricityEmission;
    private double fuelEmission;
    private double transportEmission;
    private double packagingEmission;
    private double wasteEmission;
    private double totalEmission;
}