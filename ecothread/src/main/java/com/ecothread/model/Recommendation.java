package com.ecothread.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "recommendations")
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long flaggedSupplierId;

    private Long recommendedSupplierId;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(name = "ranking")
    private int ranking;
}