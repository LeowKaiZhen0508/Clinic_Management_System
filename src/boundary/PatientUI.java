package boundary;

import customizeADT.CustomizeADT;
import entity_implementation.Appointment;
import entity_implementation.Consultation;
import entity_implementation.DoctorSchedule;
import entity_implementation.Patient;
import entity_interface.AppointmentInterface;
import entity_interface.ConsultationInterface;
import entity_interface.DoctorInterface;
import entity_interface.DoctorScheduleInterface;
import entity_interface.MedicineInterface;
import entity_interface.PatientInterface;
import entity_interface.PaymentInterface;
import entity_interface.PrescriptionInterface;
import entity_interface.QueueTicketInterface;
import entity_interface.RoomInterface;
import java.time.LocalDate;
import java.util.Date;
import java.util.Scanner;
import java.util.function.Supplier;
import manager.AppointmentManager;
import manager.ConsultationManager;
import manager.DoctorManager;
import manager.DoctorScheduleManager;
import manager.MedicineManager;
import manager.PatientManager;
import manager.PaymentManager;
import manager.PrescriptionManager;
import manager.QueueTicketManager;
import manager.RoomManager;
import manager.TreatmentManager;
import utility.ValidationUtil;

public class PatientUI {

    private final PatientManager patientManager;
    private final QueueTicketManager queueTicketManager;
    private final ConsultationManager consultationManager;
    private final RoomManager roomManager;
    private final Scanner scanner;
    private PatientInterface currentPatient;
    private final PrescriptionManager prescriptionManager;
    private final MedicineManager medicineManager;
    private final TreatmentManager treatmentManager; // new
    private final PaymentManager paymentManager;     // new
    private final AppointmentManager appointmentManager;
    private final DoctorManager doctorManager;
    private final DoctorScheduleManager doctorScheduleManager;

    public PatientUI(PatientManager patientManager,
            QueueTicketManager queueTicketManager,
            ConsultationManager consultationManager,
            RoomManager roomManager,
            PrescriptionManager prescriptionManager,
            MedicineManager medicineManager,
            TreatmentManager treatmentManager,
            PaymentManager paymentManager,
            AppointmentManager appointmentManager, // added
            DoctorManager doctorManager, // added
            DoctorScheduleManager doctorScheduleManager, // added
            Scanner scanner) {
        this.patientManager = patientManager;
        this.queueTicketManager = queueTicketManager;
        this.consultationManager = consultationManager;
        this.roomManager = roomManager;
        this.prescriptionManager = prescriptionManager;
        this.medicineManager = medicineManager;
        this.treatmentManager = treatmentManager;
        this.paymentManager = paymentManager;
        this.appointmentManager = appointmentManager;       // assign
        this.doctorManager = doctorManager;                 // assign
        this.doctorScheduleManager = doctorScheduleManager; // assign
        this.scanner = scanner;
    }

    public void start() {
        int choice;
        do {
            System.out.println("\n=== PATIENT MAIN MENU ===");
            System.out.println("1. Walk-in");
            System.out.println("2. Appointment");
            System.out.println("3. View Profile");
            System.out.println("4. Edit Profile");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input!");
                choice = -1;
            }

            switch (choice) {
                case 1 ->
                    walkInMenuHandler(); // call the handler, not the menu itself
                case 2 ->
                    appointmentMenu();   // your existing appointment handling
                case 3 ->
                    viewProfile();
                case 4 ->
                    editProfile();
                case 0 ->
                    System.out.println("Exiting Patient Menu...");
                default ->
                    System.out.println("Invalid choice! Try again.");
            }

        } while (choice != 0);
    }

    private void appointmentMenu() {
        int choice;
        do {
            System.out.println("\n=== APPOINTMENT MENU ===");
            System.out.println("1. Register / Login as Patient");
            System.out.println("2. Book Appointment");
            System.out.println("3. Check Appointment");
            System.out.println("4. Cancel Appointment");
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
                    registerPatient();
                case 2 ->
                    bookAppointment();
                case 3 ->
                    checkAppointment();
                case 4 ->
                    cancelAppointment();
                case 0 ->
                    System.out.println("Returning to Main Menu...");
                default ->
                    System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 0);
    }

    private int walkInMenu() {
        System.out.println("\n=== PATIENT MENU ===");
        System.out.println("1. Register / Login as Patient");
        System.out.println("2. Get Queue Ticket");
        System.out.println("3. Get Medicine");
        System.out.println("4. Payments");
        System.out.println("5. Check-in Appointment"); // new
        System.out.println("0. Back");
        System.out.print("Enter choice: ");
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input!");
            return -1;
        }
    }

    private void walkInMenuHandler() {
        int choice;
        do {
            choice = walkInMenu(); // get the user's input
            switch (choice) {
                case 1 ->
                    registerPatient();       // Login as Patient
                case 2 ->
                    getQueueTicket();        // Get Queue Ticket
                case 3 ->
                    getMedicine();           // Get Medicine
                case 4 ->
                    paymentsMenu();          // Payments
                case 5 ->
                    checkInAppointment();    // New check-in appointment
                case 0 ->
                    System.out.println("Returning to main menu...");
                default ->
                    System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 0);
    }

    private void checkInAppointment() {
        ensurePatientRegistered(); // make sure patient is logged in
        if (currentPatient == null) {
            return;
        }

        System.out.print("Enter Appointment ID to check in: ");
        String appID = scanner.nextLine().trim();

        AppointmentInterface appointment = appointmentManager.getAppointment(appID);
        if (appointment == null) {
            System.out.println("Appointment not found.");
            return;
        }

        // Check patient ID
        if (!appointment.getPatientID().equals(currentPatient.getStudentID())) {
            System.out.println("This appointment does not belong to you.");
            return;
        }

        // Check date
        if (!appointment.getDate().equals(LocalDate.now())) {
            System.out.println("Appointment is not scheduled for today.");
            return;
        }

        // Check time: current time must fall within the booked "HH:mm-HH:mm" timeslot
        String currentTime = java.time.LocalTime.now().withSecond(0).withNano(0).toString();
        String timeslot = appointment.getTimeslot();
        String[] range = (timeslot != null) ? timeslot.split("-") : new String[0];
        if (range.length != 2 || currentTime.compareTo(range[0]) < 0 || currentTime.compareTo(range[1]) >= 0) {
            System.out.println("Appointment is not at this time. Current time: " + currentTime
                    + ", scheduled: " + timeslot);
            return;
        }

        // Occupy the room that was booked for this appointment
        String roomID = appointment.getRoomID();
        RoomInterface room = (roomID != null) ? roomManager.getRoom(roomID) : null;
        if (room == null || !room.isAvailable()) {
            System.out.println("Room is not available for check-in.");
            return;
        }
        roomManager.occupyRoom(roomID, currentPatient.getStudentID());

        // Update appointment status
        appointment.setStatus("Checked-in");
        appointmentManager.save();

        System.out.println("Check-in successful! Room " + roomID + " is now occupied. You may now see the doctor.");
    }
    // ================= Menu Operations =================

    private void registerPatient() {
        try {
            System.out.print("Enter Student ID (0 to cancel): ");
            String id = scanner.nextLine().trim();
            if (id.equals("0")) {
                return;
            }

            if (patientManager.containsPatient(id)) {
                System.out.println("Login in successfully.");
                currentPatient = patientManager.getPatient(id);
                return;
            }

            System.out.print("Enter Name (0 to cancel): ");
            String name = scanner.nextLine().trim();
            if (name.equals("0")) {
                return;
            }
            ValidationUtil.validatePatientName(name);

            System.out.print("Enter Age (0 to cancel): ");
            String ageInput = scanner.nextLine().trim();
            if (ageInput.equals("0")) {
                return;
            }
            int age = Integer.parseInt(ageInput);
            ValidationUtil.validatePatientAge(age);

            System.out.print("Enter Gender (M/F, 0 to cancel): ");
            String gender = scanner.nextLine().trim();
            if (gender.equals("0")) {
                return;
            }

            System.out.print("Enter Email (0 to cancel): ");
            String email = scanner.nextLine().trim();
            if (email.equals("0")) {
                return;
            }
            ValidationUtil.validatePatientEmail(email);

            PatientInterface newPatient = new Patient(id, name, age, gender, email);
            if (patientManager.addPatient(newPatient)) {
                currentPatient = newPatient;
                System.out.println("Patient registered successfully!");
            } else {
                System.out.println("Failed to register patient.");
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Validation Error: " + e.getMessage());
        }
    }

    private void viewProfile() {
        ensurePatientRegistered();

        System.out.println("\n=== My Profile ===");
        System.out.println("ID: " + currentPatient.getStudentID());
        System.out.println("Name: " + currentPatient.getName());
        System.out.println("Age: " + currentPatient.getAge());
        System.out.println("Gender: " + currentPatient.getGender());
        System.out.println("Email: " + currentPatient.getEmail());

        // summary counts
        int consultCount = 0;
        int treatmentCount = 0;
        int pendingPrescCount = 0;
        try {
            Object[] consAll = consultationManager.getConsultationsByPatientID(currentPatient.getStudentID());
            if (consAll != null) {
                consultCount = consAll.length;
            }
        } catch (Exception ignored) {
        }
        try {
            var tadt = treatmentManager == null ? null : treatmentManager.getAllTreatments();
            if (tadt != null) {
                Object[] tkeys = tadt.keys();
                if (tkeys != null) {
                    for (Object k : tkeys) {
                        var t = tadt.get((String) k);
                        if (t != null && currentPatient.getStudentID().equals(t.getPatientID())) {
                            treatmentCount++;
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        try {
            PrescriptionInterface[] pending = prescriptionManager.getPendingPrescriptionsByPatient(currentPatient.getStudentID());
            pendingPrescCount = (pending == null) ? 0 : pending.length;
        } catch (Exception ignored) {
        }

        System.out.printf("\nSummary: %d consultations | %d treatments | %d pending prescriptions%n",
                consultCount, treatmentCount, pendingPrescCount);

        // show recent consultations (3 most recent) with recommended next steps
        ConsultationInterface[] cons = consultationManager.getConsultationsByPatientID(currentPatient.getStudentID());
        if (cons != null && cons.length > 0) {
            System.out.println("\nRecent Consultations (latest first):");
            int start = Math.max(0, cons.length - 3);
            for (int i = cons.length - 1; i >= start; i--) {
                ConsultationInterface c = cons[i];
                String cid = nullSafe(c::getConsultationID);
                String did = nullSafe(c::getDoctorID);
                String diag = nullSafe(c::getDiagnosis);
                String date = nullSafe(c::getConsultationDate);
                // obtain room via reflection (try several possible getter names)
                String room = nullSafe(() -> {
                    try {
                        String[] candidates = {"getRoomID", "getRoomId", "getRoom"};
                        for (String mname : candidates) {
                            try {
                                java.lang.reflect.Method m = c.getClass().getMethod(mname);
                                Object res = m.invoke(c);
                                if (res != null) {
                                    return res;
                                }
                            } catch (Exception ignored) {
                                /* try next */ }
                        }
                    } catch (Throwable ignored) {
                    }
                    return "";
                });
                System.out.printf("- %s | Doctor: %s | Room: %s | Date: %s%n  Diagnosis: %s%n",
                        cid, did, room.isEmpty() ? "N/A" : room, date.isEmpty() ? "N/A" : date, diag.isEmpty() ? "N/A" : diag);

                // recommendation heuristics
                String rec = "No specific recommendations.";
                if (diag.toLowerCase().contains("follow")) {
                    rec = "Recommend follow-up consultation.";
                } else if (diag.toLowerCase().contains("fever") || diag.toLowerCase().contains("infection")) {
                    rec = "Monitor symptoms; if persists >48hrs return for review.";
                } else if (diag.toLowerCase().contains("covid") || diag.toLowerCase().contains("pneumonia")) {
                    rec = "Isolate as needed and follow doctor's instructions.";
                }
                System.out.println("  Recommended: " + rec);
            }
        } else {
            System.out.println("\nNo consultations yet.");
        }

        // show recent treatments (3 most recent) with details and recommendations
        if (treatmentManager != null) {
            CustomizeADT<String, entity_interface.TreatmentInterface, entity_interface.TreatmentInterface> tadt = treatmentManager.getAllTreatments();
            if (tadt != null) {
                System.out.println("\nRecent Treatments (latest first):");
                Object[] tkeys = tadt.keys();
                if (tkeys == null || tkeys.length == 0) {
                    System.out.println(" None");
                } else {
                    int printed = 0;
                    for (int i = tkeys.length - 1; i >= 0 && printed < 3; i--) {
                        Object k = tkeys[i];
                        entity_interface.TreatmentInterface t = tadt.get((String) k);
                        if (t == null) {
                            continue;
                        }
                        if (!currentPatient.getStudentID().equals(t.getPatientID())) {
                            continue;
                        }

                        String tid = nullSafe(() -> {
                            try {
                                return ((entity_implementation.Treatment) t).getTreatmentID();
                            } catch (Exception ignored) {
                                return "";
                            }
                        });
                        String diag = nullSafe(() -> {
                            try {
                                return ((entity_implementation.Treatment) t).getDiagnosis();
                            } catch (Exception ignored) {
                                return "";
                            }
                        });
                        String medText = nullSafe(t::getMedication);
                        String dateStr = "";
                        try {
                            Object d = t.getDate();
                            dateStr = (d instanceof Date) ? new java.text.SimpleDateFormat("dd-MMM-yyyy").format((Date) d) : "";
                        } catch (Exception ignored) {
                        }
                        double treatCost = 0.0, medCost = 0.0;
                        try {
                            treatCost = (t instanceof entity_implementation.Treatment) ? ((entity_implementation.Treatment) t).getCost() : 0.0;
                        } catch (Exception ignored) {
                        }
                        try {
                            medCost = (t instanceof entity_implementation.Treatment) ? ((entity_implementation.Treatment) t).getMedicineCost() : 0.0;
                        } catch (Exception ignored) {
                        }
                        System.out.printf("- %s | Date: %s | Diagnosis: %s%n  Medication: %s%n  Costs -> Treat: RM%.2f | Med: RM%.2f | Total: RM%.2f%n",
                                tid, dateStr.isEmpty() ? "N/A" : dateStr,
                                diag.isEmpty() ? "N/A" : diag,
                                medText.isEmpty() ? "N/A" : medText,
                                treatCost, medCost, (treatCost + medCost));

                        // simple recommendations based on treatment contents
                        String rec = "No further action.";
                        if (medCost > 0.0) {
                            rec = "Collect medicine / follow dosage instructions.";
                        }
                        if (diag.toLowerCase().contains("surgery") || treatCost > 1000) {
                            rec = "Schedule follow-up review with doctor.";
                        }
                        System.out.println("  Recommended: " + rec);

                        printed++;
                    }
                    if (printed == 0) {
                        System.out.println(" None");
                    }
                }
            }
        }

        // show pending prescriptions for this patient with recommended action
        PrescriptionInterface[] pending = prescriptionManager.getPendingPrescriptionsByPatient(currentPatient.getStudentID());
        System.out.println("\nPending Prescriptions:");
        if (pending == null || pending.length == 0) {
            System.out.println(" None");
        } else {
            for (PrescriptionInterface p : pending) {
                String pid = nullSafe(p::getPrescriptionId);
                String mid = nullSafe(p::getMedicineId);
                int qty = 0;
                try {
                    qty = p.getQuantity();
                } catch (Exception ignored) {
                }
                String dose = nullSafe(p::getDosage);
                String doc = nullSafe(p::getDoctorId);
                String medName = medicineManager == null ? mid : nullSafe(() -> medicineManager.getMedicineName(mid));
                System.out.printf("- ID: %s | Medicine: %s | Qty: %d | Dosage: %s | Doctor: %s%n",
                        pid, medName.isEmpty() ? mid : medName, qty, dose.isEmpty() ? "N/A" : dose, doc.isEmpty() ? "N/A" : doc);
                System.out.println("  Recommended: Please visit Pharmacy to collect medication. (Or use Get Medicine option)");
            }
        }
    }

    private void editProfile() {
        ensurePatientRegistered();

        try {
            System.out.print("Enter new name (leave blank to keep current, 0 to cancel): ");
            String name = scanner.nextLine().trim();
            if (name.equals("0")) {
                return; // cancel
            }
            if (!name.isBlank()) {
                ValidationUtil.validatePatientName(name);
                currentPatient.setName(name);
            }

            System.out.print("Enter new age (leave blank to keep current, 0 to cancel): ");
            String ageInput = scanner.nextLine().trim();
            if (ageInput.equals("0")) {
                return; // cancel
            }
            if (!ageInput.isBlank()) {
                int age = Integer.parseInt(ageInput);
                ValidationUtil.validatePatientAge(age);
                currentPatient.setAge(age);
            }

            System.out.print("Enter new email (leave blank to keep current, 0 to cancel): ");
            String email = scanner.nextLine().trim();
            if (email.equals("0")) {
                return; // cancel
            }
            if (!email.isBlank()) {
                ValidationUtil.validatePatientEmail(email);
                currentPatient.setEmail(email);
            }

            patientManager.updatePatient(currentPatient.getStudentID(), currentPatient);
            System.out.println("Profile updated successfully!");

        } catch (IllegalArgumentException e) {
            System.out.println("Validation Error: " + e.getMessage());
        }
    }

    private void getQueueTicket() {
        if (currentPatient == null) {
            System.out.println("No patient logged in. Please Log in first.");
            return;
        }

        if (queueTicketManager.isPatientInQueue(currentPatient.getStudentID())) {
            System.out.println("You already have a queue ticket!");
            return;
        }

        QueueTicketInterface ticket = queueTicketManager.addTicket(currentPatient.getStudentID());

        if (ticket != null) {
            System.out.println("Queue Ticket generated successfully!");
            System.out.println("Ticket Number: " + ticket.getTicketNumber());
            System.out.println("Assigned Room: " + ticket.getRoomID());

            String patientID = ticket.getPatientID();
            String roomID = ticket.getRoomID();
            String doctorID = roomManager.getRoom(roomID).getDoctorID();

            ConsultationInterface emptyConsult = new Consultation(
                    ticket.getConsultationID(),
                    roomID,
                    patientID,
                    doctorID
            );

            if (consultationManager.addConsultation(patientID, emptyConsult)) {
                System.out.println("");
            }
        } else {
            System.out.println("Failed to generate queue ticket.");
        }
    }

    private void getMedicine() {
        if (currentPatient == null) {
            System.out.println("No patient registered. Please register first.");
            return;
        }

        // show pending prescriptions (so patient knows the IDs)
        PrescriptionInterface[] pending = prescriptionManager.getPendingPrescriptionsByPatient(currentPatient.getStudentID());
        if (pending.length == 0) {
            System.out.println("No pending prescriptions available.");
            return;
        }
        System.out.println("\n=== Pending Prescriptions ===");
        for (int i = 0; i < pending.length; i++) {
            PrescriptionInterface p = pending[i];
            System.out.printf("%d) ID: %s | MedID: %s | Qty: %d | Dosage: %s | Doctor: %s%n",
                    i + 1, p.getPrescriptionId(), p.getMedicineId(), p.getQuantity(), p.getDosage(), p.getDoctorId());
        }

        System.out.print("Select number to dispense (or 0 to cancel): ");
        int sel = -1;
        try {
            sel = Integer.parseInt(scanner.nextLine().trim());
        } catch (Exception e) {
            sel = -1;
        }
        if (sel <= 0 || sel > pending.length) {
            System.out.println("Cancelled.");
            return;
        }
        PrescriptionInterface prescription = pending[sel - 1];

        // dispense via PrescriptionManager (updates stock + marks dispensed)
        if (!prescriptionManager.dispenseMedicine(prescription.getPrescriptionId())) {
            System.out.println("Failed to dispense medicine.");
            return;
        }

        String medicineId = prescription.getMedicineId();
        String medicineName = medicineManager.getMedicineName(medicineId);
        System.out.println("\nMedicine dispensed: " + medicineName);
        System.out.println("Dosage: " + prescription.getDosage());

        // record the dispense as a treatment entry (so Med column shows price)
        try {
            int qty = prescription.getQuantity();
            MedicineInterface medObj = medicineManager.getMedicine(medicineId);
            double unitPrice = (medObj == null) ? 0.0 : medObj.getPrice();
            double medCost = unitPrice * qty;
            // prefer last consultation id if available
            ConsultationInterface last = consultationManager.getLastConsultationByPatient(currentPatient.getStudentID());
            String consultId = (last == null) ? "" : last.getConsultationID();
            if (treatmentManager != null) {
                treatmentManager.recordOrUpdateDispense(consultId,
                        currentPatient.getStudentID(),
                        prescription.getDoctorId(),
                        medicineName + " (" + medicineId + ":" + qty + ")",
                        new Date(),
                        medCost);
            }
        } catch (Exception ignored) {
        }
    }

    private void paymentsMenu() {
        if (currentPatient == null) {
            System.out.println("No patient logged in. Please Log in first.");
            return;
        }
        if (paymentManager == null) {
            System.out.println("Payment subsystem not available.");
            return;
        }

        String pid = currentPatient.getStudentID();
        CustomizeADT<String, PaymentInterface, PaymentInterface> payments = paymentManager.getPaymentsForPatient(pid);
        Object[] payKeys = (payments == null) ? new Object[0] : payments.keys();
        java.util.List<PaymentInterface> paymentList = new java.util.ArrayList<>();
        if (payKeys != null) {
            for (Object k : payKeys) {
                PaymentInterface p = payments.get((String) k);
                if (p != null) {
                    paymentList.add(p);
                }
            }
        }

        // build unbilled treatments list (same logic as before)
        java.util.List<entity_interface.TreatmentInterface> unbilled = new java.util.ArrayList<>();
        double unbilledTotal = 0.0;
        try {
            var tadt = (treatmentManager == null) ? null : treatmentManager.getAllTreatments();
            if (tadt != null) {
                Object[] tkeys = tadt.keys();
                for (Object tk : (tkeys == null ? new Object[0] : tkeys)) {
                    entity_interface.TreatmentInterface t = tadt.get((String) tk);
                    if (t == null) {
                        continue;
                    }
                    if (!pid.equals(t.getPatientID())) {
                        continue;
                    }
                    boolean billed = false;
                    // Match the exact "Treatment <ID>:" token PaymentManager writes, not a bare
                    // substring — otherwise treatment ID "T1" would false-positive match "T10".
                    String billedToken = "Treatment " + t.getTreatmentID() + ":";
                    for (PaymentInterface pay : paymentList) {
                        String det = pay.getDetails();
                        if (det != null && det.contains(billedToken)) {
                            billed = true;
                            break;
                        }
                    }
                    if (!billed) {
                        double treatCost = 0.0, medCost = 0.0;
                        try {
                            treatCost = (t instanceof entity_implementation.Treatment) ? ((entity_implementation.Treatment) t).getCost() : 0.0;
                        } catch (Exception ignored) {
                        }
                        try {
                            medCost = (t instanceof entity_implementation.Treatment) ? ((entity_implementation.Treatment) t).getMedicineCost() : 0.0;
                        } catch (Exception ignored) {
                        }
                        if (treatCost != 0.0 || medCost != 0.0) {
                            unbilled.add(t);
                            unbilledTotal += (treatCost + medCost);
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }

        // Build combined list: unbilled treatments first, then existing payments
        java.util.List<Object> combined = new java.util.ArrayList<>();
        combined.addAll(unbilled);
        combined.addAll(paymentList);

        // Print combined numbered view so "No" always maps to something selectable
        System.out.println();
        if (!unbilled.isEmpty()) {
            System.out.println("Pending recent charges (will be included if you create a new invoice):");
            System.out.println("--------------------------------------------------------------------------");
            for (int i = unbilled.size() - 1; i >= 0; i--) {
                entity_interface.TreatmentInterface t = unbilled.get(i);
                String tid = "", diag = "", med = "", dateStr = "";
                double treatCost = 0.0, medCost = 0.0;
                try {
                    tid = t.getTreatmentID();
                } catch (Exception ignored) {
                }
                try {
                    diag = t.getDiagnosis();
                } catch (Exception ignored) {
                }
                try {
                    med = t.getMedication();
                } catch (Exception ignored) {
                }
                try {
                    Object d = t.getDate();
                    if (d instanceof java.time.LocalDate) {
                        dateStr = d.toString();
                    } else if (d instanceof java.util.Date) {
                        dateStr = new java.text.SimpleDateFormat("dd-MMM-yyyy").format((java.util.Date) d);
                    }
                } catch (Exception ignored) {
                }
                try {
                    treatCost = (t instanceof entity_implementation.Treatment) ? ((entity_implementation.Treatment) t).getCost() : 0.0;
                } catch (Exception ignored) {
                }
                try {
                    medCost = (t instanceof entity_implementation.Treatment) ? ((entity_implementation.Treatment) t).getMedicineCost() : 0.0;
                } catch (Exception ignored) {
                }
                System.out.printf("- %s | Date: %s | Diagnosis: %s | Total: RM%.2f%n",
                        tid, (dateStr.isEmpty() ? "N/A" : dateStr), (diag == null || diag.isEmpty() ? "N/A" : diag), (treatCost + medCost));
            }
            System.out.println("--------------------------------------------------------------------------");
            System.out.printf("Unbilled subtotal: RM%.2f%n", unbilledTotal);
        } else {
            System.out.println("No unbilled recent charges found.");
        }

        // Print the combined numbered list (No column)
        System.out.println("\n=== Select Item to View / Pay ===");
        System.out.printf("%-4s %-12s %-16s %-10s %s%n", "No", "Type", "ID", "Amount(RM)", "Summary");
        System.out.println("--------------------------------------------------------------------------");
        for (int i = 0; i < combined.size(); i++) {
            Object item = combined.get(i);
            if (item instanceof entity_interface.TreatmentInterface) {
                entity_interface.TreatmentInterface t = (entity_interface.TreatmentInterface) item;
                double treatCost = 0.0, medCost = 0.0;
                try {
                    treatCost = (t instanceof entity_implementation.Treatment) ? ((entity_implementation.Treatment) t).getCost() : 0.0;
                } catch (Exception ignored) {
                }
                try {
                    medCost = (t instanceof entity_implementation.Treatment) ? ((entity_implementation.Treatment) t).getMedicineCost() : 0.0;
                } catch (Exception ignored) {
                }
                String summ = (t.getMedication() == null ? "" : t.getMedication());
                System.out.printf("%-4d %-12s %-16s RM%8.2f %s%n", i + 1, "Pending", t.getTreatmentID(), (treatCost + medCost), summarizeDetails(summ, 40));
            } else if (item instanceof PaymentInterface) {
                PaymentInterface p = (PaymentInterface) item;
                // show "Paid" instead of "Payment" for settled payments
                String typeLabel = "Payment";
                try {
                    String status = p.getStatus();
                    if (status != null && status.equalsIgnoreCase("paid")) {
                        typeLabel = "Paid";
                    }
                } catch (Exception ignored) {
                }
                System.out.printf("%-4d %-12s %-16s RM%8.2f %s%n", i + 1, typeLabel, p.getPaymentId(), p.getAmount(), summarizeDetails(p.getDetails(), 40));
            }
        }
        System.out.println("--------------------------------------------------------------------------");

        // (outstanding estimate removed)
        System.out.println("\nEnter number shown in 'No' to view/pay that item.");
        System.out.println("Enter 'C' to create a new aggregated invoice (includes latest unbilled items), 0 to cancel.");
        System.out.print("Selection: ");
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase("c")) {
            String newPid = paymentManager.createPaymentForPatient(pid);
            if (newPid == null) {
                System.out.println("Failed to create invoice.");
                return;
            }
            System.out.println("Created invoice: " + newPid);
            PaymentInterface p = paymentManager.getPayment(newPid);
            printReceiptForPatient(p);
            System.out.print("Pay now? (y/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                if (paymentManager.settlePayment(newPid)) {
                    System.out.println("Payment successful.");
                } else {
                    System.out.println("Payment failed.");
                }
            }
            // exit so UI is rebuilt on next open (avoids stale mapping)
            return;
        }

        int sel = -1;
        try {
            sel = Integer.parseInt(input);
        } catch (Exception e) {
            sel = -1;
        }
        if (sel <= 0 || sel > combined.size()) {
            System.out.println("Cancelled.");
            return;
        }

        Object chosen = combined.get(sel - 1);
        if (chosen instanceof PaymentInterface) {
            // existing payment selected -> show & optionally pay
            PaymentInterface selP = (PaymentInterface) chosen;
            printReceiptForPatient(selP);
            if (!"Paid".equalsIgnoreCase(selP.getStatus())) {
                System.out.print("Pay now? (y/n): ");
                if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                    if (paymentManager.settlePayment(selP.getPaymentId())) {
                        System.out.println("Payment successful.");
                        // exit so data is refreshed on next open (prevents index/status confusion)
                        return;
                    } else {
                        System.out.println("Payment failed. Try later.");
                    }
                }
            } else {
                System.out.println("This payment is already settled.");
            }
        } else {
            // unbilled treatment selected -> show details and offer to create invoice including unbilled items
            entity_interface.TreatmentInterface t = (entity_interface.TreatmentInterface) chosen;
            System.out.println("\nSelected unbilled treatment:");
            String tid = "";
            try {
                tid = t.getTreatmentID();
            } catch (Exception ignored) {
            }
            System.out.println("Treatment ID: " + tid);
            System.out.println("Diagnosis   : " + nullSafe(() -> t.getDiagnosis()));
            System.out.println("Medication  : " + nullSafe(() -> t.getMedication()));
            double treatCost = 0.0, medCost = 0.0;
            try {
                treatCost = (t instanceof entity_implementation.Treatment) ? ((entity_implementation.Treatment) t).getCost() : 0.0;
            } catch (Exception ignored) {
            }
            try {
                medCost = (t instanceof entity_implementation.Treatment) ? ((entity_implementation.Treatment) t).getMedicineCost() : 0.0;
            } catch (Exception ignored) {
            }
            System.out.printf("Total charge: RM%.2f%n", (treatCost + medCost));
            System.out.print("Create invoice now including this and other unbilled items? (y/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                String newPid = paymentManager.createPaymentForPatient(pid);
                if (newPid == null) {
                    System.out.println("Failed to create invoice.");
                    return;
                }
                System.out.println("Created invoice: " + newPid);
                PaymentInterface p = paymentManager.getPayment(newPid);
                printReceiptForPatient(p);
                System.out.print("Pay now? (y/n): ");
                if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                    if (paymentManager.settlePayment(newPid)) {
                        System.out.println("Payment successful.");
                        return;
                    } else {
                        System.out.println("Payment failed.");
                    }
                }
            } else {
                System.out.println("Cancelled.");
            }
        }
    }

    private void printReceiptForPatient(PaymentInterface p) {
        if (p == null) {
            System.out.println("No receipt available.");
            return;
        }

        // replace "Totals ?" placeholder in details with actual amount if present
        String details = p.getDetails() == null ? "" : p.getDetails();
        if (details.contains("Totals ?")) {
            details = details.replace("Totals ?", String.format("Totals RM%.2f", p.getAmount()));
        }

        System.out.println("\n--- RECEIPT ---");
        System.out.printf("%-12s : %s%n", "Payment ID", nullSafe(() -> p.getPaymentId()));
        System.out.printf("%-12s : %s%n", "Patient ID", nullSafe(() -> p.getPatientId()));
        System.out.printf("%-12s : %s%n", "Date", (p.getDate() == null ? "N/A" : new java.text.SimpleDateFormat("dd-MMM-yyyy HH:mm").format(p.getDate())));
        System.out.printf("%-12s : %s%n", "Status", nullSafe(() -> p.getStatus()));
        System.out.printf("%-12s : RM%.2f%n", "Amount", p.getAmount());
        System.out.println("Details    :");
        if (!details.isBlank()) {
            String[] parts = details.split(";");
            for (String part : parts) {
                String t = part.trim();
                if (!t.isEmpty()) {
                    System.out.println("  - " + t);
                }
            }
        } else {
            System.out.println("  (no breakdown)");
        }
        System.out.println("----------------");
    }

    private String summarizeDetails(String details, int maxLen) {
        if (details == null) {
            return "";
        }
        String s = details.replaceAll("\\s+", " ").trim();
        if (s.length() <= maxLen) {
            return s;
        }
        return s.substring(0, maxLen - 1) + "…";
    }

    /**
     * Safely invoke a supplier that may throw or return null. Usage:
     * nullSafe(obj::getX) or nullSafe(() -> someManager.getName(id))
     */
    private String nullSafe(Supplier<?> supplier) {
        if (supplier == null) {
            return "";
        }
        try {
            Object v = supplier.get();
            if (v == null) {
                return "";
            }
            // common date types formatting
            if (v instanceof java.time.LocalDate) {
                return ((java.time.LocalDate) v).toString();
            }
            if (v instanceof java.util.Date) {
                return new java.text.SimpleDateFormat("dd-MMM-yyyy").format((java.util.Date) v);
            }
            return v.toString();
        } catch (Exception ignored) {
            return "";
        }
    }

    // ===================== APPOINTMENT METHODS =====================
    private void bookAppointment() {
        ensurePatientRegistered();
        if (currentPatient == null) {
            return;
        }

        // 1. Display all doctors
        System.out.println("\n=== Available Doctors ===");
        DoctorInterface[] doctors = doctorManager.getAllDoctors();
        if (doctors.length == 0) {
            System.out.println("No doctors available.");
            return;
        }

        System.out.printf("%-10s %-15s %-15s %-20s%n",
                "Doctor ID", "First Name", "Last Name", "Specialization");
        System.out.println("-----------------------------------------------------------");

        for (DoctorInterface doc : doctors) {
            System.out.printf("%-10s %-15s %-15s %-20s%n",
                    doc.getDoctorID(),
                    doc.getFirstName(),
                    doc.getLastName(),
                    doc.getSpecialization());
        }

        // 2. Ask patient to select a doctor
        System.out.print("\nEnter preferred Doctor ID: ");
        String doctorID = scanner.nextLine().trim();
        DoctorInterface selectedDoctor = doctorManager.getDoctor(doctorID);
        if (selectedDoctor == null) {
            System.out.println("Invalid Doctor ID.");
            return;
        }

        RoomInterface doctorRoom = roomManager.getRoomByDoctorID(doctorID);
        if (doctorRoom == null) {
            System.out.println("Doctor currently has no available room or slot.");
            return;
        }

        // 3. Display appointment slots for this doctor only
        Object[] scheduleKeys = doctorScheduleManager.getAllKeys();
        int slotCount = 0;
        String[] allSlots = new String[scheduleKeys.length];

        System.out.println("\nSchedules for Dr. " + selectedDoctor.getFirstName() + " " + selectedDoctor.getLastName() + ":");
        System.out.printf("%-5s %-10s %-20s %-10s %-10s %-10s %-10s %-12s%n",
                "No.", "Doctor ID", "Doctor Name", "Day", "Start", "End", "Room", "Status");
        System.out.println("------------------------------------------------------------------------------------------------");

        for (Object key : scheduleKeys) {
            DoctorScheduleInterface schedule = doctorScheduleManager.getScheduleByKey((String) key);
            if (schedule != null && schedule.getDoctorId().equals(doctorID)) {
                String status = schedule.isAvailable() ? "Available" : "Booked"; // check availability
                System.out.printf("%-5d %-10s %-20s %-10s %-10s %-10s %-10s %-12s%n",
                        slotCount + 1,
                        schedule.getDoctorId(),
                        schedule.getName(),
                        schedule.getDay(),
                        schedule.getStartTime(),
                        schedule.getEndTime(),
                        schedule.getRoomId() != null ? schedule.getRoomId() : "Not Assigned",
                        status);  // print availability

                if (schedule.isAvailable()) {
                    allSlots[slotCount++] = (String) key; // store only available keys
                }
            }
        }

        if (slotCount == 0) {
            System.out.println("No available schedules for this doctor.");
            return;
        }

        // 4. Ask user to select a slot by number
        System.out.print("\nEnter your choice (1-" + slotCount + "): ");
        int choice;
        try {
            choice = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return;
        }

        if (choice < 1 || choice > slotCount) {
            System.out.println("Invalid choice.");
            return;
        }

        String chosenScheduleId = allSlots[choice - 1];
        DoctorScheduleInterface chosenSchedule = doctorScheduleManager.getScheduleByKey(chosenScheduleId);

        // 5. Ask for preferred date
        System.out.print("Enter preferred date (YYYY-MM-DD): ");
        String dateInput = scanner.nextLine().trim();
        LocalDate date;
        try {
            date = LocalDate.parse(dateInput);
        } catch (Exception e) {
            System.out.println("Invalid date format.");
            return;
        }

        // 6. Generate appointment
        String appointmentID = "A" + System.currentTimeMillis();
        String roomID = doctorRoom.getRoomID();
        String timeslot = chosenSchedule.getStartTime() + "-" + chosenSchedule.getEndTime();

        Appointment appointment = new Appointment(
                appointmentID,
                currentPatient.getStudentID(),
                doctorID,
                roomID,
                date,
                timeslot
        );

        boolean success = appointmentManager.bookAppointment(appointment);
        if (success) {
            System.out.println("Appointment booked successfully!");
            System.out.println("Appointment ID: " + appointmentID);

            // mark chosen schedule as unavailable
            chosenSchedule.setAvailable(false);
            doctorScheduleManager.updateSchedule((DoctorSchedule) chosenSchedule);
        } else {
            System.out.println("Failed to book appointment. Maybe the slot is already taken.");
        }
    }

    private void checkAppointment() {
        ensurePatientRegistered();
        if (currentPatient == null) {
            return;
        }

        System.out.print("Enter Appointment ID to check: ");
        String appId = scanner.nextLine().trim();

        var appointment = appointmentManager.getAppointment(appId); // <-- corrected method
        if (appointment == null) {
            System.out.println("No appointment found with ID: " + appId);
            return;
        }

        // Print table header
        System.out.println("\n=== Appointment Details ===");
        System.out.printf("%-15s %-10s %-10s %-12s %-10s %-10s%n",
                "Appointment ID", "Patient ID", "Doctor ID", "Room ID", "Date", "Timeslot");
        System.out.println("--------------------------------------------------------------------------------------");

        // Print the appointment
        System.out.printf("%-15s %-10s %-10s %-12s %-10s %-10s%n",
                appointment.getAppointmentID(),
                appointment.getPatientID(),
                appointment.getDoctorID(),
                appointment.getRoomID(),
                appointment.getAppointmentDate(),
                appointment.getTimeslot());

        System.out.println("Status: " + appointment.getStatus());
    }


    private void cancelAppointment() {
        ensurePatientRegistered(); // login using ID only
        if (currentPatient == null) {
            return;
        }

        System.out.print("Enter the Appointment ID to cancel: ");
        String appointmentID = scanner.nextLine().trim();

        // Retrieve appointment by ID
        AppointmentInterface appointment = appointmentManager.getAppointment(appointmentID);

        // Verify ownership
        if (appointment == null) {
            System.out.println("Appointment not found.");
            return;
        }
        if (!appointment.getPatientID().equals(currentPatient.getStudentID())) {
            System.out.println("You cannot cancel someone else's appointment.");
            return;
        }

        // Cancel
        boolean success = appointmentManager.cancelAppointmentByID(appointmentID);
        if (success) {
            System.out.println("Appointment canceled successfully!");
        } else {
            System.out.println("Failed to cancel appointment.");
        }
    }

    private void ensurePatientRegistered() {
        while (currentPatient == null) {
            System.out.println("No patient logged in. Please log in first.");

            System.out.print("Enter Student ID (0 to cancel): ");
            String id = scanner.nextLine().trim();
            if (id.equals("0")) {
                return;
            }

            // attempt login via patientManager
            currentPatient = patientManager.getPatient(id); // assume getPatient returns PatientInterface or null

            if (currentPatient == null) {
                System.out.println("Invalid ID. Try again.");
            } else {
                System.out.println("Login successful! Welcome, " + currentPatient.getName());
            }
        }
    }
}
