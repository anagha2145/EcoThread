package com.ecothread.service;

import com.ecothread.model.EmissionFactor;
import com.ecothread.model.EmissionResult;
import com.ecothread.model.Supplier;
import com.ecothread.repository.EmissionFactorRepository;
import com.ecothread.repository.EmissionResultRepository;
import com.ecothread.repository.SupplierRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service("emissionCalculatorService")
@DependsOn("dataLoader")
public class EmissionCalculatorService {

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private EmissionFactorRepository emissionFactorRepository;

    @Autowired
    private EmissionResultRepository emissionResultRepository;

    @PostConstruct
    public void calculateAllEmissions() {

        // Always force recalculate
        emissionResultRepository.deleteAll();

        List<Supplier> suppliers = supplierRepository.findAll();

        if (suppliers.isEmpty()) {
            System.out.println(" No suppliers found!");
            return;
        }

        System.out.println("Starting emission calculation for "
                + suppliers.size() + " suppliers...");

        int count = 0;

        for (Supplier s : suppliers) {

            try {

                // Get factors from DB
                double elecF = getFactor("Electricity");
                double dieselF = getFactor("Diesel");
                double transF = getTransportFactor(s.getTransportMode());
                double packF = getPackagingFactor(s.getPackagingMaterial());
                double wasteF = getFactor("Waste");

                // Calculate each component
                double elecEm = s.getEnergyUsed() * elecF;
                double fuelEm = s.getFuelUsed() * dieselF;
                double transEm = s.getTransportDistance() * transF;
                double packEm = s.getPackagingQuantity() * packF;
                double wasteEm = s.getWasteGenerated() * wasteF;

                double totalEm = elecEm
                        + fuelEm
                        + transEm
                        + packEm
                        + wasteEm;

                // Update supplier fields
                s.setElectricityEmission(elecEm);
                s.setFuelEmission(fuelEm);
                s.setTransportEmission(transEm);
                s.setPackagingEmission(packEm);
                s.setWasteEmission(wasteEm);
                s.setTotalEmission(totalEm);

                // Save supplier with emissions
                supplierRepository.save(s);

                // Save to emission_results table
                EmissionResult result = new EmissionResult();

                result.setSupplierId(s.getId());
                result.setMonth(s.getMonth());
                result.setElectricityEmission(elecEm);
                result.setFuelEmission(fuelEm);
                result.setTransportEmission(transEm);
                result.setPackagingEmission(packEm);
                result.setWasteEmission(wasteEm);
                result.setTotalEmission(totalEm);

                emissionResultRepository.save(result);

                count++;

                // Log first 3 to verify
                if (count <= 3) {
                    System.out.println(
                            "Supplier " + s.getSupplierId()
                                    + " → total: " + totalEm);
                }

            } catch (Exception e) {

                System.out.println(
                        "Error for supplier "
                                + s.getId()
                                + ": "
                                + e.getMessage());
            }
        }

        System.out.println(
                " Emissions calculated for "
                        + count + " suppliers!");
    }

    private double getFactor(String type) {

        Optional<EmissionFactor> ef =
                emissionFactorRepository.findByActivityType(type);

        double factor = ef.map(
                EmissionFactor::getFactor
        ).orElse(0.0);

        // Warn if factor is missing
        if (factor == 0.0) {
            System.out.println(
                    " Missing factor for: " + type);
        }

        return factor;
    }

    private double getTransportFactor(String mode) {

        if (mode == null) {
            return getFactor("Road");
        }

        return switch (mode.trim().toLowerCase()) {
            case "rail" -> getFactor("Rail");
            case "air" -> getFactor("Air");
            default -> getFactor("Road");
        };
    }

    private double getPackagingFactor(String material) {

        if (material == null) {
            return getFactor("Plastic");
        }

        return switch (material.trim().toLowerCase()) {
            case "paper" -> getFactor("Paper");
            case "cardboard" -> getFactor("Cardboard");
            case "recyclable" -> getFactor("Recyclable");
            default -> getFactor("Plastic");
        };
    }
}