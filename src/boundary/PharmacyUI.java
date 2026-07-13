package boundary;

import manager.MedicineManager;
import manager.PrescriptionManager;
import java.util.Scanner;

public class PharmacyUI {
    private final Scanner scanner;
    private final MedicineManager medicineManager;
    private final PrescriptionManager prescriptionManager;

    public PharmacyUI(MedicineManager medicineManager, PrescriptionManager prescriptionManager, Scanner scanner) {
        this.medicineManager = medicineManager;
        this.prescriptionManager = prescriptionManager;
        this.scanner = scanner;
    }

    public void start() {
    // Immediately test if medicines are loaded
    System.out.println("=== PHARMACY SYSTEM STARTING ===");
    medicineManager.verifyMedicinesLoaded();
    
    int choice;
    do {
        choice = getMenuChoice();
        switch (choice) {
            case 1 -> viewMedicineStock();
            case 2 -> viewLowStock();
            case 3 -> viewPendingPrescriptions();
            case 4 -> viewDispensedPrescriptions();
            case 5 -> createNewPrescription();
            case 6 -> dispenseMedicine();
            case 0 -> System.out.println("Returning to Main Menu...");
            default -> System.out.println("Invalid choice!");
        }
    } while (choice != 0);
}

    private int getMenuChoice() {
        System.out.println("");
        System.out.println("1. View Medicine Stock");
        System.out.println("2. View Low Stock Alerts");
        System.out.println("3. View Pending Prescriptions");
        System.out.println("4. View Dispensed Prescriptions");
        System.out.println("5. Create New Prescription");
        System.out.println("6. Dispense Medicine");
        System.out.println("0. Return to Main Menu");
        System.out.print("Enter your choice: ");
        
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void dispenseMedicine() {
        System.out.println("\n=== DISPENSE MEDICINE ===");
        System.out.println("Enter '-1' at any time to cancel");
        
        // Show pending prescriptions first
        prescriptionManager.displayPendingPrescriptions();
        System.out.println();

        String prescriptionId = null;
        while (true) {
            System.out.print("Enter Prescription ID: ");
            prescriptionId = scanner.nextLine().trim();
            
            if (prescriptionId.equals("-1")) {
                return;
            }
            
            if (prescriptionId.isEmpty()) {
                System.out.println("Please enter a valid prescription ID.");
                continue;
            }
            
            if (!prescriptionManager.prescriptionExists(prescriptionId)) {
                System.out.println("Prescription ID does not exist. Please try again.");
                continue;
            }
            
            break;
        }

        if (prescriptionManager.dispenseMedicine(prescriptionId)) {
            System.out.println("Medicine dispensed successfully!");
        } else {
            System.out.println("Failed to dispense medicine. Please check:");
            System.out.println("   - Prescription ID exists");
            System.out.println("   - Medicine is in stock");
            System.out.println("   - Prescription not already dispensed");
        }
    }

    private void createNewPrescription() {
    System.out.println("\n=== CREATE NEW PRESCRIPTION ===");
    System.out.println("Enter '-1' at any time to cancel");
    
    // Show available medicines first
    medicineManager.displayAllMedicines();
    System.out.println();
    
    String doctorId, patientId, medicineId, dosage;
    int quantity;
    
    // Get doctor ID
    while (true) {
        System.out.print("Enter Doctor ID: ");
        doctorId = scanner.nextLine().trim();
        if (doctorId.equals("-1")) return;
        if (!doctorId.isEmpty()) break;
        System.out.println("Please enter a valid Doctor ID.");
    }
    
    // Get patient ID
    while (true) {
        System.out.print("Enter Patient ID: ");
        patientId = scanner.nextLine().trim();
        if (patientId.equals("-1")) return;
        if (!patientId.isEmpty()) break;
        System.out.println("Please enter a valid Patient ID.");
    }
    
    // Get medicine ID
    while (true) {
        System.out.print("Enter Medicine ID: ");
        medicineId = scanner.nextLine().trim();
        if (medicineId.equals("-1")) return;
        if (!medicineId.isEmpty() && medicineManager.getMedicine(medicineId) != null) break;
        System.out.println("Please enter a valid Medicine ID.");
    }
    
    // Get quantity
    while (true) {
        System.out.print("Enter Quantity: ");
        String input = scanner.nextLine().trim();
        if (input.equals("-1")) return;
        try {
            quantity = Integer.parseInt(input);
            if (quantity > 0) break;
            System.out.println("Please enter a positive quantity.");
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
    
    // Get dosage
    while (true) {
        System.out.print("Enter Dosage Instructions: ");
        dosage = scanner.nextLine().trim();
        if (dosage.equals("-1")) return;
        if (!dosage.isEmpty()) break;
        System.out.println("Please enter dosage instructions.");
    }
    

    String prescriptionId = prescriptionManager.createPrescription(doctorId, patientId, medicineId, quantity, dosage);
    if (prescriptionId != null) {
        System.out.println("Prescription created successfully!");
        System.out.println("Prescription ID: " + prescriptionId);
        System.out.println("Please provide this ID to the patient for medicine dispensing.");
    } else {
        System.out.println("Failed to create prescription.");
        }
    }

    private void viewMedicineStock() {
        medicineManager.displayAllMedicines();
    }

    private void viewLowStock() {
        medicineManager.displayLowStockMedicines();
    }

    private void viewPendingPrescriptions() {
        prescriptionManager.displayPendingPrescriptions();
    }

    private void viewDispensedPrescriptions() {
        prescriptionManager.displayDispensedPrescriptions();
    }
}