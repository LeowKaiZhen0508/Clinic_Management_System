package manager;

import customizeADT.CustomizeADT;
import dao.MedicineDAO;
import entity_implementation.Medicine;
import entity_interface.MedicineInterface;
import java.util.Comparator;
import manager_interface.MedicineManagerInterface;

public class MedicineManager implements MedicineManagerInterface {
    private CustomizeADT<String, MedicineInterface, MedicineInterface> medicineADT;
    private MedicineDAO medicineDAO;

    public MedicineManager() {
        medicineDAO = new MedicineDAO();
        
        // Always initialize with default medicines first
        medicineADT = initializeDefaultMedicines();
        
        // Try to load from file, but if it fails, we still have the defaults
        try {
            CustomizeADT<String, MedicineInterface, MedicineInterface> fileMedicines = medicineDAO.loadFromFile();
            if (fileMedicines.size() > 0) {
                medicineADT = fileMedicines;
            } else {
                System.out.println("No medicines in file, using default medicines.");
                // Save defaults to file for next time
                medicineDAO.saveToFile(medicineADT);
            }
        } catch (Exception e) {
            System.out.println("Error loading from file, using default medicines: " + e.getMessage());
        }
    }

    private CustomizeADT<String, MedicineInterface, MedicineInterface> initializeDefaultMedicines() {
        CustomizeADT<String, MedicineInterface, MedicineInterface> medicines = new CustomizeADT<>();
        
        // Pre-load common medicines
        medicines.put("MED0001", new Medicine("MED0001", "Paracetamol", "Pain reliever and fever reducer", 5.50, 100, 20, "Painkiller"));
        medicines.put("MED0002", new Medicine("MED0002", "Amoxicillin", "Antibiotic for bacterial infections", 12.80, 50, 15, "Antibiotic"));
        medicines.put("MED0003", new Medicine("MED0003", "Vitamin C", "Immune system support", 8.20, 200, 30, "Vitamin"));
        medicines.put("MED0004", new Medicine("MED0004", "Loratadine", "Antihistamine for allergies", 7.90, 75, 25, "Antihistamine"));
        medicines.put("MED0005", new Medicine("MED0005", "Metformin", "Diabetes medication", 15.30, 60, 20, "Diabetes"));
        medicines.put("MED0006", new Medicine("MED0006", "Aspirin", "Blood thinner and pain reliever", 6.40, 120, 40, "Painkiller"));
        medicines.put("MED0007", new Medicine("MED0007", "Omeprazole", "Acid reflux medication", 9.70, 80, 25, "Digestive"));
        medicines.put("MED0008", new Medicine("MED0008", "Atorvastatin", "Cholesterol medication", 18.50, 45, 15, "Cardiovascular"));
        
        return medicines;
    }

    @Override
    public MedicineInterface getMedicine(String medicineId) {
        MedicineInterface medicine = medicineADT.get(medicineId);
        if (medicine == null) {
            System.out.println("Medicine with ID " + medicineId + " not found!");
        }
        return medicine;
    }

    @Override
    public boolean updateStock(String medicineId, int quantityChange) {
        MedicineInterface medicine = medicineADT.get(medicineId);
        if (medicine == null) {
            System.out.println("Medicine with ID " + medicineId + " not found!");
            return false;
        }
        
        Medicine med = (Medicine) medicine;
        int newQuantity = med.getQuantityInStock() + quantityChange;
        if (newQuantity < 0) {
            System.out.println("Not enough stock! Current: " + med.getQuantityInStock() + ", Required: " + (-quantityChange));
            return false; // Not enough stock
        }
        
        med.setQuantityInStock(newQuantity);
        
        // Try to save to file, but don't fail if it doesn't work
        try {
            medicineDAO.saveToFile(medicineADT);
        } catch (Exception e) {
            System.out.println("Warning: Could not save to file, but stock was updated in memory: " + e.getMessage());
        }
        return true;
    }

    @Override
    public boolean checkStock(String medicineId, int requiredQuantity) {
        MedicineInterface medicine = medicineADT.get(medicineId);
        if (medicine == null) {
            System.out.println("Medicine with ID " + medicineId + " not found!");
            return false;
        }
        
        boolean hasStock = medicine.getQuantityInStock() >= requiredQuantity;
        if (!hasStock) {
            System.out.println("Insufficient stock! Available: " + medicine.getQuantityInStock() + ", Required: " + requiredQuantity);
        }
        return hasStock;
    }

    @Override
    public void displayAllMedicines() {
        Object[] keys = medicineADT.keys();
        if (keys.length == 0) {
            System.out.println("No medicines in inventory!");
            return;
        }
        
        System.out.println("\n=== MEDICINE INVENTORY ===");
        System.out.printf("%-8s %-15s %-10s %-8s %-15s%n", "ID", "Name", "Price", "Stock", "Category");
        System.out.println("------------------------------------------------------------");
        
        for (Object key : keys) {
            MedicineInterface medicine = medicineADT.get((String) key);
            System.out.printf("%-8s %-15s RM%-9.2f %-8d %-15s%n",
                medicine.getMedicineId(),
                medicine.getName(),
                medicine.getPrice(),
                medicine.getQuantityInStock(),
                medicine.getCategory()
            );
        }
    }

    @Override
    public void displayLowStockMedicines() {
        Object[] keys = medicineADT.keys();
        System.out.println("\n=== LOW STOCK ALERT ===");
        boolean hasLowStock = false;
        
        for (Object key : keys) {
            MedicineInterface medicine = medicineADT.get((String) key);
            if (medicine.getQuantityInStock() <= medicine.getReorderLevel()) {
                System.out.printf("%s (%s) - Only %d left! Reorder level: %d%n",
                    medicine.getName(),
                    medicine.getMedicineId(),
                    medicine.getQuantityInStock(),
                    medicine.getReorderLevel()
                );
                hasLowStock = true;
            }
        }
        
        if (!hasLowStock) {
            System.out.println("All medicines have sufficient stock.");
        }
    }

    @Override
    public int getMedicineCount() {
        return medicineADT.size();
    }
    
    // Helper method to verify medicines are loaded
    public void verifyMedicinesLoaded() {
        System.out.println("\n=== VERIFYING MEDICINES ===");
        System.out.println("Total medicines: " + medicineADT.size());
        
        Object[] keys = medicineADT.keys();
        for (Object key : keys) {
            MedicineInterface medicine = medicineADT.get((String) key);
            System.out.println(medicine.getMedicineId() + " - " + medicine.getName() + " (" + medicine.getQuantityInStock() + " in stock)");
        }
    }
    
    @Override
    public String getMedicineName(String medicineId) {
        MedicineInterface medicine = getMedicine(medicineId);
        return (medicine != null) ? medicine.getName() : null;
    }
    
    public void displaySortedById() {
        sortMedicinesById();
        displayAllMedicines(); // Now prints in ID order
    }

    public void displaySortedByName() {
        sortMedicinesByName();
        displayAllMedicines(); // Now prints in name order
    }

    public void displaySortedByPrice() {
        sortMedicinesByPrice();
        displayAllMedicines(); // Now prints in price order
    }

    public void displaySortedByStock() {
        sortMedicinesByStock();
        displayAllMedicines(); // Now prints in stock order
    }
    
     public void sortMedicinesById() {
        medicineADT.sortMapByValue(Comparator.comparing(MedicineInterface::getMedicineId));
    }

    public void sortMedicinesByName() {
        medicineADT.sortMapByValue(Comparator.comparing(MedicineInterface::getName));
    }

    public void sortMedicinesByPrice() {
        medicineADT.sortMapByValue(Comparator.comparingDouble(MedicineInterface::getPrice));
    }

    public void sortMedicinesByStock() {
        medicineADT.sortMapByValue(Comparator.comparingInt(MedicineInterface::getQuantityInStock));
    }
    
}