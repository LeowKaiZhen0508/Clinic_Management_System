package boundary;

import entity_implementation.Consultation;
import entity_interface.ConsultationInterface;
import entity_interface.PatientInterface;
import entity_interface.DoctorInterface;
import entity_interface.QueueTicketInterface;
import entity_interface.RoomInterface;
import entity_interface.MedicineInterface;
import manager.ConsultationManager;
import manager.PatientManager;
import manager.DoctorManager;
import manager.RoomManager;
import manager.QueueTicketManager;
import manager.MedicineManager;

import java.time.LocalDate;
import java.util.Scanner;

public class ConsultationUI {

    private final Scanner scanner;
    private final ConsultationManager consultationManager;
    private final PatientManager patientManager;
    private final DoctorManager doctorManager;
    private final RoomManager roomManager;
    private final QueueTicketManager queueTicketManager;
    private final MedicineManager medicineManager;

    public ConsultationUI(ConsultationManager consultationManager,
                          PatientManager patientManager,
                          DoctorManager doctorManager,
                          RoomManager roomManager,
                          QueueTicketManager queueTicketManager,
                          MedicineManager medicineManager,
                          Scanner scanner) {
        this.consultationManager = consultationManager;
        this.patientManager = patientManager;
        this.doctorManager = doctorManager;
        this.roomManager = roomManager;
        this.queueTicketManager = queueTicketManager;
        this.medicineManager = medicineManager;
        this.scanner = scanner;
    }

    public void start() {
        int choice;
        do {
            choice = getMenuChoice();
            switch (choice) {
                case 1 -> addConsultation();
                case 2 -> manageConsultation();
                case 3 -> listAllConsultations();
                case 4 -> searchByPatientID();
                case 5 -> searchByDoctorID();
                case 6 -> removeConsultation();
                case 7 -> manageConsultationSorting();
                case 0 -> System.out.println("Exiting Consultation Menu...");
                default -> System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 0);
    }
    
    private void manageConsultationSorting() {
    int choice;
    do {
        System.out.println("\n=== CONSULTATION SORTING MENU ===");
        System.out.println("1. Sort by Date");
        System.out.println("2. Sort by Doctor ID");
        System.out.println("3. Sort by Patient ID");
        System.out.println("0. Back");
        System.out.print("Enter choice: ");

        try {
            choice = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            choice = -1;
        }

        switch (choice) {
            case 1 -> consultationManager.displaySortedByDate();
            case 2 -> consultationManager.displaySortedByDoctorID();
            case 3 -> consultationManager.displaySortedByPatientID();
            case 0 -> System.out.println("Returning to Consultation Menu...");
            default -> System.out.println("Invalid choice. Try again.");
        }
    } while (choice != 0);
}
    
    private int getMenuChoice() {
        System.out.println("\n=== CONSULTATION MENU ===");
        System.out.println("1. Add new consultation");
        System.out.println("2. Manage consultation");
        System.out.println("3. List all consultations");
        System.out.println("4. Search consultations by patient ID");
        System.out.println("5. Search consultations by doctor ID");
        System.out.println("6. Remove consultation");
        System.out.println("7. Manage Consultation Sorting");
        System.out.println("0. Quit");
        System.out.print("Enter choice: ");
        int choice = -1;
        try {
            choice = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter a number.");
        }
        return choice;
    }

    private void addConsultation() {
        System.out.println("\n=== ADD CONSULTATION ===");

        // Patient validation
        System.out.print("Enter student ID (Example: S0001): ");
        String patientID = scanner.nextLine();
        PatientInterface patient = patientManager.getPatient(patientID);
        if (patient == null) {
            System.out.println("Patient not found.");
            return;
        }

        // Find the room the patient is currently assigned to
        RoomInterface room = roomManager.getRoomByPatientID(patientID);
        if (room == null) {
            System.out.println("This patient is not assigned to any room.");
            return;
        }

        // Get doctor ID from room automatically
        String doctorID = room.getDoctorID();
        DoctorInterface doctor = doctorManager.getDoctor(doctorID);
        if (doctor == null) {
            System.out.println("Doctor not found for this room.");
            return;
        }

        System.out.println("Assigned Doctor ID: " + doctorID);
        System.out.println("Doctor Name: " + doctor.getFirstName() + " " + doctor.getLastName());

        // Prompt doctor for consultation details
        System.out.print("Enter diagnosis: ");
        String diagnosis = scanner.nextLine();

        System.out.print("Enter description: ");
        String description = scanner.nextLine();

        // Generate new consultation ID (same collision-safe generator ConsultationManager
        // itself uses, so IDs can never collide with a still-live consultation)
        String newCID = consultationManager.generateNextConsultationID();

        // === Prescribed medicine (optional) ===
        String prescribedMedicineIDs = ""; // will store medicine IDs
        System.out.print("Enter medicine ID (or press Enter to skip): ");
        String medID = scanner.nextLine().trim();
        if (!medID.isEmpty()) {
            MedicineInterface medicine = medicineManager.getMedicine(medID);
            if (medicine != null) {
                prescribedMedicineIDs = medID; // store ID, not name
                System.out.println("Prescribed Medicine ID: " + medID);
                System.out.println("Prescribed Medicine Name: " + medicine.getName());
            } else {
                System.out.println("Medicine not found, skipping...");
            }
        }

        // Create consultation object
        Consultation consultation = new Consultation(
                newCID,
                patientID,
                doctorID,
                diagnosis,
                description,
                prescribedMedicineIDs, // store medicine IDs here
                LocalDate.now(),
                room.getRoomID()
        );

        // Add consultation
        if (consultationManager.addConsultation(patientID, consultation)) {
            System.out.println("Consultation added successfully! ID: " + newCID);

            // Free the room
            roomManager.freeRoom(room.getRoomID());
            System.out.println("Room " + room.getRoomID() + " is now available for next patient.");

            queueTicketManager.dequeueTicketForPatient(patientID);
            System.out.println("Queue ticket for patient " + patientID + " has been removed.");
        } else {
            System.out.println("Failed to add consultation.");
        }
    }
    
    private void manageConsultation() {
        System.out.print("Enter Consultation ID to manage: ");
        String consultationID = scanner.nextLine().trim();

        ConsultationInterface consultation = consultationManager.getConsultation(consultationID);
        if (consultation == null) {
            System.out.println("Consultation not found.");
            return;
        }

        System.out.println("\n=== Manage Consultation ===");
        System.out.println("Leave input empty to keep existing data.");
        System.out.println("Consultation ID : " + consultation.getConsultationID());
        System.out.println("Patient ID      : " + consultation.getPatientID());
        System.out.println("Doctor ID       : " + consultation.getDoctorID());
        System.out.println("Current Diagnosis: " + consultation.getDiagnosis());
        System.out.println("Current Description: " + consultation.getDescription());
        System.out.println("Current Prescribed Medicines: " + consultation.getPrescribedMedicines());
        System.out.println("Consultation Date: " + consultation.getConsultationDate());
        System.out.println("Current Follow-up Date: " + consultation.getFollowUpDate());
        System.out.println("Room: " + consultation.getRoom());
        System.out.println("============================\n");
        System.out.println("Leave it empty to remain the data.");

        try {
            // Update Diagnosis
            System.out.print("Enter Diagnosis: ");
            String diagnosis = scanner.nextLine().trim();
            if (!diagnosis.isBlank()) {
                consultation.setDiagnosis(diagnosis);
            }

            // Update Description
            System.out.print("Enter Description: ");
            String description = scanner.nextLine().trim();
            if (!description.isBlank()) {
                consultation.setDescription(description);
            }

            // Update Prescribed Medicines
            System.out.print("Enter Prescribed Medicines (comma separated MED IDs): ");
            String meds = scanner.nextLine().trim();
            if (!meds.isBlank()) {
                StringBuilder validMeds = new StringBuilder();
                String[] medArray = meds.split(",");
                for (String medId : medArray) {
                    medId = medId.trim();
                    if (medicineManager.getMedicine(medId) != null) { // check if ID exists
                        if (validMeds.length() > 0) validMeds.append(", ");
                        validMeds.append(medId); // store ID, not name
                    } else {
                        System.out.println("Medicine ID " + medId + " not found. Skipping it.");
                    }
                }
                consultation.setPrescribedMedicines(validMeds.toString());
            }

            // Update Follow-up Date
            System.out.print("Enter Follow-up Date (yyyy-mm-dd) or leave blank: ");
            String followUpInput = scanner.nextLine().trim();
            if (!followUpInput.isBlank()) {
                consultation.setFollowUpDate(LocalDate.parse(followUpInput));
            }

            // Persist changes
            consultationManager.saveConsultation(consultation);
            System.out.println("Consultation updated successfully!");
        } catch (Exception e) {
            System.out.println("Error updating consultation: " + e.getMessage());
        }
    }

    private void listAllConsultations() {
        System.out.println("\n=== ALL CONSULTATIONS ===");
        consultationManager.displayConsultationList();
    }

    private void searchByPatientID() {
        System.out.print("Enter patient ID: ");
        String patientID = scanner.nextLine().trim();
        ConsultationInterface[] results = consultationManager.getConsultationsByPatientID(patientID);

        if (results.length == 0) {
            System.out.println("No consultations found for this patient.");
        } else {
            System.out.println("=== ALL CONSULTATIONS ===");
            for (ConsultationInterface c : results) {
                System.out.println(c);  // uses formatted toString()
            }
        }
    }

    private void searchByDoctorID() {
        System.out.print("Enter doctor ID: ");
        String doctorID = scanner.nextLine().trim();
        ConsultationInterface[] results = consultationManager.getConsultationsByDoctorID(doctorID);

        if (results.length == 0) {
            System.out.println("No consultations found for this doctor.");
        } else {
            System.out.println("=== ALL CONSULTATIONS ===");
            for (ConsultationInterface c : results) {
                System.out.println(c);  // will use the formatted toString()
            }
        }
    }
    
    private void removeConsultation() {
        System.out.print("Enter Consultation ID to remove: ");
        String consultationID = scanner.nextLine().trim();

        ConsultationInterface consultation = consultationManager.getConsultation(consultationID);
        if (consultation == null) {
            System.out.println("Consultation not found.");
            return;
        }

        System.out.println("Are you sure you want to remove this consultation? (Y/N): ");
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("Y")) {
            if (consultationManager.removeConsultation(consultationID)) {
                System.out.println("Consultation " + consultationID + " removed successfully.");
            } else {
                System.out.println("Failed to remove consultation.");
            }
        } else {
            System.out.println("Operation cancelled.");
        }
    }
}
