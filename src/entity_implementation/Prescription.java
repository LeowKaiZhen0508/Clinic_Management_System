package entity_implementation;

import entity_interface.PrescriptionInterface;
import java.util.Date;

public class Prescription implements PrescriptionInterface {
    private String prescriptionId;
    private String doctorId;
    private String patientId;
    private String medicineId;
    private int quantity;
    private String dosage;
    private Date datePrescribed;
    private boolean dispensed;

    // Constructor for new prescriptions (assigns current date)
    public Prescription(String prescriptionId, String doctorId, String patientId,
                        String medicineId, int quantity, String dosage) {
        this(prescriptionId, doctorId, patientId, medicineId, quantity, dosage, new Date());
    }

    // Constructor for loading from file (keeps stored date)
    public Prescription(String prescriptionId, String doctorId, String patientId,
                        String medicineId, int quantity, String dosage, Date datePrescribed) {
        this.prescriptionId = prescriptionId;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.medicineId = medicineId;
        this.quantity = quantity;
        this.dosage = dosage;
        this.datePrescribed = datePrescribed;
        this.dispensed = false;
    }

    // getters & setters (include for date and dispensed)
    @Override
    public String getPrescriptionId() { return prescriptionId; }
    @Override
    public String getDoctorId() { return doctorId; }
    @Override
    public String getPatientId() { return patientId; }
    @Override
    public String getMedicineId() { return medicineId; }
    @Override
    public int getQuantity() { return quantity; }
    @Override
    public String getDosage() { return dosage; }
    @Override
    public Date getDatePrescribed() { return datePrescribed; }
    @Override
    public boolean isDispensed() { return dispensed; }

    public void setDispensed(boolean dispensed) {
        this.dispensed = dispensed;
    }

    @Override
    public String toString() {
        return "Prescription{" +
                "ID='" + prescriptionId + '\'' +
                ", doctorId='" + doctorId + '\'' +
                ", patientId='" + patientId + '\'' +
                ", medicineId='" + medicineId + '\'' +
                ", quantity=" + quantity +
                ", dosage='" + dosage + '\'' +
                ", datePrescribed=" + datePrescribed +
                ", dispensed=" + dispensed +
                '}';
    }
}
