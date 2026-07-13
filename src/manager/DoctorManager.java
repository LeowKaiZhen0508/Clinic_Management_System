package manager;

import customizeADT.CustomizeADT;
import dao.DoctorDAO;
import entity_interface.DoctorInterface;
import java.util.Comparator;
import manager_interface.DoctorManagerInterface;

public class DoctorManager implements DoctorManagerInterface {

    private CustomizeADT<String, DoctorInterface, DoctorInterface> doctorADT;
    private DoctorDAO doctorDAO;
    private DoctorScheduleManager doctorScheduleManager = null;

    public DoctorManager() {
        doctorDAO = new DoctorDAO();
        doctorADT = doctorDAO.retrieveFromFile(); // load doctors from file at startup
    }

    // Wired after construction so removeDoctor() can cascade-remove the
    // doctor's schedule (see main() wiring in DSA_ASG_NEW_NEW).
    public void setDoctorScheduleManager(DoctorScheduleManager doctorScheduleManager) {
        this.doctorScheduleManager = doctorScheduleManager;
    }

    // Add a new doctor
    @Override
    public boolean addDoctor(DoctorInterface doctor) {
        if (doctorADT.containsKey(doctor.getDoctorID())) return false; // avoid duplicates
        doctorADT.put(doctor.getDoctorID(), doctor);
        doctorDAO.saveToFile(doctorADT);   // persist immediately
        return true;
    }

    // Get doctor by ID
    @Override
    public DoctorInterface getDoctor(String doctorID) {
        return doctorADT.get(doctorID);
    }

    // Update doctor info. Rejects a mismatched object instead of letting the
    // map key and the stored doctor's own ID field silently diverge.
    @Override
    public boolean updateDoctor(String doctorID, DoctorInterface updatedDoctor) {
        if (!doctorADT.containsKey(doctorID)) return false;
        if (updatedDoctor == null || !doctorID.equals(updatedDoctor.getDoctorID())) return false;
        doctorADT.put(doctorID, updatedDoctor);
        doctorDAO.saveToFile(doctorADT);   // persist immediately
        return true;
    }

    // Remove a doctor by ID. Also cascades removal of the doctor's schedule
    // (when wired) so it doesn't linger and reference a deleted doctor ID.
    @Override
    public boolean removeDoctor(String doctorID) {
        if (!doctorADT.containsKey(doctorID)) return false;
        doctorADT.remove(doctorID);
        doctorDAO.saveToFile(doctorADT);   // persist immediately
        if (doctorScheduleManager != null) {
            doctorScheduleManager.removeSchedule(doctorID);
        }
        return true;
    }

    // Display all doctors
    @Override
    public void displayDoctors() {
        if (doctorADT.isEmpty()) {
            System.out.println("No doctors available.");
            return;
        }

        Object[] keys = doctorADT.keys(); // get all doctor IDs
        System.out.println("=======================================================================================================================================================================");
        System.out.printf("| %-5s | %-10s | %-15s | %-15s | %-30s | %-30s | %-20s | %-8s | %-6s |\n",
                "No", "Doctor ID", "First Name", "Last Name", "Specialty", "Email", "Phone", "Age", "Gender");
        System.out.println("======================================================================================================================================================================");

        for (int i = 0; i < keys.length; i++) {
            DoctorInterface doc = doctorADT.get((String) keys[i]);
            System.out.printf("| %-5d | %-10s | %-15s | %-15s | %-30s | %-30s | %-20s | %-8s | %-6s |\n",
                    (i + 1),
                    doc.getDoctorID(),
                    doc.getFirstName(),
                    doc.getLastName(),
                    doc.getSpecialization(),
                    doc.getEmail(),
                    doc.getPhoneNumber(),
                    doc.getAge(),
                    doc.getGender());
        }

        System.out.println("=======================================================================================================================================================================");
    }

    // Check if doctor exists
    @Override
    public boolean containsDoctor(String doctorID) {
        return doctorADT.containsKey(doctorID);
    }

    // Get total number of doctors
    @Override
    public int getDoctorCount() {
        return doctorADT.size();
    }
    
    @Override
    public DoctorInterface[] getAllDoctors() {
        if (doctorADT.isEmpty()) {
            return new DoctorInterface[0];
        }

        Object[] keys = doctorADT.keys();
        DoctorInterface[] doctors = new DoctorInterface[keys.length];

        for (int i = 0; i < keys.length; i++) {
            doctors[i] = doctorADT.get((String) keys[i]);
        }

        return doctors;
    }
    
    // =========================
    // Sorting Methods using CustomizeADT merge sort
    // =========================
    public void sortDoctorsByFirstName() {
        doctorADT.sortMapByValue(Comparator.comparing(DoctorInterface::getFirstName));
    }

    public void sortDoctorsByLastName() {
        doctorADT.sortMapByValue(Comparator.comparing(DoctorInterface::getLastName));
    }

    public void sortDoctorsByAge() {
        doctorADT.sortMapByValue(Comparator.comparingInt(DoctorInterface::getAge));
    }

    public void sortDoctorsBySpecialization() {
        doctorADT.sortMapByValue(Comparator.comparing(DoctorInterface::getSpecialization));
    }

    public void sortDoctorsByDoctorID() {
        doctorADT.sortMapByValue(Comparator.comparing(DoctorInterface::getDoctorID));
    }

    // =========================
    // Display after sorting
    // =========================
    public void displaySortedByFirstName() {
        sortDoctorsByFirstName();
        displayDoctors();
    }

    public void displaySortedByLastName() {
        sortDoctorsByLastName();
        displayDoctors();
    }

    public void displaySortedByAge() {
        sortDoctorsByAge();
        displayDoctors();
    }

    public void displaySortedBySpecialization() {
        sortDoctorsBySpecialization();
        displayDoctors();
    }

    public void displaySortedByDoctorID() {
        sortDoctorsByDoctorID();
        displayDoctors();
    }
}
