package com.ecothread.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "suppliers")
public class Supplier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String productName;
    private String categoryName;
    private String departmentName;
    private String orderId;
    private String orderDate;
    private String shippingDate;
    private String orderStatus;
    private String deliveryStatus;
    private String shippingMode;
    private String orderRegion;
    private String orderCountry;
    private String market;
    private int daysForShipmentScheduled;
    private int daysForShippingReal;
    private int orderItemQuantity;
    private double sales;
    private double orderItemTotal;
    private String supplierId;
    private String username;
    private double energyUsed;
    private double fuelUsed;
    private double transportDistance;
    private String transportMode;
    private String packagingMaterial;
    private double packagingQuantity;
    private double wasteGenerated;
    private double reliabilityScore;
    private String month;
    private double electricityEmission;
    private double fuelEmission;
    private double transportEmission;
    private double packagingEmission;
    private double wasteEmission;
    private double totalEmission;
    private double ecoScore;
    private double scoreLastMonth;
    private int carbonCredits;
    private String riskStatus;
    private String esgStatus;

    @Column(columnDefinition = "TEXT")
    private String recommendation;

    @Column(columnDefinition = "TEXT")
    private String improvementPlan;

    @Column(columnDefinition = "TEXT")
    private String report;
}