package boundary;

import entity_interface.ConsultationInterface;
import manager.*;
import entity_interface.DoctorInterface;
import java.util.Scanner;
import utility.ValidationUtil;

public class DoctorUI {
    private final DoctorManager doctorManager;
    private final ConsultationManager consultationManager;
    private final DoctorScheduleManager doctorScheduleManager;
    private final RoomManager roomManager;
    private final MedicineManager medicineManager;
    private final Scanner scanner;

    private DoctorInterface currentDoctor; 

    public DoctorUI(DoctorManager doctorManager,
                    ConsultationManager consultationManager,
                    DoctorScheduleManager doctorScheduleManager,
                    RoomManager roomManager,
                    MedicineManager medicineManager,
                    Scanner scanner) {
        this.doctorManager = doctorManager;
        this.consultationManager = consultationManager;
        this.doctorScheduleManager = doctorScheduleManager;
        this.roomManager = roomManager;
        this.medicineManager = medicineManager;
        this.scanner = scanner;
    }

    public void start() {
        int choice;
        do {
            choice = getMenuChoice();
            switch (choice) {
                case 1 -> registerDoctor();
                case 2 -> manageSchedules();
                case 3 -> searchPatientConsultation();
                case 4 -> editDoctorProfile();
                case 5 -> manageConsultation();
                case 6 -> fillUpConsultation();
                case 0 -> System.out.println("Returning to Main Menu...");
                default -> System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 0);
    }

    private int getMenuChoice() {
        System.out.println("\n=== Doctor Menu ===");
        System.out.println("1. Login Doctor");
        System.out.println("2. Manage Doctor Schedules");
        System.out.println("3. Search patient consultation");
        System.out.println("4. Edit Doctor Profile");
        System.out.println("5. Manage consultation");
        System.out.println("6. Fill up pending consultation");
        System.out.println("0. Back to Main Menu");
        System.out.print("Enter your choice: ");

        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter a number (0-6).");
            return -1; // Return an invalid choice so the loop continues
        }
    }

    // ========== Menu Functions ==========

    private void registerDoctor() {
        System.out.print("Enter Doctor ID: ");
        String doctorID = scanner.nextLine().trim();
        DoctorInterface doctor = doctorManager.getDoctor(doctorID);
        if (doctor != null) {
            currentDoctor = doctor;
            System.out.println("Doctor " + doctor.getFirstName() + " logged in successfully!");
        } else {
            System.out.println("Doctor not found. Please ensure you are registered in the system.");
        }
    }

    private void manageSchedules() {
        if (doctorScheduleManager == null || roomManager == null) {
            System.out.println("Schedule management not available in this mode.");
            return;
        }
        if (currentDoctor == null) {
            System.out.println("Please register/login first.");
            return;
        }
        DoctorScheduleUI scheduleUI = new DoctorScheduleUI(
                doctorScheduleManager,
                doctorManager,
                roomManager,
                scanner
        );
        scheduleUI.start();
    }

    private void searchPatientConsultation() {
        if (currentDoctor == null) {
            System.out.println("Please login/register first.");
            return;
        }

        System.out.print("Enter Patient ID to search consultations: ");
        String patientID = scanner.nextLine().trim();

        // Get all consultations of this patient
        var consultations = consultationManager.getConsultationsByPatientID(patientID);

        if (consultations.length == 0) {
            System.out.println("No consultations found for Patient ID: " + patientID);
            return;
        }

        System.out.println("\n=== Consultations for Patient ID: " + patientID + " ===");
        for (var consult : consultations) {
            if (consult != null && consult.getDoctorID().equals(currentDoctor.getDoctorID())) {
                System.out.println(consult);
            }
        }
    }

    // Validates every field before mutating currentDoctor, so a validation
    // failure on a later field can never leave earlier fields half-applied
    // while the user is told the whole edit failed.
    private void editDoctorProfile() {
        if (currentDoctor == null) {
            System.out.println("Please login/register first.");
            return;
        }

        String newFirstName = null, newLastName = null, newEmail = null;
        Integer newAge = null;

        try {
            System.out.print("Enter new first name (leave blank to keep current, 0 to quit): ");
            String firstName = scanner.nextLine().trim();
            if (firstName.equals("0")) return;
            if (!firstName.isBlank()) {
                ValidationUtil.validateDoctorName(firstName);
                newFirstName = firstName;
            }

            System.out.print("Enter new last name (leave blank to keep current, 0 to quit): ");
            String lastName = scanner.nextLine().trim();
            if (lastName.equals("0")) return;
            if (!lastName.isBlank()) {
                ValidationUtil.validateDoctorName(lastName); // reuse name validation
                newLastName = lastName;
            }

            System.out.print("Enter new age (leave blank to keep current, 0 to quit): ");
            String ageInput = scanner.nextLine().trim();
            if (ageInput.equals("0")) return;
            if (!ageInput.isBlank()) {
                int age = Integer.parseInt(ageInput);
                ValidationUtil.validateDoctorAge(age);
                newAge = age;
            }

            System.out.print("Enter new email (leave blank to keep current, 0 to quit): ");
            String email = scanner.nextLine().trim();
            if (email.equals("0")) return;
            if (!email.isBlank()) {
                ValidationUtil.validateDoctorEmail(email);
                newEmail = email;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid age: please enter a whole number. No changes were made.");
            return;
        } catch (IllegalArgumentException e) {
            System.out.println("Validation Error: " + e.getMessage() + " No changes were made.");
            return;
        }

        // All provided fields passed validation — apply them together.
        if (newFirstName != null) currentDoctor.setFirstName(newFirstName);
        if (newLastName != null) currentDoctor.setLastName(newLastName);
        if (newAge != null) currentDoctor.setAge(newAge);
        if (newEmail != null) currentDoctor.setEmail(newEmail);

        doctorManager.updateDoctor(currentDoctor.getDoctorID(), currentDoctor);
        System.out.println("Profile updated successfully.");
    }
    
    private void manageConsultation() {
        if (currentDoctor == null) {
            System.out.println("Please login/register first.");
            return;
        }

        System.out.print("Enter Consultation ID to fill up: ");
        String consultationID = scanner.nextLine().trim();

        ConsultationInterface consultation = consultationManager.getConsultation(consultationID);
        if (consultation == null) {
            System.out.println("Consultation not found.");
            return;
        }

        // Check if doctor owns this consultation
        if (!consultation.getDoctorID().equals(currentDoctor.getDoctorID())) {
            System.out.println("You can only fill up your own consultations.");
            return;
        }

        // Check status
        if (!consultation.getStatus().equalsIgnoreCase("consulted")) {
            System.out.println("This consultation cannot be managed. Current status: " + consultation.getStatus());
            return;
        }

        System.out.println("\n=== Consultation Details ===");
        System.out.println("Leave it empty to keep existing data.");
        System.out.println("Consultation ID : " + consultation.getConsultationID());
        System.out.println("Patient ID      : " + consultation.getPatientID());
        System.out.println("Doctor ID       : " + consultation.getDoctorID());

        try {
            // Diagnosis
            System.out.print("Enter Diagnosis: ");
            String diagnosis = scanner.nextLine().trim();
            if (!diagnosis.isBlank()) {
                consultation.setDiagnosis(diagnosis);
            }

            // Description
            System.out.print("Enter Description: ");
            String description = scanner.nextLine().trim();
            if (!description.isBlank()) {
                consultation.setDescription(description);
            }

            // Prescribed Medicines (replace existing)
            System.out.print("Enter Prescribed Medicines (comma separated MED IDs): ");
            String meds = scanner.nextLine().trim();
            if (!meds.isBlank()) {
                StringBuilder validMeds = new StringBuilder();
                String[] medArray = meds.split(",");
                for (String medId : medArray) {
                    medId = medId.trim();
                    if (medicineManager.getMedicine(medId) != null) {
                        if (validMeds.length() > 0) {
                            validMeds.append(", ");
                        }
                        validMeds.append(medId);
                    } else {
                        System.out.println("Medicine ID " + medId + " not found. Skipping it.");
                    }
                }
                consultation.setPrescribedMedicines(validMeds.toString());
            }

            System.out.println("Consultation Date : " + consultation.getConsultationDate());

            // Follow-up Date
            System.out.print("Enter Follow-up Date (yyyy-mm-dd) or leave blank: ");
            String dateInput = scanner.nextLine().trim();
            if (!dateInput.isBlank()) {
                consultation.setFollowUpDate(java.time.LocalDate.parse(dateInput));
            }

            System.out.println("Room            : " + consultation.getRoom());
            System.out.println("============================\n");

            // Persist changes
            consultationManager.saveConsultation(consultation);

            System.out.println("Consultation updated successfully!");
        } catch (Exception e) {
            System.out.println("Error updating consultation: " + e.getMessage());
        }
    }
    
    private void fillUpConsultation() {
        if (currentDoctor == null) {
            System.out.println("Please login/register first.");
            return;
        }

        System.out.print("Enter Consultation ID to fill up: ");
        String consultationID = scanner.nextLine().trim();

        ConsultationInterface consultation = consultationManager.getConsultation(consultationID);
        if (consultation == null) {
            System.out.println("Consultation not found.");
            return;
        }

        // Check if doctor owns this consultation
        if (!consultation.getDoctorID().equals(currentDoctor.getDoctorID())) {
            System.out.println("You can only fill up your own consultations.");
            return;
        }

        // Check status
        if (!consultation.getStatus().equalsIgnoreCase("consulting")) {
            System.out.println("Cannot fill up this consultation. Current status: " + consultation.getStatus());
            return;
        }

        System.out.println("\n=== Consultation Details ===");
        System.out.println("Leave it empty to keep existing data.");
        System.out.println("Consultation ID : " + consultation.getConsultationID());
        System.out.println("Patient ID      : " + consultation.getPatientID());
        System.out.println("Doctor ID       : " + consultation.getDoctorID());

        try {
            // Diagnosis
            System.out.print("Enter Diagnosis: ");
            String diagnosis = scanner.nextLine().trim();
            if (!diagnosis.isBlank()) {
                consultation.setDiagnosis(diagnosis);
            }

            // Description
            System.out.print("Enter Description: ");
            String description = scanner.nextLine().trim();
            if (!description.isBlank()) {
                consultation.setDescription(description);
            }

            // Prescribed Medicines (replace existing)
            System.out.print("Enter Prescribed Medicines (comma separated MED IDs): ");
            String meds = scanner.nextLine().trim();
            if (!meds.isBlank()) {
                StringBuilder validMeds = new StringBuilder();
                String[] medArray = meds.split(",");
                for (String medId : medArray) {
                    medId = medId.trim();
                    if (medicineManager.getMedicine(medId) != null) {
                        if (validMeds.length() > 0) {
                            validMeds.append(", ");
                        }
                        validMeds.append(medId);
                    } else {
                        System.out.println("Medicine ID " + medId + " not found. Skipping it.");
                    }
                }
                consultation.setPrescribedMedicines(validMeds.toString());
            }

            System.out.println("Consultation Date : " + consultation.getConsultationDate());

            // Follow-up Date
            System.out.print("Enter Follow-up Date (yyyy-mm-dd) or leave blank: ");
            String dateInput = scanner.nextLine().trim();
            if (!dateInput.isBlank()) {
                consultation.setFollowUpDate(java.time.LocalDate.parse(dateInput));
            }

            System.out.println("Room            : " + consultation.getRoom());
            System.out.println("============================\n");
               
            consultation.setStatus("consulted");
            // Persist changes
            consultationManager.saveConsultation(consultation);
            
            String roomID = consultation.getRoom();
            if (roomID != null) {
                boolean free = roomManager.freeRoom(roomID);
                if (free) {
                    System.out.println("");
                }
            }
            System.out.println("Consultation updated successfully!");
        } catch (Exception e) {
            System.out.println("Error updating consultation: " + e.getMessage());
        }
    }





}
