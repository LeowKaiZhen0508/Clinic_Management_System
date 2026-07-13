package dao;

import customizeADT.CustomizeADT;
import entity_implementation.Medicine;
import entity_interface.MedicineInterface;
import java.io.*;

public class MedicineDAO {
    private final String fileName = "src/data/medicines.txt";
    
    
    private void ensureFileExists() {
        File file = new File(fileName);
        File parentDir = file.getParentFile();
        
        if (!parentDir.exists()) {
            parentDir.mkdirs(); 
        }
        
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                System.out.println("Error creating medicine file: " + e.getMessage());
            }
        }
    }

    public void saveToFile(CustomizeADT<String, MedicineInterface, MedicineInterface> medicineADT) {
        ensureFileExists(); 
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            Object[] keys = medicineADT.keys();
            for (Object key : keys) {
                MedicineInterface medicine = medicineADT.get((String) key);
                writer.write(safe(medicine.getMedicineId()) + "|" +
                            safe(medicine.getName()) + "|" +
                            safe(medicine.getDescription()) + "|" +
                            medicine.getPrice() + "|" +
                            medicine.getQuantityInStock() + "|" +
                            medicine.getReorderLevel() + "|" +
                            safe(medicine.getCategory()));
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving medicines to file: " + e.getMessage());
        }
    }

    private String safe(String s) {
        return s == null ? "" : s.replace("|", " ");
    }

    public CustomizeADT<String, MedicineInterface, MedicineInterface> loadFromFile() {
        ensureFileExists(); 
        CustomizeADT<String, MedicineInterface, MedicineInterface> medicineADT = new CustomizeADT<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\|");
                if (parts.length == 7) {
                    try {
                        Medicine medicine = new Medicine(
                            parts[0], parts[1], parts[2], Double.parseDouble(parts[3]),
                            Integer.parseInt(parts[4]), Integer.parseInt(parts[5]), parts[6]
                        );
                        medicineADT.put(medicine.getMedicineId(), medicine);
                    } catch (NumberFormatException e) {
                        System.out.println("Error parsing medicine data: " + line);
                    }
                } else {
                    System.out.println("Invalid medicine data format: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Medicine file not found. It will be created with default data.");
        } catch (IOException e) {
            System.out.println("Error reading medicine file: " + e.getMessage());
        }

        return medicineADT;
    }
    
    // Method to initialize default medicines and save to file
    public void initializeDefaultMedicines() {
        CustomizeADT<String, MedicineInterface, MedicineInterface> medicines = new CustomizeADT<>();
        
        // Common medicines
        medicines.put("MED0001", new Medicine("MED0001", "Paracetamol", "Pain reliever and fever reducer", 5.50, 100, 20, "Painkiller"));
        medicines.put("MED0002", new Medicine("MED0002", "Amoxicillin", "Antibiotic for bacterial infections", 12.80, 50, 15, "Antibiotic"));
        medicines.put("MED0003", new Medicine("MED0003", "Vitamin C", "Immune system support", 8.20, 200, 30, "Vitamin"));
        medicines.put("MED0004", new Medicine("MED0004", "Loratadine", "Antihistamine for allergies", 7.90, 75, 25, "Antihistamine"));
        medicines.put("MED0005", new Medicine("MED0005", "Metformin", "Diabetes medication", 15.30, 60, 20, "Diabetes"));
        medicines.put("MED0006", new Medicine("MED0006", "Aspirin", "Blood thinner and pain reliever", 6.40, 120, 40, "Painkiller"));
        medicines.put("MED0007", new Medicine("MED0007", "Omeprazole", "Acid reflux medication", 9.70, 80, 25, "Digestive"));
        medicines.put("MED0008", new Medicine("MED0008", "Atorvastatin", "Cholesterol medication", 18.50, 45, 15, "Cardiovascular"));
        
        saveToFile(medicines);
    }
    
    // Check if the medicine file is empty or doesn't exist
    public boolean isFileEmptyOrNotExists() {
        File file = new File(fileName);
        if (!file.exists()) {
            return true;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            return reader.readLine() == null;
        } catch (IOException e) {
            return true;
        }
    }
}