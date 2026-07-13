package dao;

import customizeADT.CustomizeADT;
import entity_implementation.Appointment;
import entity_interface.AppointmentInterface;

import java.io.*;
import java.time.LocalDate;

public class AppointmentDAO {

    private final String fileName = "src/data/appointments.txt";

    // Save all appointments to file
    public void saveToFile(CustomizeADT<String, AppointmentInterface, AppointmentInterface> appointmentADT) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            Object[] keys = appointmentADT.keys();
            for (Object key : keys) {
                AppointmentInterface a = appointmentADT.get((String) key);
                writer.write(
                        a.getAppointmentID() + "|" +
                        a.getPatientID() + "|" +
                        a.getDoctorID() + "|" +
                        a.getRoomID() + "|" +
                        a.getDate().toString() + "|" +
                        a.getTimeslot() + "|" +
                        a.getStatus()
                );
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load all appointments from file
    public CustomizeADT<String, AppointmentInterface, AppointmentInterface> loadFromFile() {
        CustomizeADT<String, AppointmentInterface, AppointmentInterface> appointmentADT = new CustomizeADT<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 6) {
                    Appointment appointment = new Appointment(
                            parts[0],               // appointmentID
                            parts[1],               // patientID
                            parts[2],               // doctorID
                            parts[3],               // roomID
                            LocalDate.parse(parts[4]), // date
                            parts[5]                // timeslot
                    );

                    // Status
                    if (parts.length >= 7) {
                        appointment.setStatus(parts[6]);
                    }

                    appointmentADT.put(parts[0], appointment);
                } else if (!line.isBlank()) {
                    System.err.println("Skipping malformed appointment record: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Appointment file not found. Starting with empty list.");
        } catch (IOException e) {
            e.printStackTrace();
        }

        return appointmentADT;
    }
}
