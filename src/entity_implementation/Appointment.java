package entity_implementation;

import entity_interface.AppointmentInterface;

import java.io.Serializable;
import java.time.LocalDate;

public class Appointment implements AppointmentInterface, Serializable {
    private String appointmentID;
    private String patientID;
    private String doctorID;
    private String roomID;
    private LocalDate date;
    private String timeslot;
    private String status; // "Pending" or "Checked-in"

    public Appointment(String appointmentID, String patientID, String doctorID,
                       String roomID, LocalDate date, String timeslot) {
        this.appointmentID = appointmentID;
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.roomID = roomID;
        this.date = date;
        this.timeslot = timeslot;
        this.status = "Pending"; // default
    }

    @Override
    public String getAppointmentID() { return appointmentID; }

    @Override
    public String getPatientID() { return patientID; }

    @Override
    public String getDoctorID() { return doctorID; }

    @Override
    public String getRoomID() { return roomID; }

    @Override
    public LocalDate getDate() { return date; }

    @Override
    public String getTimeslot() { return timeslot; }

    @Override
    public String getStatus() { return status; }

    @Override
    public void setStatus(String status) { this.status = status; }

    @Override
    public void setRoomID(String roomID) { this.roomID = roomID; }

    @Override
    public void setTimeslot(String timeslot) { this.timeslot = timeslot; }

 @Override
    public LocalDate getAppointmentDate() {
        return date;
    }
}
