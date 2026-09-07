package com.ecothread.service;

import com.ecothread.model.Supplier;
import com.ecothread.repository.SupplierRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("esgService")
@DependsOn({"dataLoader", "emissionCalculatorService", "ecoScoreService"})
public class ESGService {

    @Autowired
    private SupplierRepository supplierRepository;

    // ESG thresholds
    private static final double EMISSION_THRESHOLD = 2000.0;
    private static final double WASTE_LIMIT = 20.0;

    @PostConstruct
    public void evaluateAllSuppliers() {

        long alreadyDone = supplierRepository
                .findAll()
                .stream()
                .filter(s -> s.getEsgStatus() != null)
                .count();

        if (alreadyDone > 100) {
            System.out.println("ESG already evaluated. Skipping.");
            return;
        }

        List<Supplier> suppliers = supplierRepository.findAll();

        int compliant = 0;
        int partial = 0;
        int nonCompliant = 0;

        for (Supplier s : suppliers) {

            // Run 4 ESG checks
            boolean envCheck = checkEnvironmental(s);
            boolean packCheck = checkPackaging(s);
            boolean wasteCheck = checkWaste(s);
            boolean transCheck = checkTransport(s);

            int passed = 0;

            if (envCheck) passed++;
            if (packCheck) passed++;
            if (wasteCheck) passed++;
            if (transCheck) passed++;

            // Assign ESG status
            String status;

            if (passed == 4) {
                status = "COMPLIANT";
                compliant++;
            } else if (passed >= 2) {
                status = "PARTIAL";
                partial++;
            } else {
                status = "NON-COMPLIANT";
                nonCompliant++;
            }

            s.setEsgStatus(status);

            // Store individual check results
            String details =
                    "ENV:" + (envCheck ? "PASS" : "FAIL")
                            + "|PACK:" + (packCheck ? "PASS" : "FAIL")
                            + "|WASTE:" + (wasteCheck ? "PASS" : "FAIL")
                            + "|TRANS:" + (transCheck ? "PASS" : "FAIL");

            s.setReport(details);

            supplierRepository.save(s);
        }

        System.out.println("ESG Evaluation complete!");
        System.out.println(
                "Compliant: " + compliant
                        + " | Partial: " + partial
                        + " | Non-Compliant: " + nonCompliant
        );
    }

    // Check 1: Total emission below threshold
    public boolean checkEnvironmental(Supplier s) {
        return s.getTotalEmission() < EMISSION_THRESHOLD;
    }

    // Check 2: Using sustainable packaging
    public boolean checkPackaging(Supplier s) {

        if (s.getPackagingMaterial() == null)
            return false;

        String m = s.getPackagingMaterial().toLowerCase();

        return m.equals("recyclable")
                || m.equals("paper")
                || m.equals("cardboard");
    }

    // Check 3: Waste below industry limit
    public boolean checkWaste(Supplier s) {
        return s.getWasteGenerated() < WASTE_LIMIT;
    }

    // Check 4: Not using air transport
    public boolean checkTransport(Supplier s) {

        if (s.getTransportMode() == null)
            return true;

        return !s.getTransportMode()
                .toLowerCase()
                .equals("air");
    }
}