package com.ecothread.controller;

import com.ecothread.model.Supplier;
import com.ecothread.repository.SupplierRepository;
import com.ecothread.service.ESGService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@Controller
@RequestMapping("/manager")
public class ESGController {

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private ESGService esgService;

    @GetMapping("/esg")
    public String esgPage(Model model) {

        List<Supplier> suppliers =
                supplierRepository.findAll();

        // Build ESG detail list
        List<Map<String, Object>> esgDetails =
                new ArrayList<>();

        for (Supplier s : suppliers) {

            Map<String, Object> detail =
                    new LinkedHashMap<>();

            detail.put("supplier", s);

            detail.put("envPass",
                    esgService.checkEnvironmental(s));

            detail.put("packPass",
                    esgService.checkPackaging(s));

            detail.put("wastePass",
                    esgService.checkWaste(s));

            detail.put("transPass",
                    esgService.checkTransport(s));

            esgDetails.add(detail);
        }

        // Summary counts
        long compliant = suppliers.stream()
                .filter(s -> "COMPLIANT".equals(
                        s.getEsgStatus()))
                .count();

        long partial = suppliers.stream()
                .filter(s -> "PARTIAL".equals(
                        s.getEsgStatus()))
                .count();

        long nonCompliant = suppliers.stream()
                .filter(s -> "NON-COMPLIANT".equals(
                        s.getEsgStatus()))
                .count();

        model.addAttribute("esgDetails", esgDetails);
        model.addAttribute("compliant", compliant);
        model.addAttribute("partial", partial);
        model.addAttribute("nonCompliant",
                nonCompliant);

        return "esg";
    }
}