package dao;

import customizeADT.CustomizeADT;
import entity_implementation.DoctorSchedule;
import entity_interface.DoctorScheduleInterface;

import java.io.*;

public class DoctorScheduleDAO {

    private final String fileName = "src/data/doctor_schedule.txt";

    // Save all doctor schedules to file
    public void saveToFile(CustomizeADT<String, DoctorScheduleInterface, DoctorScheduleInterface> scheduleADT) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            Object[] keys = scheduleADT.keys();
            for (Object key : keys) {
                DoctorScheduleInterface schedule = scheduleADT.get((String) key);
                writer.write(
                        safe(schedule.getDoctorId()) + "|" +
                        safe(schedule.getName()) + "|" +
                        safe(schedule.getDay()) + "|" +
                        safe(schedule.getStartTime()) + "|" +
                        safe(schedule.getEndTime()) + "|" +
                        (schedule.getRoomId() != null ? safe(schedule.getRoomId()) : "None") + "|" +
                        schedule.isAvailable()
                );
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String safe(String s) {
        return s == null ? "" : s.replace("|", " ");
    }

    // Load all doctor schedules from file
    public CustomizeADT<String, DoctorScheduleInterface, DoctorScheduleInterface> loadFromFile() {
        CustomizeADT<String, DoctorScheduleInterface, DoctorScheduleInterface> scheduleADT = new CustomizeADT<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    DoctorSchedule schedule = new DoctorSchedule(
                            parts[0],   // doctorId
                            parts[1],   // name
                            parts[2],   // day
                            parts[3],   // startTime
                            parts[4]    // endTime
                    );

                    // RoomId (optional, may be "None")
                    if (parts.length >= 6 && !"None".equals(parts[5])) {
                        schedule.setRoomId(parts[5]);
                    }

                    // Available status
                    if (parts.length >= 7) {
                        schedule.setAvailable(Boolean.parseBoolean(parts[6]));
                    }

                    // ✅ Unique key per slot: doctorId_day_startTime
                    String key = parts[0] + "_" + parts[2] + "_" + parts[3];
                    scheduleADT.put(key, schedule);
                } else if (!line.isBlank()) {
                    System.err.println("Skipping malformed doctor schedule record: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Doctor schedule file not found. Starting with empty list.");
        } catch (IOException e) {
            e.printStackTrace();
        }

        return scheduleADT;
    }
}
