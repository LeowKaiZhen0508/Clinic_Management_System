package entity_interface;

import java.util.Date;

public interface TreatmentInterface {
    String getTreatmentID();
    void setTreatmentID(String treatmentID);

    String getPatientID();
    void setPatientID(String patientID);

    String getConsultationID();
    void setConsultationID(String consultationID);

    String getDoctorID();
    void setDoctorID(String doctorID);

    String getDiagnosis();
    void setDiagnosis(String diagnosis);

    String getMedication();
    void setMedication(String medication);

    Date getDate();
    void setDate(Date date);

    // NEW: treatment cost
    double getCost();
    void setCost(double cost);

    // medicine cost (dispensed meds)
    double getMedicineCost();
    void setMedicineCost(double medicineCost);

    // treatment cost + medicine cost combined
    double getTotalCost();
}
