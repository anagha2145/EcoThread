package com.ecothread.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "reports")
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long supplierId;
    private String month;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String generatedAt;
}