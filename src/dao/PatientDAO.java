package dao;

import customizeADT.CustomizeADT;
import entity_implementation.Patient;
import entity_interface.PatientInterface;
import java.io.*;

public class PatientDAO {
    private final String fileName = "src/data/patient.txt";

    // Save all patients to file
    public void saveToFile(CustomizeADT<String, PatientInterface, PatientInterface> patientList) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            Object[] keys = patientList.keys();
            for (Object key : keys) {
                PatientInterface p = patientList.get((String) key);
                writer.write(safe(p.getStudentID()) + "|" +
                             safe(p.getName()) + "|" +
                             p.getAge() + "|" +
                             safe(p.getGender()) + "|" +
                             safe(p.getEmail()));
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Retrieve patients from file
    public CustomizeADT<String, PatientInterface, PatientInterface> retrieveFromFile() {
        CustomizeADT<String, PatientInterface, PatientInterface> patientADT = new CustomizeADT<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 5) {
                    Patient p = new Patient(parts[0]);
                    p.setName(parts[1]);
                    p.setAge(Integer.parseInt(parts[2]));
                    p.setGender(parts[3]);
                    p.setEmail(parts[4]);
                    patientADT.put(p.getStudentID(), p); // stored as PatientInterface
                } else if (!line.isBlank()) {
                    System.err.println("Skipping malformed patient record: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            // no data file yet — start with an empty ADT
        } catch (IOException e) {
            System.err.println("Error loading patients: " + e.getMessage());
        }

        return patientADT;
    }

    private String safe(String s) {
        return s == null ? "" : s.replace("|", " ");
    }
}
