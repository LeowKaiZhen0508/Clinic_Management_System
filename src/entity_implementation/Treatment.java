package entity_implementation;

import entity_interface.TreatmentInterface;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Treatment implements TreatmentInterface {
    private String treatmentID;
    private String consultationID;
    private String patientID;
    private String doctorID;
    private String diagnosis;
    private String medication;
    private Date date;
    private double treatmentCost; 
    private double medicineCost;  

    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("yyyy-MM-dd");

    public Treatment() {
        this.treatmentID = "";
        this.consultationID = "";
        this.patientID = "";
        this.doctorID = "";
        this.diagnosis = "";
        this.medication = "";
        this.date = new Date(0);
        this.treatmentCost = 0.0;
        this.medicineCost = 0.0;
    }

    // Implement all interface methods
    @Override
    public String getTreatmentID() { return treatmentID; }
    @Override
    public void setTreatmentID(String treatmentID) { this.treatmentID = treatmentID; }

    @Override
    public String getConsultationID() { return consultationID; }
    @Override
    public void setConsultationID(String consultationID) { this.consultationID = consultationID; }

    @Override
    public String getPatientID() { return patientID; }
    @Override
    public void setPatientID(String patientID) { this.patientID = patientID; }

    @Override
    public String getDoctorID() { return doctorID; }
    @Override
    public void setDoctorID(String doctorID) { this.doctorID = doctorID; }

    @Override
    public String getDiagnosis() { return diagnosis; }
    @Override
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getMedication() { return medication; }
    public void setMedication(String medication) { this.medication = medication; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    // treatment cost (doctor fee, procedure)
    public double getCost() { return treatmentCost; }
    public void setCost(double cost) { this.treatmentCost = cost; }

    // medicine cost (dispensed meds)
    @Override
    public double getMedicineCost() { return medicineCost; }
    @Override
    public void setMedicineCost(double medicineCost) { this.medicineCost = medicineCost; }

    @Override
    public double getTotalCost() { return treatmentCost + medicineCost; }

    // additional helpers used by TreatmentUI (not in interface)
    public String getDateAsString() {
        if (date == null) return "";
        return DATE_FMT.format(date);
    }

    @Override
    public String toString() {
        return "Treatment ID: " + treatmentID +
               ", Consultation ID: " + consultationID +
               ", Patient ID: " + patientID +
               ", Doctor ID: " + doctorID +
               ", Diagnosis: " + diagnosis +
               ", Medication: " + (medication == null ? "N/A" : medication) +
               ", Date: " + (date == null ? "N/A" : date.toString()) +
               ", Cost: RM" + String.format("%.2f", treatmentCost);
    }
}