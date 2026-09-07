package com.ecothread.controller;

import com.ecothread.model.Prediction;
import com.ecothread.model.Supplier;
import com.ecothread.repository.PredictionRepository;
import com.ecothread.repository.SupplierRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/manager")
public class PredictionController {

    @Autowired
    private PredictionRepository predictionRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @GetMapping("/prediction")
    public String predictionPage(Model model) {

        // Get all predictions
        List<Prediction> all =
                predictionRepository.findAll();

        // High risk predictions for May-2026
        List<Prediction> highRisk = all.stream()
                .filter(p -> "HIGH".equals(p.getRiskLevel())
                        && "May-2026".equals(p.getPredictedMonth()))
                .toList();

        // All May predictions for chart
        List<Prediction> mayPredictions = all.stream()
                .filter(p -> "May-2026".equals(p.getPredictedMonth()))
                .sorted(Comparator.comparingDouble(
                                Prediction::getPredictedEmission)
                        .reversed())
                .limit(20)
                .toList();

        // Summary counts for May
        long highCount = all.stream()
                .filter(p -> "HIGH".equals(p.getRiskLevel())
                        && "May-2026".equals(p.getPredictedMonth()))
                .count();

        long medCount = all.stream()
                .filter(p -> "MEDIUM".equals(p.getRiskLevel())
                        && "May-2026".equals(p.getPredictedMonth()))
                .count();

        long lowCount = all.stream()
                .filter(p -> "LOW".equals(p.getRiskLevel())
                        && "May-2026".equals(p.getPredictedMonth()))
                .count();

        // Chart data - supplier names
        String chartLabels = mayPredictions.stream()
                .map(p -> "\"" + p.getSupplierName() + "\"")
                .collect(Collectors.joining(","));

        // Chart data - predicted emissions
        String chartData = mayPredictions.stream()
                .map(p -> String.format(
                        "%.2f",
                        p.getPredictedEmission()))
                .collect(Collectors.joining(","));

        // Chart colours based on risk
        String chartColors = mayPredictions
                .stream()
                .map(p -> {

                    if ("HIGH".equals(p.getRiskLevel()))
                        return "red";

                    if ("MEDIUM".equals(p.getRiskLevel()))
                        return "orange";

                    return "green";

                })
                .collect(Collectors.joining(","));

        // Add data to model
        model.addAttribute("highRisk", highRisk);

        model.addAttribute("highCount", highCount);

        model.addAttribute("medCount", medCount);

        model.addAttribute("lowCount", lowCount);

        model.addAttribute(
                "mayPredictions",
                mayPredictions);

        model.addAttribute(
                "chartLabels",
                chartLabels);

        model.addAttribute(
                "chartData",
                chartData);

        model.addAttribute(
                "chartColors",
                chartColors);

        return "prediction";
    }
}