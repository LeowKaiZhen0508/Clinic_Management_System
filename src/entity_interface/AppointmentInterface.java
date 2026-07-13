package entity_interface;

import java.time.LocalDate;

public interface AppointmentInterface {
    String getAppointmentID();
    String getPatientID();
    String getDoctorID();
    String getRoomID();
    LocalDate getDate();
    String getTimeslot();
    String getStatus();
    void setStatus(String status);
    void setRoomID(String roomID);
    void setTimeslot(String timeslot);
    // Alias of getDate() kept for call-site compatibility — both must always
    // return the same value (see Appointment.getAppointmentDate()).
    LocalDate getAppointmentDate();
}
