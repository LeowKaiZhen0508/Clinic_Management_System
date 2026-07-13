package dao;

import customizeADT.CustomizeADT;
import entity_implementation.Consultation;
import entity_interface.ConsultationInterface;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ConsultationDAO {
    private final String fileName = "src/data/consultation.txt";
    private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

    // Save all consultations to file
    public void saveToFile(CustomizeADT<String, ConsultationInterface, ConsultationInterface> consultationADT) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            Object[] keys = consultationADT.keys();
            for (Object key : keys) {
                ConsultationInterface c = consultationADT.get((String) key);
                writer.write(
                        safe(c.getConsultationID()) + "|" +
                        safe(c.getPatientID()) + "|" +
                        safe(c.getDoctorID()) + "|" +
                        safe(c.getDiagnosis()) + "|" +
                        safe(c.getDescription()) + "|" +
                        safe(c.getPrescribedMedicines()) + "|" +
                        c.getConsultationDate().format(formatter) + "|" +
                        (c.getFollowUpDate() != null ? c.getFollowUpDate().format(formatter) : "") + "|" +
                        safe(c.getRoom()) + "|" +
                        safe(c.getStatus()) + "|" +
                        c.getFee()
                );
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving consultations: " + e.getMessage());
        }
    }

    // Free-text fields (diagnosis, description, etc.) could contain the "|"
    // delimiter; strip it so a saved record can't corrupt the field layout
    // when the file is reloaded.
    private String safe(String s) {
        return s == null ? "" : s.replace("|", " ");
    }

    // Load consultations from file
    public CustomizeADT<String, ConsultationInterface, ConsultationInterface> loadFromFile() {
        CustomizeADT<String, ConsultationInterface, ConsultationInterface> consultationADT = new CustomizeADT<>();

        File file = new File(fileName);
        if (!file.exists()) return consultationADT; // empty if file not exists

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 10) { // we have 10 fields now
                    Consultation c = new Consultation();
                    c.setConsultationID(parts[0]);
                    c.setPatientID(parts[1]);
                    c.setDoctorID(parts[2]);
                    c.setDiagnosis(parts[3]);
                    c.setDescription(parts[4]);
                    c.setPrescribedMedicines(parts[5]);
                    c.setConsultationDate(LocalDate.parse(parts[6], formatter));
                    if (!parts[7].isEmpty()) c.setFollowUpDate(LocalDate.parse(parts[7], formatter));
                    c.setRoom(parts[8]);
                    c.setStatus(parts[9]);
                    // Fee is field 10 in newer files; older files without it keep
                    // the standard fee that Consultation's constructor already set.
                    if (parts.length >= 11) {
                        try {
                            c.setFee(Double.parseDouble(parts[10]));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    consultationADT.put(c.getConsultationID(), c);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading consultations: " + e.getMessage());
        }

        return consultationADT;
    }
}
