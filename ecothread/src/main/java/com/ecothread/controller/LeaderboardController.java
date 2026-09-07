package com.ecothread.controller;

import com.ecothread.model.Supplier;
import com.ecothread.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/manager")
public class LeaderboardController {

    @Autowired
    private SupplierRepository supplierRepository;

    @GetMapping("/leaderboard")
    public String leaderboard(Model model) {

        // Sort by eco score descending
        List<Supplier> ranked = supplierRepository
                .findAll()
                .stream()
                .sorted(Comparator.comparingDouble(
                        Supplier::getEcoScore).reversed())
                .toList();

        // Stats
        long excellent = ranked.stream()
                .filter(s -> s.getEcoScore() >= 80)
                .count();

        long highRisk = ranked.stream()
                .filter(s -> s.getEcoScore() < 40)
                .count();

        double avg = ranked.stream()
                .mapToDouble(Supplier::getEcoScore)
                .average()
                .orElse(0.0);

        model.addAttribute("suppliers", ranked);
        model.addAttribute("excellent", excellent);
        model.addAttribute("highRisk", highRisk);
        model.addAttribute("avgScore",
                String.format("%.1f", avg));

        return "leaderboard";
    }
}