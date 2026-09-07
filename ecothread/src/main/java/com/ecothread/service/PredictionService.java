package com.ecothread.service;

import com.ecothread.model.Prediction;
import com.ecothread.model.Supplier;
import com.ecothread.repository.PredictionRepository;
import com.ecothread.repository.SupplierRepository;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service("predictionService")
@DependsOn({
        "dataLoader",
        "emissionCalculatorService",
        "ecoScoreService"
})
public class PredictionService {

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private PredictionRepository predictionRepository;

    private static final String[] MONTHS = {
            "Jan-2026",
            "Feb-2026",
            "Mar-2026",
            "Apr-2026"
    };

    private static final String[] FORECAST = {
            "May-2026",
            "Jun-2026",
            "Jul-2026"
    };

    @PostConstruct
    public void generatePredictions() {

        if (predictionRepository.count() > 0) {
            System.out.println("Predictions already generated.");
            return;
        }

        Map<String, List<Supplier>> grouped =
                supplierRepository.findAll()
                        .stream()
                        .filter(s -> s.getSupplierId() != null)
                        .collect(Collectors.groupingBy(
                                Supplier::getSupplierId
                        ));

        int totalPredictions = 0;

        for (Map.Entry<String, List<Supplier>> entry
                : grouped.entrySet()) {

            List<Supplier> monthlyRecords =
                    entry.getValue();

            monthlyRecords.sort(
                    Comparator.comparingInt(
                            s -> getMonthIndex(
                                    s.getMonth()
                            )
                    )
            );

            double[] emissions =
                    monthlyRecords.stream()
                            .mapToDouble(
                                    Supplier::getTotalEmission
                            )
                            .toArray();

            if (emissions.length == 0) {
                continue;
            }

            double movingAvg =
                    calculateMovingAverage(emissions);

            double slope =
                    calculateTrend(emissions);

            String trendDir;

            if (slope > 50) {
                trendDir = "RISING";
            } else if (slope < -50) {
                trendDir = "FALLING";
            } else {
                trendDir = "STABLE";
            }

            double currentEmission =
                    emissions[emissions.length - 1];

            double threshold =
                    calculateThreshold(emissions);

            Supplier representative =
                    monthlyRecords.get(
                            monthlyRecords.size() - 1
                    );

            for (int i = 0;
                 i < FORECAST.length;
                 i++) {

                double predicted =
                        movingAvg + (slope * (i + 1));

                predicted = Math.max(0, predicted);

                String risk;

                if (predicted > threshold * 1.2) {
                    risk = "HIGH";
                } else if (predicted > threshold) {
                    risk = "MEDIUM";
                } else {
                    risk = "LOW";
                }

                Prediction p = new Prediction();

                p.setSupplierId(
                        representative.getId()
                );

                p.setSupplierName(
                        representative.getSupplierId()
                );

                p.setPredictedMonth(
                        FORECAST[i]
                );

                p.setPredictedEmission(
                        predicted
                );

                p.setCurrentEmission(
                        currentEmission
                );

                p.setRiskLevel(
                        risk
                );

                p.setTrend(
                        trendDir
                );

                predictionRepository.save(p);

                totalPredictions++;
            }
        }

        System.out.println(
                "Predictions generated: "
                        + totalPredictions
        );
    }

    private double calculateMovingAverage(
            double[] values) {

        if (values.length == 0) {
            return 0;
        }

        double sum = 0;

        for (double v : values) {
            sum += v;
        }

        return sum / values.length;
    }

    private double calculateTrend(
            double[] values) {

        int n = values.length;

        if (n < 2) {
            return 0;
        }

        double sumX = 0;
        double sumY = 0;
        double sumXY = 0;
        double sumX2 = 0;

        for (int i = 0; i < n; i++) {

            sumX += i;
            sumY += values[i];
            sumXY += i * values[i];
            sumX2 += i * i;
        }

        double denom =
                n * sumX2 - sumX * sumX;

        if (denom == 0) {
            return 0;
        }

        return (n * sumXY - sumX * sumY)
                / denom;
    }

    private double calculateThreshold(
            double[] values) {

        double mean =
                calculateMovingAverage(values);

        double variance = 0;

        for (double v : values) {
            variance += Math.pow(
                    v - mean,
                    2
            );
        }

        double stdDev =
                Math.sqrt(
                        variance / values.length
                );

        return mean + stdDev;
    }

    private int getMonthIndex(
            String month) {

        if (month == null) {
            return 99;
        }

        return switch (month) {

            case "Jan-2026" -> 0;

            case "Feb-2026" -> 1;

            case "Mar-2026" -> 2;

            case "Apr-2026" -> 3;

            default -> 99;
        };
    }

    public List<Prediction> getHighRiskPredictions() {

        return predictionRepository
                .findByRiskLevel("HIGH");
    }

    public List<Prediction> getPredictionsForMonth(
            String month) {

        return predictionRepository
                .findByPredictedMonth(month);
    }
}