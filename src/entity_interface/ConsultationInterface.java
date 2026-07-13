package entity_interface;

import java.time.LocalDate;

public interface ConsultationInterface {
    String getConsultationID();
    String getPatientID();
    String getDoctorID();
    String getDiagnosis();
    String getDescription();          // new
    LocalDate getConsultationDate();
    LocalDate getFollowUpDate();
    String getRoom();  

    void setConsultationID(String consultationID);
    void setPatientID(String patientID);
    void setDoctorID(String doctorID);
    void setDiagnosis(String diagnosis);
    void setDescription(String description);  // new
    void setConsultationDate(LocalDate date);
    void setFollowUpDate(LocalDate date);
    void setRoom(String room); 
    String getPrescribedMedicines();
    void setPrescribedMedicines(String prescribedMedicines);
    void addPrescribedMedicine(String medicineName);
    String getStatus();
    void setStatus(String status);
    double getFee();
    void setFee(double fee);
    public void save();
}