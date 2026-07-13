package boundary;

import entity_implementation.DoctorSchedule;
import entity_interface.*;
import java.util.Scanner;
import manager.*;

public class AdminUI {

    private final DoctorManager doctorManager;
    private final PatientManager patientManager;
    private final DoctorScheduleManager doctorScheduleManager;
    private final RoomManager roomManager;
    private final QueueTicketManager queueTicketManager;
    private final Scanner scanner;
    private final ConsultationManager consultationManager;
    private final PrescriptionManager prescriptionManager;
    private final MedicineManager medicineManager;
    private final TreatmentManager treatmentManager; // added
    private final AppointmentManager appointmentManager;

    public AdminUI(DoctorManager doctorManager,
            PatientManager patientManager,
            DoctorScheduleManager doctorScheduleManager,
            RoomManager roomManager,
            QueueTicketManager queueTicketManager,
            ConsultationManager consultationManager,
            TreatmentManager treatmentManager,
            PrescriptionManager prescriptionManager,
            MedicineManager medicineManager,
            AppointmentManager appointmentManager, // <--- add this
            Scanner scanner) {
        this.doctorManager = doctorManager;
        this.patientManager = patientManager;
        this.doctorScheduleManager = doctorScheduleManager;
        this.roomManager = roomManager;
        this.queueTicketManager = queueTicketManager;
        this.consultationManager = consultationManager;
        this.treatmentManager = treatmentManager;
        this.prescriptionManager = prescriptionManager;
        this.medicineManager = medicineManager;
        this.appointmentManager = appointmentManager; // <--- assign
        this.scanner = scanner;
    }

    private int getMenuChoice() {
        System.out.println("\n=== ADMIN MENU ===");
        System.out.println("1. Manage Patients");
        System.out.println("2. Manage Doctors & Schedules");
        System.out.println("3. Manage Rooms");
        System.out.println("4. Manage Queue Tickets");
        System.out.println("5. Manage Consultations");
        System.out.println("6. Manage Treatments");
        System.out.println("7. Manage Medications"); // updated
        System.out.println("8. Manage Appointments");
        System.out.println("0. Back");
        System.out.print("Enter choice: ");
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input!");
            return -1;
        }
    }

    public void start() {
        int choice;
        do {
            choice = getMenuChoice();
            switch (choice) {
                case 1 ->
                    managePatients();
                case 2 ->
                    manageDoctors();
                case 3 -> {
                    RoomUI roomUI = new RoomUI(roomManager, doctorManager, scanner);
                    roomUI.start();
                }
                case 4 ->
                    managePatientQueue();
                case 5 -> {
                    ConsultationUI consultationUI = new ConsultationUI(
                            consultationManager,
                            patientManager,
                            doctorManager,
                            roomManager,
                            queueTicketManager,
                            medicineManager,
                            scanner
                    );
                    consultationUI.start();
                }
                case 6 -> {
                    boundary.TreatmentUI tUI = new boundary.TreatmentUI(treatmentManager, scanner);
                    tUI.start();
                }
                case 7 ->
                    manageMedicines();
                case 8 ->
                    manageAppointments();
                case 0 ->
                    System.out.println("Returning to Role Menu...");
                default ->
                    System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 0);
    }

    private void manageAppointments() {
        int choice;
        do {
            System.out.println("\n=== APPOINTMENT MENU ===");
            System.out.println("1. Display All Appointments");
            System.out.println("2. Sort Appointments by Date");
            System.out.println("3. Sort Appointments by Doctor ID");
            System.out.println("4. Sort Appointments by Patient ID");
            System.out.println("5. Delete Appointment");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input!");
                choice = -1;
            }

            switch (choice) {
                case 1 -> {
                    // Display unsorted appointments
                    appointmentManager.displayAppointmentList();
                }
                case 2 -> {
                    // Sort by date and display
                    appointmentManager.displaySortedByDate();
                }
                case 3 -> {
                    // Sort by doctor ID and display
                    appointmentManager.displaySortedByDoctorID();
                }
                case 4 -> {
                    // Sort by patient ID and display
                    appointmentManager.displaySortedByPatientID();
                }
                case 5 ->
                    deleteAppointmentUI();
                case 0 ->
                    System.out.println("Returning to Admin Menu...");
                default ->
                    System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 0);
    }

    private void deleteAppointmentUI() {
        System.out.print("Enter Appointment ID to delete: ");
        String appointmentID = scanner.nextLine().trim();

        boolean success = appointmentManager.cancelAppointmentByID(appointmentID);
        if (success) {
            System.out.println("Appointment deleted successfully!");
        } else {
            System.out.println("Appointment ID not found.");
        }
    }

    // Admin medicines / dispense submenu
    private void manageMedicines() {
        int choice;
        do {
            System.out.println("\n=== MANAGE MEDICATIONS & DISPENSE ===");
            System.out.println("1. Display all medications");
            System.out.println("2. Display low stock medications");
            System.out.println("3. Dispense medication to patient (reduce stock)");
            System.out.println("4. Sort Medicines Menu");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input!");
                choice = -1;
            }

            switch (choice) {
                case 1 ->
                    medicineManager.displayAllMedicines();
                case 2 ->
                    medicineManager.displayLowStockMedicines();
                case 3 -> {
                    System.out.print("Enter Patient ID: ");
                    String pid = scanner.nextLine().trim();
                    if (!patientManager.containsPatient(pid)) {
                        System.out.println("Patient not found.");
                        break;
                    }
                    System.out.print("Enter Medicine ID: ");
                    String mid = scanner.nextLine().trim();
                    var med = medicineManager.getMedicine(mid);
                    if (med == null) {
                        break;
                    }
                    System.out.print("Enter quantity to dispense: ");
                    int qty;
                    try {
                        qty = Integer.parseInt(scanner.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid quantity.");
                        break;
                    }
                    if (qty <= 0) {
                        System.out.println("Quantity must be positive.");
                        break;
                    }
                    if (!medicineManager.checkStock(mid, qty)) {
                        System.out.println("Insufficient stock. Cannot dispense.");
                        break;
                    }
                    boolean ok = medicineManager.updateStock(mid, -qty);
                    if (ok) {
                        double unitPrice = 0.0;
                        try {
                            unitPrice = med.getPrice();
                        } catch (Throwable ignored) {
                        }
                        double medCost = unitPrice * qty;

                        System.out.println("Dispensed " + qty + " x " + medicineManager.getMedicineName(mid) + " to patient " + pid
                                + " | Total medicine cost: RM" + String.format("%.2f", medCost));

                        // record a treatment entry for this dispense so treatment history & billing includes the medicine cost
                        try {
                            String diagnosis = "Dispensed medicine";
                            String medicationText = medicineManager.getMedicineName(mid) + " (" + mid + ":" + qty + ")";
                            if (treatmentManager != null) {
                                // Use the two-cost overload: treatmentCost = 0.0, medicineCost = medCost
                                treatmentManager.addTreatmentForConsultation(
                                        "", // consultationID (none)
                                        pid, // patientID
                                        "", // doctorID (none)
                                        diagnosis, // diagnosis text (short)
                                        medicationText,
                                        new java.util.Date(),
                                        0.0, // treatment cost
                                        medCost // medicine cost
                                );
                            }
                        } catch (Exception e) {
                            System.out.println("Warning: failed to record treatment/dispense: " + e.getMessage());
                        }

                        // Optional: record prescription/dispense in PrescriptionManager if available
                        try {
                            if (prescriptionManager != null) {
                                // call prescriptionManager.recordDispense(...) if you have such API
                            }
                        } catch (Exception ignored) {
                        }
                    } else {
                        System.out.println("Failed to update stock.");
                    }
                }
                case 4 ->
                    sortMedicinesMenu();
                case 0 ->
                    System.out.println("Returning to Admin Menu...");
                default ->
                    System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    private void sortMedicinesMenu() {
        int choice;
        do {
            System.out.println("\n=== SORT MEDICATIONS ===");
            System.out.println("1. By ID");
            System.out.println("2. By Name");
            System.out.println("3. By Price");
            System.out.println("4. By Stock");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input!");
                choice = -1;
            }

            switch (choice) {
                case 1 ->
                    medicineManager.displaySortedById();
                case 2 ->
                    medicineManager.displaySortedByName();
                case 3 ->
                    medicineManager.displaySortedByPrice();
                case 4 ->
                    medicineManager.displaySortedByStock();
                case 0 ->
                    System.out.println("Returning to Medication Menu...");
                default ->
                    System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 0);
    }

    private void managePatients() {
        int choice;
        do {
            System.out.println("\n=== MANAGE PATIENTS ===");
            System.out.println("1. Add Patient");
            System.out.println("2. Display All Patients");
            System.out.println("3. Display Patients Sorted by Name");       // NEW
            System.out.println("4. Display Patients Sorted by Age");        // NEW
            System.out.println("5. Display Patients Sorted by Student ID"); // NEW
            System.out.println("6. Search Patient by ID");
            System.out.println("7. Remove Patient");
            System.out.println("8. Manage Patient Queue");                  // NEW
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input!");
                choice = -1;
            }

            switch (choice) {
                case 1 ->
                    addPatient();
                case 2 ->
                    displayAllPatients();
                case 3 ->
                    patientManager.displaySortedByName();        // call sorted by name
                case 4 ->
                    patientManager.displaySortedByAge();         // call sorted by age
                case 5 ->
                    patientManager.displaySortedByStudentID();   // call sorted by student ID
                case 6 ->
                    searchPatientById();
                case 7 ->
                    removePatient();
                case 8 ->
                    managePatientQueue();
                case 0 ->
                    System.out.println("Returning to Admin Menu...");
                default ->
                    System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 0);
    }

    private void addPatient() {
        System.out.print("Enter Patient ID (0 to cancel): ");
        String id = scanner.nextLine().trim();
        if (id.equals("0")) {
            return;
        }

        if (patientManager.containsPatient(id)) {
            System.out.println("Patient with this ID already exists!");
            return;
        }

        try {
            System.out.print("Enter Name: ");
            String name = scanner.nextLine().trim();
            utility.ValidationUtil.validatePatientName(name);

            System.out.print("Enter Age: ");
            int age = Integer.parseInt(scanner.nextLine().trim());
            utility.ValidationUtil.validatePatientAge(age);

            System.out.print("Enter Gender (M/F): ");
            String gender = scanner.nextLine().trim();

            System.out.print("Enter Email: ");
            String email = scanner.nextLine().trim();
            utility.ValidationUtil.validatePatientEmail(email);

            var newPatient = new entity_implementation.Patient(id, name, age, gender, email);
            if (patientManager.addPatient(newPatient)) {
                System.out.println("Patient added successfully!");
            } else {
                System.out.println("Failed to add patient.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid age: please enter a whole number.");
        } catch (IllegalArgumentException e) {
            System.out.println("Validation Error: " + e.getMessage());
        }
    }

    private void displayAllPatients() {
        PatientInterface[] patients = patientManager.getAllPatients();
        if (patients == null || patients.length == 0) {
            System.out.println("No patients found.");
            return;
        }

        System.out.println("\n=== PATIENT LIST ===");
        System.out.println("=================================================================================================");
        System.out.printf("| %-5s | %-10s | %-20s | %-5s | %-8s | %-30s |\n",
                "No", "Patient ID", "Name", "Age", "Gender", "Email");
        System.out.println("=================================================================================================");

        for (int i = 0; i < patients.length; i++) {
            PatientInterface p = patients[i];
            System.out.printf("| %-5d | %-10s | %-20s | %-5d | %-8s | %-30s |\n",
                    (i + 1),
                    p.getStudentID(),
                    p.getName(),
                    p.getAge(),
                    p.getGender(),
                    p.getEmail());
        }

        System.out.println("=================================================================================================");
    }

    private void searchPatientById() {
        System.out.print("Enter Patient ID to search: ");
        String id = scanner.nextLine().trim();

        var patient = patientManager.getPatient(id);
        if (patient == null) {
            System.out.println("Patient not found.");
        } else {
            System.out.println("\nPatient Found:");
            System.out.println("ID: " + patient.getStudentID());
            System.out.println("Name: " + patient.getName());
            System.out.println("Age: " + patient.getAge());
            System.out.println("Gender: " + patient.getGender());
            System.out.println("Email: " + patient.getEmail());
        }
    }

    private void removePatient() {
        System.out.print("Enter Patient ID to remove (0 to cancel): ");
        String id = scanner.nextLine().trim();
        if (id.equals("0")) {
            return; // cancel
        }
        if (!patientManager.containsPatient(id)) {
            System.out.println("Patient with ID " + id + " not found!");
            return;
        }

        boolean removed = patientManager.removePatient(id);
        if (removed) {
            System.out.println("Patient " + id + " removed successfully.");
        } else {
            System.out.println("Failed to remove patient.");
        }
    }

    private void manageDoctors() {
        int choice;
        do {
            System.out.println("\n=== MANAGE DOCTORS ===");
            System.out.println("1. Add Doctor");
            System.out.println("2. Display All Doctors");
            System.out.println("3. Display Doctors Sorted by First Name");      // NEW
            System.out.println("4. Display Doctors Sorted by Last Name");       // NEW
            System.out.println("5. Display Doctors Sorted by Age");             // NEW
            System.out.println("6. Display Doctors Sorted by Specialization");  // NEW
            System.out.println("7. Display Doctors Sorted by Doctor ID");       // NEW
            System.out.println("8. Search Doctor by ID");
            System.out.println("9. Remove Doctor");
            System.out.println("10. Manage Doctor Schedules"); // NEW submenu
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input!");
                choice = -1;
            }

            switch (choice) {
                case 1 ->
                    addDoctor();
                case 2 ->
                    displayAllDoctors();
                case 3 ->
                    doctorManager.displaySortedByFirstName();     // call sorted by first name
                case 4 ->
                    doctorManager.displaySortedByLastName();      // call sorted by last name
                case 5 ->
                    doctorManager.displaySortedByAge();           // call sorted by age
                case 6 ->
                    doctorManager.displaySortedBySpecialization();// call sorted by specialization
                case 7 ->
                    doctorManager.displaySortedByDoctorID();      // call sorted by doctor ID
                case 8 ->
                    searchDoctorById();
                case 9 ->
                    removeDoctor();
                case 10 ->
                    manageSchedules();                            // Jump to schedule submenu
                case 0 ->
                    System.out.println("Returning to Admin Menu...");
                default ->
                    System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 0);
    }

    private void manageSchedules() {
        int choice;
        do {
            System.out.println("\n=== MANAGE DOCTOR SCHEDULES ===");
            System.out.println("1. View All Doctor Schedules");
            System.out.println("2. Add Schedule");
            System.out.println("3. Delete Schedule");
            System.out.println("4. Update Schedule");
            System.out.println("5. Search Schedule by Doctor ID");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input!");
                choice = -1;
            }

            switch (choice) {
                case 1 ->
                    doctorScheduleManager.displayAllSchedules();
                case 2 ->
                    addSchedule();
                case 3 ->
                    deleteSchedule();
                case 4 ->
                    updateSchedule();
                case 5 ->
                    searchScheduleByDoctorId();
                case 0 ->
                    System.out.println("Returning to Manage Doctors...");
                default ->
                    System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 0);
    }

    private void addDoctor() {
        System.out.print("Enter Doctor ID (0 to cancel): ");
        String id = scanner.nextLine().trim();
        if (id.equals("0")) {
            return;
        }

        if (doctorManager.containsDoctor(id)) {
            System.out.println("Doctor with this ID already exists!");
            return;
        }

        try {
            System.out.print("Enter First Name: ");
            String firstName = scanner.nextLine().trim();
            utility.ValidationUtil.validateName(firstName);

            System.out.print("Enter Last Name: ");
            String lastName = scanner.nextLine().trim();
            utility.ValidationUtil.validateName(lastName);

            System.out.print("Enter Specialization: ");
            String specialization = scanner.nextLine().trim();
            utility.ValidationUtil.validateSpecialization(specialization);

            System.out.print("Enter Email: ");
            String email = scanner.nextLine().trim();
            utility.ValidationUtil.validateEmail(email);

            System.out.print("Enter Phone Number: ");
            String phone = scanner.nextLine().trim();
            utility.ValidationUtil.validatePhoneNumber(phone);

            System.out.print("Enter Status (Active/Inactive): ");
            String status = scanner.nextLine().trim();
            if (!status.equalsIgnoreCase("Active") && !status.equalsIgnoreCase("Inactive")) {
                System.out.println("Status must be 'Active' or 'Inactive'.");
                return;
            }

            System.out.print("Enter Age: ");
            int age = Integer.parseInt(scanner.nextLine().trim());
            utility.ValidationUtil.validateAge(age);

            System.out.print("Enter Gender (Male/Female/Other): ");
            String gender = scanner.nextLine().trim();

            var newDoctor = new entity_implementation.Doctor(
                    id, firstName, lastName, specialization,
                    email, phone, status, age, gender
            );

            if (doctorManager.addDoctor(newDoctor)) {
                System.out.println("Doctor added successfully!");
            } else {
                System.out.println("Failed to add doctor.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid age: please enter a whole number.");
        } catch (IllegalArgumentException e) {
            System.out.println("Validation Error: " + e.getMessage());
        }
    }

    private void displayAllDoctors() {
        DoctorInterface[] doctors = doctorManager.getAllDoctors();
        if (doctors.length == 0) {
            System.out.println("No doctors found.");
            return;
        }

        System.out.println("\n=== DOCTOR LIST ===");
        System.out.printf("%-10s %-20s %-20s %-25s %-15s %-10s %-5s %-10s%n",
                "ID", "Name", "Specialization", "Email", "Phone", "Status", "Age", "Gender");
        System.out.println("------------------------------------------------------------------------------------------------------------------------");

        for (DoctorInterface d : doctors) {
            System.out.printf("%-10s %-20s %-20s %-25s %-15s %-10s %-5d %-10s%n",
                    d.getDoctorID(),
                    d.getFullName(),
                    d.getSpecialization(),
                    d.getEmail(),
                    d.getPhoneNumber(),
                    d.getStatus(),
                    d.getAge(),
                    d.getGender());
        }
    }

    private void searchDoctorById() {
        System.out.print("Enter Doctor ID to search: ");
        String id = scanner.nextLine().trim();

        var doctor = doctorManager.getDoctor(id);
        if (doctor == null) {
            System.out.println("Doctor not found.");
        } else {
            System.out.println("\nDoctor Found:");
            System.out.println("ID: " + doctor.getDoctorID());
            System.out.println("Name: " + doctor.getFullName());
            System.out.println("Specialization: " + doctor.getSpecialization());
            System.out.println("Email: " + doctor.getEmail());
        }
    }

    private void removeDoctor() {
        System.out.print("Enter Doctor ID to remove (0 to cancel): ");
        String id = scanner.nextLine().trim();
        if (id.equals("0")) {
            return;
        }

        if (!doctorManager.containsDoctor(id)) {
            System.out.println("Doctor with ID " + id + " not found!");
            return;
        }

        boolean removed = doctorManager.removeDoctor(id);
        if (removed) {
            System.out.println("Doctor " + id + " removed successfully.");
        } else {
            System.out.println("Failed to remove doctor.");
        }
    }

    private void addSchedule() {
        System.out.print("Enter Doctor ID: ");
        String doctorId = scanner.nextLine().trim();
        DoctorInterface doctor = doctorManager.getDoctor(doctorId);
        if (doctor == null) {
            System.out.println("Doctor not found with ID: " + doctorId);
            return;
        }
        String doctorName = doctor.getFullName();

        System.out.print("Enter Day (e.g., Mon, Tue, Wed): ");
        String day = scanner.nextLine().trim();
        if (!day.matches("(?i)Mon|Tue|Wed|Thu|Fri|Sat")) {
            System.out.println("Invalid day. Use Mon, Tue, Wed, Thu, Fri, Sat.");
            return;
        }

        System.out.print("Enter Room ID (e.g., R01): ");
        String roomId = scanner.nextLine().trim();
        if (roomId.isEmpty()) {
            System.out.println("Room ID cannot be empty.");
            return;
        }

        System.out.print("Enter Start Time (HH:mm): ");
        String startTime = scanner.nextLine().trim();
        if (!startTime.matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            System.out.println("Invalid start time format. Use HH:mm (e.g., 09:00).");
            return;
        }

        System.out.print("Enter End Time (HH:mm): ");
        String endTime = scanner.nextLine().trim();
        if (!endTime.matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            System.out.println("Invalid end time format. Use HH:mm (e.g., 15:30).");
            return;
        }

        if (startTime.compareTo(endTime) >= 0) {
            System.out.println("End time must be after start time.");
            return;
        }

        DoctorSchedule schedule = new DoctorSchedule(
                doctorId,
                doctorName,
                day,
                startTime,
                endTime,
                roomId,
                true
        );

        if (doctorScheduleManager.addSchedule(schedule)) {
            System.out.println("Schedule added successfully.");
        } else {
            System.out.println("Failed to add schedule (maybe duplicate?).");
        }
    }

    private void deleteSchedule() {
        System.out.print("Enter Doctor ID: ");
        String doctorId = scanner.nextLine().trim();
        if (doctorId.isEmpty()) {
            System.out.println("Doctor ID cannot be empty.");
            return;
        }

        System.out.print("Enter Day to remove (e.g., Mon, Tue): ");
        String day = scanner.nextLine().trim();
        if (!day.matches("(?i)Mon|Tue|Wed|Thu|Fri|Sat")) {
            System.out.println("Invalid day.");
            return;
        }

        if (doctorScheduleManager.removeSchedule(doctorId, day)) {
            System.out.println("Schedule removed successfully.");
        } else {
            System.out.println("Failed to remove schedule (not found).");
        }
    }

    private void updateSchedule() {
        System.out.print("Enter Doctor ID: ");
        String doctorId = scanner.nextLine().trim();
        if (doctorId.isEmpty()) {
            System.out.println("Doctor ID cannot be empty.");
            return;
        }

        System.out.print("Enter Day to update (e.g., Mon, Tue): ");
        String day = scanner.nextLine().trim();
        if (!day.matches("(?i)Mon|Tue|Wed|Thu|Fri|Sat")) {
            System.out.println("Invalid day.");
            return;
        }

        DoctorScheduleInterface existingSchedule = doctorScheduleManager.getScheduleByDoctorAndDay(doctorId, day);
        if (existingSchedule == null) {
            System.out.println("No schedule found for Doctor ID " + doctorId + " on " + day);
            return;
        }

        System.out.print("Enter New Start Time (HH:mm): ");
        String newStart = scanner.nextLine().trim();
        if (!newStart.matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            System.out.println("Invalid time format.");
            return;
        }

        System.out.print("Enter New End Time (HH:mm): ");
        String newEnd = scanner.nextLine().trim();
        if (!newEnd.matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            System.out.println("Invalid time format.");
            return;
        }

        if (newStart.compareTo(newEnd) >= 0) {
            System.out.println("End time must be after start time.");
            return;
        }

        System.out.print("Enter New Room ID: ");
        String newRoom = scanner.nextLine().trim();
        if (newRoom.isEmpty()) {
            System.out.println("Room ID cannot be empty.");
            return;
        }

        existingSchedule.setStartTime(newStart);
        existingSchedule.setEndTime(newEnd);
        ((DoctorSchedule) existingSchedule).setRoomId(newRoom);

        if (doctorScheduleManager.updateSchedule((DoctorSchedule) existingSchedule)) {
            System.out.println("Schedule updated successfully.");
        } else {
            System.out.println("Failed to update schedule.");
        }
    }

    private void searchScheduleByDoctorId() {
        System.out.print("Enter Doctor ID to search schedule: ");
        String doctorId = scanner.nextLine().trim();
        if (doctorId.isEmpty()) {
            System.out.println("Doctor ID cannot be empty.");
            return;
        }

        String scheduleInfo = doctorScheduleManager.getFormattedSchedule(doctorId);
        if (scheduleInfo == null || scheduleInfo.isEmpty()) {
            System.out.println("No schedules found for Doctor ID " + doctorId);
        } else {
            System.out.println(scheduleInfo);
        }
    }

    // =========================
    // Admin-facing Patient Queue management
    // Uses system queue (QueueTicketManager) for enqueue; local PatientManager queue remains admin-only staging.
    // =========================
    private void managePatientQueue() {
        int choice;
        do {
            System.out.println("\n=== PATIENT QUEUE MANAGEMENT ===");
            System.out.println("1. Enqueue patient by ID (system queue)");
            System.out.println("2. Dequeue next patient (show ticket)");
            System.out.println("3. View patient queue (with tickets)");
            System.out.println("4. Remove patient by ticket number");
            System.out.println("5. Clear patient queue");
            System.out.println("6. Sort and display tickets");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                choice = -1;
            }

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter Patient ID to enqueue: ");
                    String pid = scanner.nextLine().trim();

                    if (queueTicketManager.isPatientInQueue(pid)) {
                        System.out.println("Patient is already in queue.");
                        break;
                    }

                    var ticket = queueTicketManager.addTicket(pid);
                    if (ticket != null) {
                        System.out.println("Enqueued: TicketNo=" + ticket.getTicketNumber()
                                + ", PatientID=" + ticket.getPatientID()
                                + ", Room=" + ticket.getRoomID()
                                + ", ConsultationID=" + ticket.getConsultationID());
                    } else {
                        System.out.println("Failed to enqueue patient.");
                    }
                }
                case 2 -> {
                    var t = queueTicketManager.dequeueTicket();
                    if (t != null) {
                        System.out.println("Dequeued: TicketNo=" + t.getTicketNumber() + " PatientID=" + t.getPatientID());

                        // Get the consultation for this patient
                        String patientID = t.getPatientID();
                        ConsultationInterface[] consultations = consultationManager.getConsultationsByPatientID(patientID);

                        if (consultations.length > 0) {
                            // Assuming you pick the first pending consultation
                            ConsultationInterface c = null;
                            for (ConsultationInterface temp : consultations) {
                                if (temp.getStatus().equalsIgnoreCase("pending")) {
                                    c = temp;
                                    break;
                                }
                            }

                            if (c != null) {
                                c.setStatus("Consulting");
                                consultationManager.saveConsultation(c); // persist changes if needed
                                System.out.println("Consultation ID " + c.getConsultationID() + " status set to CONSULTING.");
                            } else {
                                System.out.println("No pending consultation found for this patient.");
                            }
                        } else {
                            System.out.println("No consultation found for this patient.");
                        }
                    } else {
                        System.out.println("No tickets to dequeue.");
                    }
                }
                case 3 ->
                    queueTicketManager.displayQueue();
                case 4 -> {
                    System.out.print("Enter ticket number to remove: ");
                    try {
                        int tno = Integer.parseInt(scanner.nextLine());
                        // You need to implement remove by ticket number in QueueTicketManager if not done
                        boolean removed = queueTicketManager.removeTicketByNumber(tno);
                        System.out.println(removed ? "Removed ticket " + tno : "Ticket not found.");
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid ticket number.");
                    }
                }
                case 5 -> {
                    System.out.print("Confirm clear all tickets? (Y/N): ");
                    String confirm = scanner.nextLine().trim();
                    if (confirm.equalsIgnoreCase("Y")) {
                        queueTicketManager.clearAllTickets();
                        System.out.println("Cleared all system queue tickets.");
                    } else {
                        System.out.println("Cancelled.");
                    }
                }
                case 6 ->
                    sortQueueMenu();
                case 0 ->
                    System.out.println("Returning to Admin Menu...");
                default ->
                    System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    private void sortQueueMenu() {
        int choice;
        do {
            System.out.println("\n=== SORT PATIENT QUEUE ===");
            System.out.println("1. Sort by Ticket Number");
            System.out.println("2. Sort by Patient ID");
            System.out.println("3. Sort by Room ID");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                choice = -1;
            }

            switch (choice) {
                case 1 ->
                    queueTicketManager.displaySortedByTicketNumber();
                case 2 ->
                    queueTicketManager.displaySortedByPatientID();
                case 3 ->
                    queueTicketManager.displaySortedByRoomID();
                case 0 ->
                    System.out.println("Returning to Queue Menu...");
                default ->
                    System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }
}
