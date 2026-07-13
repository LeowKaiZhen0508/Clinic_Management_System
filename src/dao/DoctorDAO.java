package dao;

import customizeADT.CustomizeADT;
import entity_implementation.Doctor;
import entity_interface.DoctorInterface;
import java.io.*;

public class DoctorDAO {
    // Save under your data folder
    private final String fileName = "src/data/doctor.txt";

    // Save all doctors to file (overwrite)
    public void saveToFile(CustomizeADT<String, DoctorInterface, DoctorInterface> doctorList) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            Object[] keys = doctorList.keys();
            for (Object key : keys) {
                DoctorInterface d = doctorList.get((String) key);
                writer.write(safe(d.getDoctorID()) + "|" +
                             safe(d.getFirstName()) + "|" +
                             safe(d.getLastName()) + "|" +
                             safe(d.getSpecialization()) + "|" +
                             safe(d.getEmail()) + "|" +
                             safe(d.getPhoneNumber()) + "|" +
                             safe(d.getStatus()) + "|" +
                             d.getAge() + "|" +
                             safe(d.getGender()));
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Retrieve doctors from file
    public CustomizeADT<String, DoctorInterface, DoctorInterface> retrieveFromFile() {
        CustomizeADT<String, DoctorInterface, DoctorInterface> doctorADT = new CustomizeADT<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 9) {
                    Doctor d = new Doctor(
                        parts[0], // doctorID
                        parts[1], // firstName
                        parts[2], // lastName
                        parts[3], // specialization
                        parts[4], // email
                        parts[5], // phoneNumber
                        parts[6], // status
                        Integer.parseInt(parts[7]), // age
                        parts[8]  // gender
                    );
                    doctorADT.put(d.getDoctorID(), d);
                } else if (!line.isBlank()) {
                    System.err.println("Skipping malformed doctor record: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("No doctor file found, starting with empty list.");
        } catch (IOException e) {
            System.err.println("Error loading doctors: " + e.getMessage());
        }

        return doctorADT;
    }

    private String safe(String s) {
        return s == null ? "" : s.replace("|", " ");
    }
}
