package entity_interface;

public interface DoctorScheduleInterface {
    // Getters
    String getDoctorId();
    String getName();
    String getDay();
    String getStartTime();
    String getEndTime();
    String getRoomId();
    boolean isAvailable();

    // Setters
    void setDay(String day);
    void setRoomId(String roomId);
    void setStartTime(String startTime);
    void setEndTime(String endTime);
    void setAvailable(boolean available);
}
