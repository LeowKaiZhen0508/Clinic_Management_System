package entity_implementation;

import entity_interface.RoomInterface;

public class Room implements RoomInterface {
    private String roomID;
    private String doctorID;       // new field for doctor ID
    private String doctorName;
    private boolean available;
    private String patientID;

    public Room() {
        this.roomID = "";
        this.doctorID = "";
        this.doctorName = "";
        this.available = true; 
        this.patientID = null;
    }

    public Room(String roomID, String doctorID, String doctorName, boolean available) {
        this.roomID = roomID;
        this.doctorID = doctorID;
        this.doctorName = doctorName;
        this.available = available;
        this.patientID = null;
    }

    @Override
    public String getRoomID() {
        return this.roomID;
    }

    @Override
    public String getDoctorName() {
        return this.doctorName;
    }

    @Override
    public String getDoctorID() {
        return this.doctorID;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public String getPatientID() {
        return this.patientID;
    }

    @Override
    public void setRoomID(String roomID) {
        this.roomID = roomID;
    }

    @Override
    public void setDoctorID(String doctorID) {
        this.doctorID = doctorID;
    }

    @Override
    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    @Override
    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public void setPatientID(String patientID) {
        this.patientID = patientID;
    }

    @Override
    public String toString() {
        return "Room ID: " + roomID +
               ", Doctor ID: " + doctorID +
               ", Doctor Name: " + doctorName +
               ", Available: " + (available ? "Yes" : "No") +
               ", Patient ID: " + (patientID != null ? patientID : "None");
    }
}
