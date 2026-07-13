package dao;

import customizeADT.CustomizeADT;
import entity_implementation.Prescription;
import entity_interface.PrescriptionInterface;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PrescriptionDAO {
    private final String fileName = "src/data/prescriptions.txt";
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    // Create directory and file if they don't exist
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
                System.out.println("Error creating prescription file: " + e.getMessage());
            }
        }
    }

    public void saveToFile(CustomizeADT<String, PrescriptionInterface, PrescriptionInterface> prescriptionADT) {
        ensureFileExists();
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            Object[] keys = prescriptionADT.keys();
            for (Object key : keys) {
                PrescriptionInterface prescription = prescriptionADT.get((String) key);
                writer.write(safe(prescription.getPrescriptionId()) + "|" +
                            safe(prescription.getDoctorId()) + "|" +
                            safe(prescription.getPatientId()) + "|" +
                            safe(prescription.getMedicineId()) + "|" +
                            prescription.getQuantity() + "|" +
                            safe(prescription.getDosage()) + "|" +
                            dateFormat.format(prescription.getDatePrescribed()) + "|" +
                            prescription.isDispensed());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving prescriptions to file: " + e.getMessage());
        }
    }

    private String safe(String s) {
        return s == null ? "" : s.replace("|", " ");
    }

    public CustomizeADT<String, PrescriptionInterface, PrescriptionInterface> loadFromFile() {
        ensureFileExists();
        CustomizeADT<String, PrescriptionInterface, PrescriptionInterface> prescriptionADT = new CustomizeADT<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                String[] parts = line.split("\\|");
                if (parts.length == 8) {
                    try {
                        Date datePrescribed = dateFormat.parse(parts[6]);
                        
                        Prescription prescription = new Prescription(
                            parts[0],               // prescriptionId
                            parts[1],               // doctorId
                            parts[2],               // patientId
                            parts[3],               // medicineId
                            Integer.parseInt(parts[4]), // quantity
                            parts[5],               // dosage
                            datePrescribed          // date from file
                        );
                        prescription.setDispensed(Boolean.parseBoolean(parts[7]));
                        prescriptionADT.put(prescription.getPrescriptionId(), prescription);
                    } catch (Exception e) {
                        System.out.println("Error parsing prescription data: " + line);
                    }
                } else {
                    System.out.println("Invalid prescription data format: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Prescription file not found. Starting with empty records.");
        } catch (IOException e) {
            System.out.println("Error reading prescription file: " + e.getMessage());
        }

        return prescriptionADT;
    }
}
