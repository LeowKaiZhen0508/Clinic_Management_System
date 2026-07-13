/**
 * Author: KAI ZHEN LEOW
 * Date: 2025-08-29
 */
package manager;

import customizeADT.CustomizeADT;
import dao.ConsultationDAO;
import entity_implementation.Consultation;
import entity_interface.ConsultationInterface;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Date;
import manager_interface.ConsultationManagerInterface;

public class ConsultationManager implements ConsultationManagerInterface {

    private CustomizeADT<String, ConsultationInterface, ConsultationInterface> consultationADT;
    private final ConsultationDAO consultationDAO;
    private TreatmentManager treatmentManager = null;

    public ConsultationManager() {
        consultationDAO = new ConsultationDAO();
        consultationADT = consultationDAO.loadFromFile();
    }

    public void setTreatmentManager(TreatmentManager tm) {
        this.treatmentManager = tm;
    }

    
    private ConsultationInterface[] getAllConsultationsArray() {
        Object[] allObjects = consultationADT.values();  
        ConsultationInterface[] consultations = new ConsultationInterface[allObjects.length];
        for (int i = 0; i < allObjects.length; i++) {
            consultations[i] = (ConsultationInterface) allObjects[i]; 
        }
        return consultations;
    }

    @Override
    public boolean addConsultation(String patientID, ConsultationInterface consultation) {
        if (!consultation.getPatientID().equals(patientID)) {
            return false;
        }
        if (consultationADT.containsKey(consultation.getConsultationID())) {
            return false;
        }
        consultationADT.put(consultation.getConsultationID(), consultation);
        consultationDAO.saveToFile(consultationADT);

        try {
            if (treatmentManager != null) {
                String diagnosis = consultation.getDiagnosis() == null ? "" : consultation.getDiagnosis();
                String medicationText = consultation.getPrescribedMedicines() == null ? "" : consultation.getPrescribedMedicines();
                treatmentManager.addTreatmentForConsultation(
                        consultation.getConsultationID(),
                        consultation.getPatientID(),
                        consultation.getDoctorID(),
                        diagnosis,
                        medicationText,
                        new Date(),
                        0.0
                );
            }
        } catch (Exception e) {
            // Defensive: don't fail the consultation if the auto-created treatment
            // record fails, but do surface it instead of swallowing it silently.
            System.err.println("Warning: failed to auto-create treatment record for consultation "
                    + consultation.getConsultationID() + ": " + e.getMessage());
        }

        return true;
    }

    @Override
    public boolean saveConsultation(ConsultationInterface consultation) {
        if (consultation == null) {
            return false;
        }

        consultationADT.put(consultation.getConsultationID(), consultation);

        consultationDAO.saveToFile(consultationADT);

        return true;
    }

    @Override
    public ConsultationInterface getConsultation(String consultationID) {
        return consultationADT.get(consultationID);
    }

    @Override
    public boolean removeConsultation(String consultationID) {
        if (!consultationADT.containsKey(consultationID)) {
            return false;
        }
        consultationADT.remove(consultationID);
        consultationDAO.saveToFile(consultationADT);
        return true;
    }

    @Override
    public boolean setFollowUp(String consultationID, LocalDate followUpDate) {
        ConsultationInterface consultation = getConsultation(consultationID);
        if (consultation == null) {
            return false;
        }
        consultation.setFollowUpDate(followUpDate);
        consultationDAO.saveToFile(consultationADT);
        return true;
    }

    @Override
    public LocalDate getFollowUp(String consultationID) {
        ConsultationInterface consultation = getConsultation(consultationID);
        return (consultation != null) ? consultation.getFollowUpDate() : null;
    }

    @Override
    public void displayConsultationList() {
        ConsultationInterface[] allConsultations = getAllConsultationsArray();
        if (allConsultations.length == 0) {
            System.out.println("No consultations available.");
            return;
        }

        for (int i = 0; i < allConsultations.length; i++) {
            ConsultationInterface c = allConsultations[i];
            if (c != null) {
                System.out.println("======================================");
                System.out.println("Consultation ID : " + c.getConsultationID());
                System.out.println("Patient ID      : " + c.getPatientID());
                System.out.println("Doctor ID       : " + c.getDoctorID());
                System.out.println("Room            : " + c.getRoom());
                System.out.println("Diagnosis       : " + c.getDiagnosis());
                System.out.println("Description     : " + c.getDescription());

                if (c.getPrescribedMedicines() != null && !c.getPrescribedMedicines().isEmpty()) {
                    System.out.println("Medicine        : " + c.getPrescribedMedicines());
                } else {
                    System.out.println("Medicine        : None");
                }

                System.out.println("Consultation Date : " + c.getConsultationDate());
                if (c.getFollowUpDate() != null) {
                    System.out.println("Follow-up Date    : " + c.getFollowUpDate());
                } else {
                    System.out.println("Follow-up Date    : Not set");
                }
                System.out.println("======================================\n");
            }
        }

    }

    @Override
    public ConsultationInterface[] getConsultationsByPatientID(String patientID) {
        ConsultationInterface[] all = getAllConsultationsArray();
        int count = 0;
        for (ConsultationInterface c : all) {
            if (c != null && c.getPatientID().equals(patientID)) {
                count++;
            }
        }
        ConsultationInterface[] result = new ConsultationInterface[count];
        int index = 0;
        for (ConsultationInterface c : all) {
            if (c != null && c.getPatientID().equals(patientID)) {
                result[index++] = c;
            }
        }
        return result;
    }

    @Override
    public ConsultationInterface[] getConsultationsByDoctorID(String doctorID) {
        ConsultationInterface[] all = getAllConsultationsArray();
        int count = 0;
        for (ConsultationInterface c : all) {
            if (c != null && c.getDoctorID().equals(doctorID)) {
                count++;
            }
        }
        ConsultationInterface[] result = new ConsultationInterface[count];
        int index = 0;
        for (ConsultationInterface c : all) {
            if (c != null && c.getDoctorID().equals(doctorID)) {
                result[index++] = c;
            }
        }
        return result;
    }

    @Override
    public String[] getRoomsByDoctorID(String doctorID) {
        ConsultationInterface[] all = getAllConsultationsArray();
        int count = 0;
        for (ConsultationInterface c : all) {
            if (c != null && c.getDoctorID().equals(doctorID)) {
                count++;
            }
        }
        String[] rooms = new String[count];
        int index = 0;
        for (ConsultationInterface c : all) {
            if (c != null && c.getDoctorID().equals(doctorID)) {
                rooms[index++] = c.getRoom();
            }
        }
        return rooms;
    }

    @Override
    public ConsultationInterface getLastConsultation() {
        ConsultationInterface[] all = getAllConsultationsArray();
        if (all.length == 0) {
            return null;
        }
        return all[all.length - 1];
    }

    public boolean containsConsultation(String consultationID) {
        return consultationADT.containsKey(consultationID);
    }

    public int getConsultationCount() {
        return consultationADT.size();
    }

    // Generates an ID that isn't currently in use, so a removed consultation's
    // freed-up "Cnnn" slot can never collide with (and silently overwrite) a
    // still-live consultation. Also used by QueueTicketManager to preview the
    // ID a ticket is likely to become, so both places agree on the same logic.
    public String generateNextConsultationID() {
        int n = getConsultationCount() + 1;
        String id = String.format("C%03d", n);
        while (consultationADT.containsKey(id)) {
            n++;
            id = String.format("C%03d", n);
        }
        return id;
    }

    @Override
    public boolean addPrescribedMedicine(String consultationID, String medicineName) {
        ConsultationInterface consultation = getConsultation(consultationID);
        if (consultation == null) {
            System.out.println("Consultation with ID " + consultationID + " not found!");
            return false;
        }

        consultation.addPrescribedMedicine(medicineName);

        consultationDAO.saveToFile(consultationADT);
        return true;
    }

    public void save() {
        consultationDAO.saveToFile(consultationADT);
    }

    @Override
    public ConsultationInterface getLastConsultationByPatient(String patientID) {
        ConsultationInterface[] consultations = getConsultationsByPatientID(patientID);
        if (consultations.length == 0) {
            return null;
        }
        return consultations[consultations.length - 1];
    }

    public void sortConsultationsByDate() {
        consultationADT.sortMapByValue(Comparator.comparing(ConsultationInterface::getConsultationDate));
    }

    public void sortConsultationsByDoctorID() {
        consultationADT.sortMapByValue(Comparator.comparing(ConsultationInterface::getDoctorID));
    }

    public void sortConsultationsByPatientID() {
        consultationADT.sortMapByValue(Comparator.comparing(ConsultationInterface::getPatientID));
    }

    public void displaySortedByDate() {
        sortConsultationsByDate();
        displayConsultationList();
    }

    public void displaySortedByDoctorID() {
        sortConsultationsByDoctorID();
        displayConsultationList();
    }

    public void displaySortedByPatientID() {
        sortConsultationsByPatientID();
        displayConsultationList();
    }

    public boolean bookAppointment(String patientID, String doctorID, String dateStr) {
        if (patientID == null || doctorID == null || dateStr == null) {
            return false;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateStr);
        } catch (Exception e) {
            return false; 
        }

        ConsultationInterface[] appointments = getConsultationsByPatientID(patientID);
        for (ConsultationInterface c : appointments) {
            if (c.getStatus().equalsIgnoreCase("Pending") && c.getConsultationDate().equals(date)) {
                return false;
            }
        }

        String consultationID = generateNextConsultationID();

        ConsultationInterface appointment = new Consultation(
                consultationID,
                null, 
                patientID,
                doctorID
        );
        appointment.setConsultationDate(date);
        appointment.setStatus("Pending");

        consultationADT.put(consultationID, appointment);
        consultationDAO.saveToFile(consultationADT);
        return true;
    }

    public ConsultationInterface getAppointmentByPatientID(String patientID) {
        ConsultationInterface[] consultations = getConsultationsByPatientID(patientID);
        for (ConsultationInterface c : consultations) {
            if (c.getStatus().equalsIgnoreCase("Pending")) {
                return c;
            }
        }
        return null; 
    }

    public boolean cancelAppointment(String patientID) {
        ConsultationInterface appointment = getAppointmentByPatientID(patientID);
        if (appointment == null) {
            return false; 
        }
        consultationADT.remove(appointment.getConsultationID());
        consultationDAO.saveToFile(consultationADT);
        return true;
    }

    public ConsultationInterface getConsultationByAppointmentID(String appointmentID) {
        ConsultationInterface[] all = getAllConsultationsArray();
        for (ConsultationInterface c : all) {
            if (c.getConsultationID().equals(appointmentID)) {
                return c;
            }
        }
        return null;
    }

    public ConsultationInterface[] getAllConsultations() {
        return getAllConsultationsArray();
    }
}
