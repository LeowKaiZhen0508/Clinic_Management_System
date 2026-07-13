package manager;

import customizeADT.CustomizeADT;
import dao.PrescriptionDAO;
import entity_implementation.Prescription;
import entity_interface.PrescriptionInterface;
import java.util.Comparator;
import manager_interface.PrescriptionManagerInterface;

public class PrescriptionManager implements PrescriptionManagerInterface {
    private CustomizeADT<String, PrescriptionInterface, PrescriptionInterface> prescriptionADT;
    private PrescriptionDAO prescriptionDAO;
    private MedicineManager medicineManager;

    public PrescriptionManager(MedicineManager medicineManager) {
        this.medicineManager = medicineManager;
        prescriptionDAO = new PrescriptionDAO();
        prescriptionADT = prescriptionDAO.loadFromFile();
    }

    public String createPrescription(String doctorId, String patientId, String medicineId, int quantity, String dosage) {
    // Quantity must be positive, otherwise dispensing would compute a negative
    // stock deduction and actually increase stock instead of decreasing it.
        if (quantity <= 0) {
            System.out.println("Prescription quantity must be greater than 0.");
            return null;
        }

    // Check if medicine exists
        if (medicineManager.getMedicine(medicineId) == null) {
            System.out.println("Medicine with ID " + medicineId + " does not exist.");
            return null;
        }

    // Check medicine availability
        if (!medicineManager.checkStock(medicineId, quantity)) {
            System.out.println("Insufficient stock for medicine: " + medicineId);
            return null;
        }

        String prescriptionId = generatePrescriptionId();
        Prescription prescription = new Prescription(prescriptionId, doctorId, patientId, 
                                               medicineId, quantity, dosage);
    
        prescriptionADT.put(prescriptionId, prescription);
        prescriptionDAO.saveToFile(prescriptionADT);
        return prescriptionId;
    }

    public boolean dispenseMedicine(String prescriptionId) {
        PrescriptionInterface prescription = prescriptionADT.get(prescriptionId);
        if (prescription == null) {
            System.out.println("Prescription with ID " + prescriptionId + " not found.");
            return false;
        }
        
        if (prescription.isDispensed()) {
            System.out.println("Prescription has already been dispensed.");
            return false;
        }

        // Update medicine stock
        if (!medicineManager.updateStock(prescription.getMedicineId(), -prescription.getQuantity())) {
            System.out.println("Failed to update medicine stock.");
            return false;
        }

        Prescription pres = (Prescription) prescription;
        pres.setDispensed(true);
        prescriptionDAO.saveToFile(prescriptionADT);
        return true;
    }

    @Override
    public void displayPendingPrescriptions() {
        Object[] keys = prescriptionADT.keys();
        System.out.println("\n=== PENDING PRESCRIPTIONS ===");
        
        boolean hasPending = false;
        for (Object key : keys) {
            PrescriptionInterface prescription = prescriptionADT.get((String) key);
            if (!prescription.isDispensed()) {
                System.out.println(prescription);
                hasPending = true;
            }
        }
        
        if (!hasPending) {
            System.out.println("No pending prescriptions.");
        }
    }

    @Override
    public void displayDispensedPrescriptions() {
        Object[] keys = prescriptionADT.keys();
        System.out.println("\n=== DISPENSED PRESCRIPTIONS ===");
        
        boolean hasDispensed = false;
        for (Object key : keys) {
            PrescriptionInterface prescription = prescriptionADT.get((String) key);
            if (prescription.isDispensed()) {
                System.out.println(prescription);
                hasDispensed = true;
            }
        }
        
        if (!hasDispensed) {
            System.out.println("No dispensed prescriptions.");
        }
    }

    private String generatePrescriptionId() {
        return "RX" + System.currentTimeMillis();
    }

    public int getPrescriptionCount() {
        return prescriptionADT.size();
    }

    @Override
    public int getPendingPrescriptionCount() {
        int count = 0;
        Object[] keys = prescriptionADT.keys();
        for (Object key : keys) {
            PrescriptionInterface prescription = prescriptionADT.get((String) key);
            if (!prescription.isDispensed()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public int getDispensedPrescriptionCount() {
        int count = 0;
        Object[] keys = prescriptionADT.keys();
        for (Object key : keys) {
            PrescriptionInterface prescription = prescriptionADT.get((String) key);
            if (prescription.isDispensed()) {
                count++;
            }
        }
        return count;
    }
    
    public boolean prescriptionExists(String prescriptionId) {
        return prescriptionADT.get(prescriptionId) != null;
    }
    
    @Override
    public PrescriptionInterface getPrescription(String prescriptionId) {
        return prescriptionADT.get(prescriptionId); 
    }

    // Return pending prescriptions for a given patient (not dispensed yet)
    public PrescriptionInterface[] getPendingPrescriptionsByPatient(String patientId) {
        Object[] keys = prescriptionADT.keys();
        java.util.List<PrescriptionInterface> list = new java.util.ArrayList<>();
        for (Object k : keys) {
            PrescriptionInterface p = prescriptionADT.get((String) k);
            if (p != null && p.getPatientId().equals(patientId) && !p.isDispensed()) list.add(p);
        }
        return list.toArray(new PrescriptionInterface[0]);
    }

    // Return all prescriptions for a patient
    public PrescriptionInterface[] getAllPrescriptionsByPatient(String patientId) {
        Object[] keys = prescriptionADT.keys();
        java.util.List<PrescriptionInterface> list = new java.util.ArrayList<>();
        for (Object k : keys) {
            PrescriptionInterface p = prescriptionADT.get((String) k);
            if (p != null && p.getPatientId().equals(patientId)) list.add(p);
        }
        return list.toArray(new PrescriptionInterface[0]);
    }
    
    
    // ========================
    // SORTING using CustomizeADT merge sort
    // ========================
    public void sortPrescriptionsByPatientId() {
        prescriptionADT.sortMapByValue(Comparator.comparing(PrescriptionInterface::getPatientId));
    }

    public void sortPrescriptionsByDispensedStatus() {
        prescriptionADT.sortMapByValue(
                Comparator.comparing(PrescriptionInterface::isDispensed)
                        .thenComparing(PrescriptionInterface::getPatientId)
        );
    }

    // ========================
    // Display Sorted Prescriptions
    // ========================
    public void displaySortedByPatientId() {
        sortPrescriptionsByPatientId();
        displayAllPrescriptions();
    }

    public void displaySortedByDispensedStatus() {
        sortPrescriptionsByDispensedStatus();
        displayAllPrescriptions();
    }

    public void displayAllPrescriptions() {
        Object[] keys = prescriptionADT.keys();
        if (keys.length == 0) {
            System.out.println("No prescriptions in the system!");
            return;
        }

        System.out.println("\n=== PRESCRIPTIONS ===");
        System.out.printf("%-10s %-10s %-10s %-10s %-10s %-10s%n", "ID", "DoctorID", "PatientID", "MedicineID", "Qty", "Dispensed");
        System.out.println("--------------------------------------------------------------");

        for (Object key : keys) {
            PrescriptionInterface pres = prescriptionADT.get((String) key);
            System.out.printf("%-10s %-10s %-10s %-10s %-10d %-10s%n",
                    pres.getPrescriptionId(),
                    pres.getDoctorId(),
                    pres.getPatientId(),
                    pres.getMedicineId(),
                    pres.getQuantity(),
                    pres.isDispensed() ? "Yes" : "No"
            );
        }
    }
    
    
}