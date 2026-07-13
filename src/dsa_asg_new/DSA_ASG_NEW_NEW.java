package dsa_asg_new;
import boundary.*;
import customizeADT.CustomizeADT;
import dao.PatientDAO;
import entity_interface.PatientInterface;
import java.util.NoSuchElementException;
import java.util.Scanner;
import manager.*;

public class DSA_ASG_NEW_NEW {
    public static void main(String[] args) {
        // Managers
        PatientManager patientManager = new PatientManager();
        DoctorManager doctorManager = new DoctorManager();
        DoctorScheduleManager doctorScheduleManager = new DoctorScheduleManager();
        RoomManager roomManager = new RoomManager(doctorManager);
        ConsultationManager consultationManager = new ConsultationManager();
        QueueTicketManager queueTicketManager = new QueueTicketManager(roomManager, consultationManager);
        MedicineManager medicineManager = new MedicineManager();
        PrescriptionManager prescriptionManager = new PrescriptionManager(medicineManager);
        TreatmentManager treatmentManager = new TreatmentManager();
        AppointmentManager appointmentManager = new AppointmentManager();

        // Payment manager (needs consultation + treatment + optionally medicine)
        PaymentManager paymentManager = new PaymentManager(consultationManager, treatmentManager, medicineManager);

        // wire treatment manager into consultation manager so consultations auto-create treatment records
        consultationManager.setTreatmentManager(treatmentManager);

        // wire schedule manager into doctor manager so removing a doctor cascades to their schedule
        doctorManager.setDoctorScheduleManager(doctorScheduleManager);

        // Wire patient manager with system queue manager so isPatientInQueue checks work
        patientManager.setSystemQueueManager(queueTicketManager);
        
        // Load patient data from file
        PatientDAO patientDAO = new PatientDAO();
        CustomizeADT<String, PatientInterface, PatientInterface> loadedPatients = patientDAO.retrieveFromFile();
        Object[] keys = loadedPatients.keys();
        for (Object key : keys) {
            patientManager.addPatient(loadedPatients.get((String) key));
        }

        // Scanner for user input
        try (Scanner scanner = new Scanner(System.in)) {

        // =========================
        // Role Selection Menu
        // =========================
        int roleChoice;
        do {
            System.out.println("\n=== LOGIN ROLE SELECTION ===");
            System.out.println("1. Patient");
            System.out.println("2. Doctor");
            System.out.println("3. Pharmacy");
            System.out.println("4. Admin");
            System.out.println("0. Exit");
            System.out.print("Choose your role: ");

            try {
                roleChoice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                roleChoice = -1;
            } catch (NoSuchElementException e) {
                System.out.println("\nInput stream closed. Exiting system...");
                break;
            }

            switch (roleChoice) {
                case 4 -> {
                   
                   AdminUI adminUI = new AdminUI(
    doctorManager,
    patientManager,
    doctorScheduleManager,
    roomManager,
    queueTicketManager,
    consultationManager,
    treatmentManager,
    prescriptionManager,
    medicineManager,
    appointmentManager,  // pass it here
    scanner
);
                    adminUI.start();
                }
                case 2 -> {
                    DoctorUI doctorUI = new DoctorUI(
                            doctorManager,
                            consultationManager,
                            doctorScheduleManager,
                            roomManager,
                            medicineManager,
                            scanner
                    );
                    doctorUI.start();
                }
                case 1 -> {
                    PatientUI patientUI = new PatientUI(
        patientManager,
        queueTicketManager,
        consultationManager,
        roomManager,
        prescriptionManager,
        medicineManager,
        treatmentManager,
        paymentManager,
        appointmentManager,       // new
        doctorManager,            // new
        doctorScheduleManager,    // new
        scanner
);
                     patientUI.start();
                }
                case 3 -> {
                    PharmacyUI pharmacyUI = new PharmacyUI(medicineManager, prescriptionManager, scanner);
                    pharmacyUI.start();
                }
                case 0 -> System.out.println("Exiting system... Goodbye!");
                default -> System.out.println("Invalid choice. Try again.");
            }

        } while (roleChoice != 0);
        }
    }
}
