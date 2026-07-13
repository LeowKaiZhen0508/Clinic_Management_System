package entity_interface;

public interface RoomInterface {
    String getRoomID();
    String getDoctorID();
    String getDoctorName();
    boolean isAvailable();
    String getPatientID();

    void setRoomID(String counterID); 
    void setDoctorID(String doctorID);
    void setDoctorName(String doctorName);
    void setAvailable(boolean available);
    void setPatientID(String patientID);
}
