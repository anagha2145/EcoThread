package com.ecothread.service;

import com.ecothread.model.Supplier;
import com.ecothread.repository.SupplierRepository;
import com.opencsv.CSVReader;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStreamReader;
import java.util.Objects;

@Service("dataLoader")
public class DataLoader {

    @Autowired
    private SupplierRepository supplierRepository;

    @PostConstruct
    public void loadData() {
        if (supplierRepository.count() > 0) {
            System.out.println("Data already loaded. Skipping.");
            return;
        }

        try (CSVReader reader = new CSVReader(new InputStreamReader(
                Objects.requireNonNull(getClass().getResourceAsStream("/suppliers.csv"))))) {

            reader.readNext(); // skip header row
            String[] line;
            int count = 0; // must be BEFORE the while loop

            while ((line = reader.readNext()) != null) {
                try {
                    Supplier s = new Supplier();

                    s.setDaysForShippingReal(parseInt(line[0]));
                    s.setDaysForShipmentScheduled(parseInt(line[1]));
                    s.setOrderStatus(line[2].trim());
                    s.setCategoryName(line[3].trim());
                    s.setDepartmentName(line[4].trim());
                    s.setMarket(line[5].trim());
                    s.setOrderCountry(line[6].trim());
                    s.setOrderDate(line[7].trim());
                    s.setOrderId(line[8].trim());
                    s.setOrderItemQuantity(parseInt(line[9]));
                    s.setSales(parseDouble(line[10]));
                    s.setOrderItemTotal(parseDouble(line[11]));
                    s.setOrderRegion(line[12].trim());
                    s.setOrderStatus(line[13].trim());
                    s.setProductName(line[14].trim());
                    s.setShippingDate(line[15].trim());
                    s.setShippingMode(line[16].trim());
                    s.setSupplierId(line[17].trim());
                    s.setEnergyUsed(parseDouble(line[18]));
                    s.setFuelUsed(parseDouble(line[19]));
                    s.setTransportDistance(parseDouble(line[20]));
                    s.setTransportMode(line[21].trim());
                    s.setPackagingMaterial(line[22].trim());
                    s.setPackagingQuantity(parseDouble(line[23]));
                    s.setWasteGenerated(parseDouble(line[24]));
                    s.setReliabilityScore(parseDouble(line[25]));
                    s.setMonth(line[26].trim());

                    // Ensure a guaranteed, unique, non-empty supplierId
                    s.setSupplierId("SUP" + String.format("%03d", count + 1));

                    supplierRepository.save(s);
                    count++;
                } catch (Exception rowEx) {
                    System.out.println("Skipping row: " + rowEx.getMessage());
                }
            }
            System.out.println("✅ " + count + " suppliers loaded successfully!");

        } catch (Exception e) {
            System.out.println("❌ Error loading CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private int parseInt(String val) {
        try { return Integer.parseInt(val.trim()); }
        catch (Exception e) { return 0; }
    }

    private double parseDouble(String val) {
        try { return Double.parseDouble(val.trim()); }
        catch (Exception e) { return 0.0; }
    }
}