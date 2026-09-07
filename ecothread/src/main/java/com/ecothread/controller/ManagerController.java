package com.ecothread.controller;

import com.ecothread.model.Supplier;
import com.ecothread.repository.EmissionResultRepository;
import com.ecothread.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/manager")
public class ManagerController {

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private EmissionResultRepository emissionResultRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        List<Supplier> suppliers =
                supplierRepository.findAll();

        long total = suppliers.size();

        long highRisk = suppliers.stream()
                .filter(s -> "HIGH RISK".equals(
                        s.getRiskStatus()))
                .count();

        long greenCertified = suppliers.stream()
                .filter(s -> "GREEN CERTIFIED".equals(
                        s.getRiskStatus()))
                .count();

        double avgEmission = suppliers.stream()
                .mapToDouble(Supplier::getTotalEmission)
                .average()
                .orElse(0.0);

        double avgEcoScore = suppliers.stream()
                .mapToDouble(Supplier::getEcoScore)
                .average()
                .orElse(0.0);

        model.addAttribute("suppliers", suppliers);
        model.addAttribute("total", total);
        model.addAttribute("highRisk", highRisk);
        model.addAttribute("greenCertified",
                greenCertified);

        model.addAttribute("avgEmission",
                String.format("%.2f", avgEmission));

        model.addAttribute("avgEcoScore",
                String.format("%.1f", avgEcoScore));

        return "manager-dashboard";
    }

    @GetMapping("/emissions")
    public String emissionDetail(
            @RequestParam("id") Long id,
            Model model) {

        Optional<Supplier> supplierOpt =
                supplierRepository.findById(id);

        if (supplierOpt.isPresent()) {

            model.addAttribute(
                    "supplier",
                    supplierOpt.get()
            );

        } else {

            model.addAttribute(
                    "error",
                    "Supplier not found with id: " + id
            );
        }

        return "emission-detail";
    }
}