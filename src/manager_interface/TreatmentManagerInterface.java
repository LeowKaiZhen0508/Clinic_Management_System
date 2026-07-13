package manager_interface;

import customizeADT.CustomizeADT;
import entity_interface.TreatmentInterface;

public interface TreatmentManagerInterface {
    void addTreatment(TreatmentInterface treatment);
    CustomizeADT<String, TreatmentInterface, TreatmentInterface> getAllTreatments();
    CustomizeADT<String, TreatmentInterface, TreatmentInterface> getTreatmentsForPatient(String patientID);
    void loadTreatments();
    void saveTreatments();
}
