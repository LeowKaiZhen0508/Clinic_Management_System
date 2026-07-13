package manager_interface;

import entity_implementation.DoctorSchedule;

public interface DoctorScheduleManagerInterface {
    

    boolean addSchedule(DoctorSchedule schedule);   // Add a new doctor schedule

    DoctorSchedule getSchedule(String doctorId);    // Get a schedule by doctor ID

    boolean removeSchedule(String doctorId);        // Remove a schedule by doctor ID

    boolean updateSchedule(DoctorSchedule schedule); // Update an existing schedule

    boolean isAvailable(String doctorId);           // Check if a doctor is available

    String getFormattedSchedule(String doctorId);   // Display formatted schedule by doctor ID

    void displayAllSchedules();                     // List all schedules

    String getSchedulesByDay(String day);           // List schedules filtered by day

    int getScheduleCount();                          // Total number of schedules
}
