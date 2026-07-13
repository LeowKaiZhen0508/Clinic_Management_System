package entity_interface;

import java.util.Date;

public interface PrescriptionInterface {
    String getPrescriptionId();
    String getDoctorId();
    String getPatientId();
    String getMedicineId();
    int getQuantity();
    String getDosage();
    Date getDatePrescribed();
    boolean isDispensed();
    String toString();
}