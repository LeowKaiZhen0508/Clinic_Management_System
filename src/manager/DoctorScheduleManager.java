package manager;

import customizeADT.CustomizeADT;
import dao.DoctorScheduleDAO;
import entity_implementation.DoctorSchedule;
import entity_interface.DoctorScheduleInterface;
import manager_interface.DoctorScheduleManagerInterface;

import java.util.Comparator;

public class DoctorScheduleManager implements DoctorScheduleManagerInterface {

    private CustomizeADT<String, DoctorScheduleInterface, DoctorScheduleInterface> scheduleADT;
    private DoctorScheduleDAO dao;

    public DoctorScheduleManager() {
        dao = new DoctorScheduleDAO();
        scheduleADT = dao.loadFromFile(); // load from file at start
    }

    // ========================
    // Add schedule
    // ========================
    @Override
    public boolean addSchedule(DoctorSchedule schedule) {
        int startHour = Integer.parseInt(schedule.getStartTime().split(":")[0]);
        int startMin = Integer.parseInt(schedule.getStartTime().split(":")[1]);
        int endHour = Integer.parseInt(schedule.getEndTime().split(":")[0]);
        int endMin = Integer.parseInt(schedule.getEndTime().split(":")[1]);

        int startTotalMinutes = startHour * 60 + startMin;
        int endTotalMinutes = endHour * 60 + endMin;

        if (endTotalMinutes <= startTotalMinutes) {
            System.out.println("Error: End time must be after start time.");
            return false;
        }

        int durationMinutes = endTotalMinutes - startTotalMinutes;
        if (durationMinutes > 8 * 60) {
            System.out.println("Error: Schedule exceeds 8 working hours.");
            return false;
        }
        if (durationMinutes < 300) {
            System.out.println("Error: Schedule must be at least 5 hours.");
            return false;
        }

        // Check existing working days (distinct days already scheduled for this doctor,
        // not counting the day being added if it's already among them)
        java.util.Set<String> workingDays = new java.util.HashSet<>();
        Object[] keys = scheduleADT.keys();
        for (Object k : keys) {
            DoctorScheduleInterface s = scheduleADT.get((String) k);
            if (s != null && s.getDoctorId().equals(schedule.getDoctorId())) {
                workingDays.add(s.getDay().toLowerCase());
            }
        }
        boolean isNewDay = !workingDays.contains(schedule.getDay().toLowerCase());
        if (isNewDay && workingDays.size() >= 5) {
            System.out.println("Error: Doctor already has 5 working days scheduled.");
            return false;
        }

        // Check for overlap with any existing interval already scheduled for this doctor+day
        for (Object k : keys) {
            DoctorScheduleInterface s = scheduleADT.get((String) k);
            if (s != null &&
                s.getDoctorId().equals(schedule.getDoctorId()) &&
                s.getDay().equalsIgnoreCase(schedule.getDay()) &&
                timeRangesOverlap(schedule.getStartTime(), schedule.getEndTime(), s.getStartTime(), s.getEndTime())) {
                System.out.println("Error: New schedule overlaps with an existing schedule for this doctor on " + schedule.getDay() + ".");
                return false;
            }
        }

        // Create 30-minute intervals
        int intervalStart = startTotalMinutes;
        while (intervalStart + 30 <= endTotalMinutes) {
            int intervalEnd = intervalStart + 30;

            String intervalStartStr = String.format("%02d:%02d", intervalStart / 60, intervalStart % 60);
            String intervalEndStr   = String.format("%02d:%02d", intervalEnd / 60, intervalEnd % 60);

            String key = generateKey(schedule.getDoctorId(), schedule.getDay(), intervalStartStr);

            DoctorSchedule intervalSchedule = new DoctorSchedule(
                schedule.getDoctorId(),
                schedule.getName(),
                schedule.getDay(),
                intervalStartStr,
                intervalEndStr,
                schedule.getRoomId(),
                true
            );

            scheduleADT.put(key, intervalSchedule);
            intervalStart += 30;
        }

        dao.saveToFile(scheduleADT);
        return true;
    }

    // ========================
    // Get schedule
    // ========================
    public DoctorScheduleInterface getScheduleByKey(String key) {
        return scheduleADT.get(key);
    }

    // A day's schedule is stored internally as many 30-minute interval records;
    // this reconstructs the doctor's full working-hours range for that day
    // (earliest start to latest end) instead of returning just the first slice.
    public DoctorScheduleInterface getScheduleByDoctorAndDay(String doctorId, String day) {
        Object[] keys = scheduleADT.keys();
        String earliestStart = null, latestEnd = null, name = null, roomId = null;
        boolean anyAvailable = false;
        for (Object key : keys) {
            DoctorScheduleInterface schedule = scheduleADT.get((String) key);
            if (schedule != null &&
                doctorId.equals(schedule.getDoctorId()) &&
                day.equalsIgnoreCase(schedule.getDay())) {
                if (earliestStart == null || schedule.getStartTime().compareTo(earliestStart) < 0) {
                    earliestStart = schedule.getStartTime();
                }
                if (latestEnd == null || schedule.getEndTime().compareTo(latestEnd) > 0) {
                    latestEnd = schedule.getEndTime();
                }
                if (name == null) name = schedule.getName();
                if (roomId == null) roomId = schedule.getRoomId();
                if (schedule.isAvailable()) anyAvailable = true;
            }
        }
        if (earliestStart == null) return null;
        return new DoctorSchedule(doctorId, name, day, earliestStart, latestEnd, roomId, anyAvailable);
    }

    public DoctorSchedule getSchedule(String doctorId, String day) {
        return (DoctorSchedule) getScheduleByDoctorAndDay(doctorId, day);
    }

    @Override
    public DoctorSchedule getSchedule(String doctorId) {
        Object[] keys = scheduleADT.keys();
        for (Object key : keys) {
            if (((String) key).startsWith(doctorId + "_")) {
                return (DoctorSchedule) scheduleADT.get((String) key);
            }
        }
        return null;
    }

    @Override
    public String getFormattedSchedule(String doctorId) {
        StringBuilder sb = new StringBuilder();
        Object[] keys = scheduleADT.keys();
        int count = 0;

        sb.append("\nDoctor's Schedule for ").append(doctorId).append(":\n");
        sb.append("==========================================================================\n");
        sb.append(String.format("%-10s %-20s %-10s %-10s %-10s %-10s%n",
                "Doctor ID", "Doctor Name", "Day", "Start", "End", "Room"));
        sb.append("==========================================================================\n");

        for (Object key : keys) {
            DoctorScheduleInterface schedule = scheduleADT.get((String) key);
            if (schedule != null && schedule.getDoctorId().equals(doctorId)) {
                sb.append(String.format("%-10s %-20s %-10s %-10s %-10s %-10s%n",
                        schedule.getDoctorId(),
                        schedule.getName(),
                        schedule.getDay(),
                        schedule.getStartTime(),
                        schedule.getEndTime(),
                        (schedule.getRoomId() != null ? schedule.getRoomId() : "Not Assigned")));
                count++;
            }
        }

        if (count == 0) {
            sb.append("No schedules found for this doctor.\n");
        }

        sb.append("==========================================================================\n");
        return sb.toString();
    }

    // ========================
    // Remove schedule
    // ========================
    @Override
    public boolean removeSchedule(String doctorId) {
        boolean removed = false;
        Object[] keys = scheduleADT.keys();
        for (Object key : keys) {
            if (((String) key).startsWith(doctorId + "_")) {
                scheduleADT.remove((String) key);
                removed = true;
            }
        }
        if (removed) dao.saveToFile(scheduleADT);
        return removed;
    }

    public boolean removeSchedule(String doctorId, String day) {
        boolean removed = false;
        Object[] keys = scheduleADT.keys();
        for (Object key : keys) {
            if (((String) key).startsWith(doctorId + "_" + day)) {
                scheduleADT.remove((String) key);
                removed = true;
            }
        }
        if (removed) dao.saveToFile(scheduleADT);
        return removed;
    }

    // ========================
    // Update schedule
    // ========================
    // Rebuilds the full set of 30-minute intervals for this doctor+day (rather than
    // touching a single interval), so shortened/lengthened hours don't leave stale
    // interval records behind. Rolls back if the new hours are rejected.
    @Override
    public boolean updateSchedule(DoctorSchedule schedule) {
        String doctorId = schedule.getDoctorId();
        String day = schedule.getDay();

        java.util.List<DoctorScheduleInterface> oldIntervals = new java.util.ArrayList<>();
        Object[] keys = scheduleADT.keys();
        for (Object k : keys) {
            DoctorScheduleInterface s = scheduleADT.get((String) k);
            if (s != null && s.getDoctorId().equals(doctorId) && s.getDay().equalsIgnoreCase(day)) {
                oldIntervals.add(s);
            }
        }
        if (oldIntervals.isEmpty()) return false;

        removeScheduleByDoctorAndDay(doctorId, day);
        if (addSchedule(schedule)) {
            return true;
        }

        // New hours were rejected (duration/overlap/day-count rule) — restore the old intervals.
        for (DoctorScheduleInterface old : oldIntervals) {
            String key = generateKey(old.getDoctorId(), old.getDay(), old.getStartTime());
            scheduleADT.put(key, old);
        }
        dao.saveToFile(scheduleADT);
        return false;
    }

    // ========================
    // Display schedules
    // ========================
    @Override
    public void displayAllSchedules() {
        Object[] keys = scheduleADT.keys();
        if (keys.length == 0) {
            System.out.println("No doctor schedules available.");
            return;
        }

        System.out.println("\n=== DOCTOR SCHEDULES ===");
        System.out.println("=============================================================================================================");
        System.out.printf("| %-5s | %-10s | %-20s | %-10s | %-10s | %-10s | %-10s | %-10s |\n",
                "No", "Doctor ID", "Doctor Name", "Day", "Start", "End", "Room", "Available");
        System.out.println("=============================================================================================================");

        for (int i = 0; i < keys.length; i++) {
            DoctorSchedule schedule = (DoctorSchedule) scheduleADT.get((String) keys[i]);
            System.out.printf("| %-5d | %-10s | %-20s | %-10s | %-10s | %-10s | %-10s | %-10s |\n",
                    (i + 1),
                    schedule.getDoctorId(),
                    schedule.getName(),
                    schedule.getDay(),
                    schedule.getStartTime(),
                    schedule.getEndTime(),
                    (schedule.getRoomId() != null ? schedule.getRoomId() : "Not Assigned"),
                    (schedule.isAvailable() ? "Yes" : "No"));
        }

        System.out.println("=============================================================================================================");
    }

    // ========================
    // Sorting Methods using CustomizeADT Merge Sort
    // ========================
    public void sortSchedulesByDoctorID() {
        scheduleADT.sortMapByValue(Comparator.comparing(DoctorScheduleInterface::getDoctorId, String.CASE_INSENSITIVE_ORDER));
    }

    private int dayOrder(String day) {
        switch (day.toLowerCase()) {
            case "monday": return 1;
            case "tuesday": return 2;
            case "wednesday": return 3;
            case "thursday": return 4;
            case "friday": return 5;
            case "saturday": return 6;
            default: return 8;
        }
    }

    public void sortSchedulesByDay() {
        scheduleADT.sortMapByValue(Comparator.comparingInt(s -> dayOrder(s.getDay())));
    }

    public void sortSchedulesByStartTime() {
        scheduleADT.sortMapByValue(Comparator.comparing(DoctorScheduleInterface::getStartTime));
    }

    // ========================
    // Utility methods
    // ========================
    @Override
    public int getScheduleCount() {
        return scheduleADT.size();
    }

    // NOTE: this only reports whether the doctor has *any* schedule interval anywhere
    // in the week still marked available — it cannot answer "is this doctor free right
    // now" since it takes no day/time. Use isAvailable(doctorId, day, time) for that.
    @Override
    public boolean isAvailable(String doctorId) {
        Object[] keys = scheduleADT.keys();
        for (Object key : keys) {
            if (((String) key).startsWith(doctorId + "_")) {
                DoctorScheduleInterface schedule = scheduleADT.get((String) key);
                if (schedule.isAvailable()) {
                    return true;
                }
            }
        }
        return false;
    }

    // Checks whether the doctor has a schedule interval covering this exact
    // day/time (e.g. day="Mon", time="09:30") and that interval is available.
    public boolean isAvailable(String doctorId, String day, String time) {
        Object[] keys = scheduleADT.keys();
        for (Object key : keys) {
            DoctorScheduleInterface schedule = scheduleADT.get((String) key);
            if (schedule != null &&
                doctorId.equals(schedule.getDoctorId()) &&
                day.equalsIgnoreCase(schedule.getDay()) &&
                time.compareTo(schedule.getStartTime()) >= 0 &&
                time.compareTo(schedule.getEndTime()) < 0) {
                return schedule.isAvailable();
            }
        }
        return false;
    }

    public DoctorScheduleInterface[] getAllSchedulesForDoctorAsArray(String doctorId) {
        Object[] keys = scheduleADT.keys();
        int count = 0;
        for (Object key : keys) {
            DoctorScheduleInterface schedule = scheduleADT.get((String) key);
            if (schedule.getDoctorId().equals(doctorId)) {
                count++;
            }
        }

        DoctorScheduleInterface[] schedules = new DoctorScheduleInterface[count];
        int index = 0;
        for (Object key : keys) {
            DoctorScheduleInterface schedule = scheduleADT.get((String) key);
            if (schedule.getDoctorId().equals(doctorId)) {
                schedules[index++] = schedule;
            }
        }
        return schedules;
    }

    @Override
    public String getSchedulesByDay(String day) {
        StringBuilder result = new StringBuilder();
        Object[] keys = scheduleADT.keys();
        for (Object key : keys) {
            DoctorScheduleInterface schedule = scheduleADT.get((String) key);
            if (schedule.getDay().equalsIgnoreCase(day)) {
                result.append(schedule.toString()).append("\n");
            }
        }
        return result.length() > 0 ? result.toString() : "No schedules found for " + day;
    }

    public Object[] getAllKeys() {
        return scheduleADT.keys();
    }

    public void displaySchedulesSortedByDoctorID() {
        sortSchedulesByDoctorID();
        displayAllSchedules();
    }

    public void displaySchedulesSortedByDay() {
        sortSchedulesByDay();
        displayAllSchedules();
    }

    public void displaySchedulesSortedByStartTime() {
        sortSchedulesByStartTime();
        displayAllSchedules();
    }

    public boolean isValidWorkingHours(String startTime, String endTime) {
        int startHour = Integer.parseInt(startTime.split(":")[0]);
        int startMin = Integer.parseInt(startTime.split(":")[1]);
        int endHour = Integer.parseInt(endTime.split(":")[0]);
        int endMin = Integer.parseInt(endTime.split(":")[1]);
        int durationMinutes = (endHour * 60 + endMin) - (startHour * 60 + startMin);

        return durationMinutes >= 300 && durationMinutes <= 8 * 60; // Between 5 and 8 hours
    }
    
    // True if [startA, endA) and [startB, endB) (each "HH:mm") overlap at all.
    private boolean timeRangesOverlap(String startA, String endA, String startB, String endB) {
        return startA.compareTo(endB) < 0 && startB.compareTo(endA) < 0;
    }

    // ========================
    // Key generator (consistent everywhere)
    // ========================
    private String generateKey(String doctorId, String day, String startTime) {
        int hour = Integer.parseInt(startTime.split(":")[0]);
        int min = Integer.parseInt(startTime.split(":")[1]);
        int startMinutes = hour * 60 + min;
        return doctorId + "_" + day + "_" + startMinutes;
    }
    
    /**
 * Remove all schedule intervals for a specific doctor on a specific day.
 *
 * @param doctorId The ID of the doctor
 * @param day The day to remove schedules for (case-insensitive)
 * @return true if any schedule was removed, false otherwise
 */
public boolean removeScheduleByDoctorAndDay(String doctorId, String day) {
    boolean removed = false;
    Object[] keys = scheduleADT.keys();
    for (Object key : keys) {
        DoctorScheduleInterface schedule = scheduleADT.get((String) key);
        if (schedule != null &&
            schedule.getDoctorId().equals(doctorId) &&
            schedule.getDay().equalsIgnoreCase(day)) {
            scheduleADT.remove((String) key);
            removed = true;
        }
    }
    if (removed) dao.saveToFile(scheduleADT); // persist changes
    return removed;
}
}
