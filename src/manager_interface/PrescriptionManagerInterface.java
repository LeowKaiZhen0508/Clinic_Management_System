package manager_interface;

import entity_interface.PrescriptionInterface;

public interface PrescriptionManagerInterface {
    String createPrescription(String doctorId, String patientId, String medicineId, int quantity, String dosage);
    boolean dispenseMedicine(String prescriptionId);
    void displayPendingPrescriptions();
    void displayDispensedPrescriptions();
    int getPrescriptionCount();
    int getPendingPrescriptionCount();
    int getDispensedPrescriptionCount();
    PrescriptionInterface getPrescription(String prescriptionId);
}