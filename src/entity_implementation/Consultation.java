package entity_implementation;

import java.time.LocalDate;
import entity_interface.ConsultationInterface;

public class Consultation implements ConsultationInterface {
    // Flat consultation fee charged for every visit, in the absence of any
    // per-doctor/per-visit fee schedule elsewhere in the system.
    public static final double STANDARD_CONSULTATION_FEE = 30.00;

    private String consultationID;
    private String patientID;
    private String doctorID;
    private String diagnosis;
    private String description;
    private String prescribedMedicines;
    private LocalDate consultationDate;
    private LocalDate followUpDate;
    private String roomID;
    private String status;
    private double fee;

    public Consultation() {
        this.consultationID = "";
        this.patientID = "";
        this.doctorID = "";
        this.diagnosis = "";
        this.description = "";
        this.prescribedMedicines = "";
        this.consultationDate = null;
        this.followUpDate = null;
        this.roomID = "";
        this.status = "";
        this.fee = STANDARD_CONSULTATION_FEE;
    }

    public Consultation(String consultationID, String roomID, String patientID, String doctorID) {
        this.consultationID = consultationID;
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.diagnosis = "";
        this.description = "";
        this.prescribedMedicines = "";
        this.consultationDate = LocalDate.now();
        this.followUpDate = null;
        this.roomID = (roomID != null) ? roomID : "";
        this.status = "pending";
        this.fee = STANDARD_CONSULTATION_FEE;
    }

    public Consultation(String consultationID, String patientID, String doctorID,
                        String diagnosis, String description, String prescribedMedicines,
                        LocalDate consultationDate, String roomID) {
        this.consultationID = consultationID;
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.diagnosis = diagnosis;
        this.description = description;
        this.prescribedMedicines = prescribedMedicines;
        this.consultationDate = consultationDate;
        this.followUpDate = null;
        this.roomID = (roomID != null) ? roomID : "";
        this.status = "pending";
        this.fee = STANDARD_CONSULTATION_FEE;
    }

    @Override
    public String getConsultationID() {
        return this.consultationID;
    }

    @Override
    public String getPatientID() {
        return this.patientID;
    }

    @Override
    public String getDoctorID() {   
        return this.doctorID;
    }

    @Override
    public String getDiagnosis() {
        return this.diagnosis;
    }

    public String getDescription() {   // new getter
        return this.description;
    }

    @Override
    public LocalDate getConsultationDate() {
        return this.consultationDate;
    }
    
    @Override
    public LocalDate getFollowUpDate() {
        return this.followUpDate;
    }

    @Override
    public String getRoom() {
        return this.roomID;
    }
    
    @Override
    public void setConsultationID(String consultationID) {
        this.consultationID = consultationID;
    }
    
    @Override
    public void setPatientID(String patientID) {
        this.patientID = patientID;
    }
    
    @Override
    public void setDoctorID(String doctorID) {  
        this.doctorID = doctorID;
    }
    
    @Override
    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }   

    @Override
    public void setDescription(String description) {  // new setter
        this.description = description;
    }

    @Override
    public void setConsultationDate(LocalDate date) {
        this.consultationDate = date;
    }

    @Override
    public void setFollowUpDate(LocalDate date) {
        this.followUpDate = date;
    }

    @Override
    public void setRoom(String roomID) {
        this.roomID = (roomID != null) ? roomID : "";
    }
    
    public String getPrescribedMedicines() {
        return prescribedMedicines;
    }

    @Override
    public void setPrescribedMedicines(String prescribedMedicines) {
        this.prescribedMedicines = prescribedMedicines;
    }

    @Override
    public String toString() {
        return "======================================\n" +
               "Consultation ID        : " + consultationID + "\n" +
               "Patient ID             : " + patientID + "\n" +
               "Doctor ID              : " + doctorID + "\n" +
               "Room                   : " + (isBlank(roomID) ? "N/A" : roomID) + "\n" +
               "Diagnosis              : " + (isBlank(diagnosis) ? "N/A" : diagnosis) + "\n" +
               "Description            : " + (isBlank(description) ? "N/A" : description) + "\n" +
               "Prescribed Medecines   : " + (isBlank(prescribedMedicines) ? "None" : prescribedMedicines) + "\n" +
               "Consultation Date      : " + consultationDate + "\n" +
               "Follow-up Date         : " + (followUpDate != null ? followUpDate : "Not set") + "\n" +
               "Status                 : " + (isBlank(status) ? "N/A" : status) + "\n" +
               "Fee                    : RM" + String.format("%.2f", fee) + "\n" +
               "======================================";
    }

    private static boolean isBlank(String s) {
        return s == null || s.isEmpty();
    }

    @Override
    public void addPrescribedMedicine(String medicineName) {
        if (this.prescribedMedicines == null || this.prescribedMedicines.isEmpty()) {
            this.prescribedMedicines = medicineName;
        } else {
            this.prescribedMedicines += ", " + medicineName;
        }
    }
    @Override
    public String getStatus() {
        return this.status;
    }

    @Override
    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public double getFee() {
        return this.fee;
    }

    @Override
    public void setFee(double fee) {
        this.fee = fee;
    }

    // Persistence for consultations is handled by ConsultationManager/ConsultationDAO,
    // not by the entity itself; this is a no-op rather than a guaranteed-throw stub.
    @Override
    public void save() {
    }
}
