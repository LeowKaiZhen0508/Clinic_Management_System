package manager;

import customizeADT.CustomizeADT;
import dao.AppointmentDAO;
import entity_interface.AppointmentInterface;
import java.util.Comparator;


public class AppointmentManager {

    private CustomizeADT<String, AppointmentInterface, AppointmentInterface> appointmentADT;
    private final AppointmentDAO appointmentDAO;

    public AppointmentManager() {
        appointmentDAO = new AppointmentDAO();
        appointmentADT = appointmentDAO.loadFromFile();
    }

    // ===============================
    // Add / Save / Remove / Retrieve
    // ===============================
    public boolean bookAppointment(AppointmentInterface appointment) {
        if (appointmentADT.containsKey(appointment.getAppointmentID())) return false;
        if (hasConflict(appointment)) {
            System.out.println("Error: This doctor or room is already booked for that date and timeslot.");
            return false;
        }
        appointmentADT.put(appointment.getAppointmentID(), appointment);
        appointmentDAO.saveToFile(appointmentADT);
        return true;
    }

    // A new appointment conflicts if the same doctor, or the same room, already
    // has an appointment on the same date and timeslot.
    private boolean hasConflict(AppointmentInterface newAppt) {
        Object[] all = appointmentADT.values();
        for (Object obj : all) {
            AppointmentInterface a = (AppointmentInterface) obj;
            if (a.getDate() == null || newAppt.getDate() == null || !a.getDate().equals(newAppt.getDate())) continue;
            if (a.getTimeslot() == null || newAppt.getTimeslot() == null || !a.getTimeslot().equals(newAppt.getTimeslot())) continue;
            if (a.getDoctorID() != null && a.getDoctorID().equals(newAppt.getDoctorID())) return true;
            if (a.getRoomID() != null && newAppt.getRoomID() != null && a.getRoomID().equals(newAppt.getRoomID())) return true;
        }
        return false;
    }

    public AppointmentInterface getAppointment(String appointmentID) {
        return appointmentADT.get(appointmentID);
    }

    public AppointmentInterface getAppointmentByPatientID(String patientID) {
        Object[] all = appointmentADT.values();
        for (Object obj : all) {
            AppointmentInterface a = (AppointmentInterface) obj;
            if (a.getPatientID().equals(patientID) && a.getStatus().equalsIgnoreCase("Pending")) {
                return a;
            }
        }
        return null;
    }

    public boolean cancelAppointment(String patientID) {
        AppointmentInterface appointment = getAppointmentByPatientID(patientID);
        if (appointment == null) return false;
        appointmentADT.remove(appointment.getAppointmentID());
        appointmentDAO.saveToFile(appointmentADT);
        return true;
    }

    public boolean checkInAppointment(String patientID) {
        AppointmentInterface appointment = getAppointmentByPatientID(patientID);
        if (appointment == null) return false;
        appointment.setStatus("Checked-in");
        appointmentDAO.saveToFile(appointmentADT);
        return true;
    }

    public Object[] getAllAppointments() {
        return appointmentADT.values();
    }

    public void save() {
        appointmentDAO.saveToFile(appointmentADT);
    }

    public boolean cancelAppointmentByID(String appointmentID) {
        AppointmentInterface appointment = appointmentADT.get(appointmentID);
        if (appointment == null) return false;
        appointmentADT.remove(appointmentID);
        appointmentDAO.saveToFile(appointmentADT);
        return true;
    }

    // ===============================
    // ======= Sorting Methods =======
    // ===============================
    public void sortAppointmentsByDate() {
        appointmentADT.sortMapByValue(Comparator.comparing(AppointmentInterface::getAppointmentDate));
    }

    public void sortAppointmentsByDoctorID() {
        appointmentADT.sortMapByValue(Comparator.comparing(AppointmentInterface::getDoctorID));
    }

    public void sortAppointmentsByPatientID() {
        appointmentADT.sortMapByValue(Comparator.comparing(AppointmentInterface::getPatientID));
    }

    // ===============================
    // Display after sorting
    // ===============================
    public void displaySortedByDate() {
        sortAppointmentsByDate();
        displayAppointmentList();
    }

    public void displaySortedByDoctorID() {
        sortAppointmentsByDoctorID();
        displayAppointmentList();
    }

    public void displaySortedByPatientID() {
        sortAppointmentsByPatientID();
        displayAppointmentList();
    }

    // Display all appointments
    public void displayAppointmentList() {
        Object[] allObjects = appointmentADT.values();
        if (allObjects.length == 0) {
            System.out.println("No appointments available.");
            return;
        }

        System.out.println("==========================================================================================");
        System.out.printf("| %-5s | %-15s | %-10s | %-10s | %-12s | %-10s |\n",
                "No", "Appointment ID", "Patient ID", "Doctor ID", "Date", "Status");
        System.out.println("==========================================================================================");

        for (int i = 0; i < allObjects.length; i++) {
            AppointmentInterface a = (AppointmentInterface) allObjects[i];
            System.out.printf("| %-5d | %-15s | %-10s | %-10s | %-12s | %-10s |\n",
                    i + 1,
                    a.getAppointmentID(),
                    a.getPatientID(),
                    a.getDoctorID(),
                    a.getAppointmentDate(),
                    a.getStatus());
        }

        System.out.println("==========================================================================================");
    }
}
