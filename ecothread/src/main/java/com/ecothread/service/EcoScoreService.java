package com.ecothread.service;

import com.ecothread.model.EcoScore;
import com.ecothread.model.Supplier;
import com.ecothread.repository.EcoScoreRepository;
import com.ecothread.repository.SupplierRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@DependsOn({"dataLoader", "emissionCalculatorService"})
public class EcoScoreService {

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private EcoScoreRepository ecoScoreRepository;

    @PostConstruct
    public void calculateAllEcoScores() {

        if (ecoScoreRepository.count() > 0) {
            System.out.println("Eco scores already calculated. Skipping.");
            return;
        }

        List<Supplier> suppliers = supplierRepository.findAll();

        // Find max total emission for normalization
        double maxEmission = suppliers.stream()
                .mapToDouble(Supplier::getTotalEmission)
                .max()
                .orElse(1.0);

        // Find max reliability for normalization
        double maxReliability = suppliers.stream()
                .mapToDouble(Supplier::getReliabilityScore)
                .max()
                .orElse(1.0);

        for (Supplier s : suppliers) {

            double ecoScore = calculateEcoScore(
                    s, maxEmission, maxReliability);

            // Save to supplier record
            s.setEcoScore(ecoScore);

            // Determine risk status
            if (ecoScore < 40) {
                s.setRiskStatus("HIGH RISK");
            } else if (ecoScore < 60) {
                s.setRiskStatus("MEDIUM RISK");
            } else {
                s.setRiskStatus("LOW RISK");
            }

            supplierRepository.save(s);

            // Save to eco_scores table
            EcoScore score = new EcoScore();
            score.setSupplierId(s.getId());
            score.setScore(ecoScore);
            score.setMonth(s.getMonth());
            score.setBadge(getBadge(ecoScore));
            score.setTrend("STABLE");

            ecoScoreRepository.save(score);
        }

        // Award Green Certified to top scorer
        awardGreenCertified(suppliers);

        System.out.println(
                "Eco Scores calculated for "
                        + suppliers.size() + " suppliers!");
    }

    public double calculateEcoScore(
            Supplier s,
            double maxEmission,
            double maxReliability) {

        // Normalize emission: lower emission = higher score
        double emissionScore = maxEmission > 0
                ? (1 - (s.getTotalEmission() / maxEmission)) * 100
                : 50;

        // Reliability score
        double reliabilityScore =
                s.getReliabilityScore();

        // Delivery performance: fewer days = better
        double deliveryScore =
                s.getDaysForShippingReal()
                        <= s.getDaysForShipmentScheduled()
                        ? 100 : 50;

        // Packaging score
        double packagingScore =
                getPackagingScore(s.getPackagingMaterial());

        // Waste score: lower waste = better
        double wasteScore =
                s.getWasteGenerated() < 15
                        ? 100
                        : s.getWasteGenerated() < 25
                        ? 70
                        : 40;

        // Weighted Eco Score formula
        double ecoScore =
                (emissionScore * 0.40)
                        + (reliabilityScore * 0.25)
                        + (deliveryScore * 0.15)
                        + (packagingScore * 0.10)
                        + (wasteScore * 0.10);

        // Clamp between 0 and 100
        return Math.min(100,
                Math.max(0, ecoScore));
    }

    private double getPackagingScore(String material) {

        if (material == null) return 30;

        return switch (material.toLowerCase()) {
            case "recyclable" -> 100;
            case "paper" -> 80;
            case "cardboard" -> 60;
            default -> 30;
        };
    }

    private String getBadge(double score) {

        if (score >= 80) return "EXCELLENT";
        if (score >= 60) return "GOOD";
        if (score >= 40) return "MODERATE";

        return "HIGH RISK";
    }

    private void awardGreenCertified(
            List<Supplier> suppliers) {

        suppliers.stream()
                .max(Comparator.comparingDouble(
                        Supplier::getEcoScore))
                .ifPresent(top -> {

                    top.setRiskStatus("GREEN CERTIFIED");
                    supplierRepository.save(top);

                    System.out.println(
                            "Green Certified: "
                                    + top.getSupplierId()
                                    + " with score: "
                                    + String.format("%.2f",
                                    top.getEcoScore()));
                });
    }
}