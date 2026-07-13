package entity_implementation;

import entity_interface.DoctorScheduleInterface;

public class DoctorSchedule implements DoctorScheduleInterface {
    private final String doctorId;
    private String name;
    private String day;
    private String startTime;
    private String endTime;
    private String roomId;      
    private boolean isAvailable;

    public DoctorSchedule(String doctorId, String name, String day, String startTime, String endTime) {
        this.doctorId = doctorId;
        this.name = name;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.roomId = null;   // default no room assigned
        this.isAvailable = true;
    }
    
    public DoctorSchedule(String doctorId, String name, String day, String startTime, String endTime, String roomID) {
        this.doctorId = doctorId;
        this.name = name;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.roomId = roomID;
        this.isAvailable = true;
    }

    public DoctorSchedule(String doctorId, String name, String day, String startTime, String endTime, String roomId, boolean isAvailable) {
        this.doctorId = doctorId;
        this.name = name;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.roomId = roomId;
        this.isAvailable = isAvailable;
    }

    @Override
    public String getDoctorId() { 
        return doctorId; 
    }
    
    @Override
    public String getName() {
        return name; 
    }
    
    @Override
    public String getDay() { 
        return day; 
    }
    
    @Override
    public String getStartTime() { 
        return startTime; 
    }
    
    @Override
    public String getEndTime() { 
        return endTime; 
    }

    public String getRoomId() {
        return roomId;
    }

    @Override
    public boolean isAvailable(){
        return isAvailable;
    }
    
    @Override
    public void setDay(String day) { 
        this.day = day; 
    }
    
    @Override
    public void setStartTime(String startTime) { 
        this.startTime = startTime; 
    }
    
    @Override
    public void setEndTime(String endTime) { 
        this.endTime = endTime; 
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }
    
    @Override
    public void setAvailable(boolean available){
        this.isAvailable = available;
    }
    
    @Override
    public String toString() {
        return "Dr. " + name + " (" + doctorId + "): " + 
               day + " " + startTime + "-" + endTime + 
               (roomId != null ? " | Room: " + roomId : " | Room: Not assigned") +
               " [Available: " + (isAvailable ? "Yes" : "No") + "]";
    }
}
