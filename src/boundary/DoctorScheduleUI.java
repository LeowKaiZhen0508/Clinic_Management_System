package boundary;

import entity_implementation.DoctorSchedule;
import entity_interface.DoctorScheduleInterface;
import entity_interface.RoomInterface;
import manager.DoctorScheduleManager;
import manager.DoctorManager;

import java.util.Scanner;
import manager.RoomManager;

public class DoctorScheduleUI {

    private final DoctorScheduleManager controller;
    private final DoctorManager doctorManager;
    private final Scanner scanner;
    private final RoomManager roomManager;

    public DoctorScheduleUI(DoctorScheduleManager controller, DoctorManager doctorManager, RoomManager roomManager, Scanner scanner) {
        this.controller = controller;
        this.doctorManager = doctorManager;
        this.roomManager = roomManager;
        this.scanner = scanner;
    }

    public void start() {
        int choice;
        do {
            choice = getMenuChoice();
            switch (choice) {
                case 1 -> addScheduleForm();
                case 2 -> manageScheduleForm();
                case 3 -> viewDoctorSchedule();
                case 4 -> viewDoctorsByDay();
                case 5 -> displayAllSchedules();
                case 0 -> System.out.println("Returning to Main Menu...");
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    private int getMenuChoice() {
        System.out.println("\n=== DOCTOR SCHEDULE MENU ===");
        System.out.println("1. Add doctor's schedule");
        System.out.println("2. Manage a doctor's schedule");
        System.out.println("3. View a doctor's schedule");
        System.out.println("4. View doctors by day");
        System.out.println("5. List all schedules");
        System.out.println("0. Quit");
        System.out.print("Enter choice: ");
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter a number.");
            return -1;
        }
    }

    private void addScheduleForm() {
        System.out.print("\nEnter Doctor ID (Dxxx): ");
        String doctorId = scanner.nextLine().trim();
        if (!doctorId.matches("^D\\d{3}$")) {
            System.out.println("Invalid ID format!");
            return;
        }
        if (!doctorManager.containsDoctor(doctorId)) {
            System.out.println("Doctor not found!");
            return;
        }

        String name = doctorManager.getDoctor(doctorId).getFirstName() + " " +
                      doctorManager.getDoctor(doctorId).getLastName();
        System.out.println("Doctor Name: " + name);

        System.out.print("Enter Day (Mon-Sat): ");
        String day = scanner.nextLine().trim();
        if (!day.matches("(?i)Mon|Tue|Wed|Thu|Fri|Sat")) {
            System.out.println("Invalid day!");
            return;
        }

        System.out.print("Enter Start Time (HH:mm, 24-hour, 08-20): ");
        String startTime = scanner.nextLine().trim();
        
        if (!startTime.matches("^(0[8-9]|1[0-9]|20):[0-5]\\d$")) {
            System.out.println("Invalid start!");
            return;
        }
        
        System.out.print("Enter End Time (HH:mm, 24-hour, 08-20): ");
        String endTime = scanner.nextLine().trim();

        if (!startTime.matches("^(0[8-9]|1[0-9]|20):[0-5]\\d$") ||
            !endTime.matches("^(0[8-9]|1[0-9]|20):[0-5]\\d$") ||
            startTime.compareTo(endTime) >= 0) {
            System.out.println("Invalid start/end time!");
            return;
        }
        
        if (!controller.isValidWorkingHours(startTime, endTime)) {
            System.out.println("Invalid schedule! A doctor must work at least 5 hours in a day.");
            return;
        }

        RoomInterface room = roomManager.getRoomByDoctorID(doctorId);
        if (room == null) {
            System.out.println("No room assigned to this doctor!");
            return;
        }
        String roomID = room.getRoomID();
        System.out.println("Assigned Room: " + roomID);

        // Create schedule
        DoctorSchedule newSchedule = new DoctorSchedule(doctorId, name, day, startTime, endTime, roomID);

        // Use manager to validate business rules
        if (!controller.addSchedule(newSchedule)) {
            System.out.println("Cannot add schedule. Rules: one schedule/day per doctor, max 8 hours/day, max 5 days/week.");
        } else {
            System.out.println("Schedule added successfully!");
        }
    }

    private void manageScheduleForm() {
        System.out.print("\nEnter Doctor ID to manage (Dxxx): ");
        String doctorId = scanner.nextLine().trim();

        // Validate doctor ID
        if (!doctorId.matches("^D\\d{3}$")) {
            System.out.println("Invalid ID format!");
            return;
        }
        if (!doctorManager.containsDoctor(doctorId)) {
            System.out.println("Doctor not found!");
            return;
        }

        // Ask which day to manage
        System.out.print("Enter the day to manage (Mon-Sat): ");
        String day = scanner.nextLine().trim();
        if (!day.matches("(?i)Mon|Tue|Wed|Thu|Fri|Sat")) {
            System.out.println("Invalid day!");
            return;
        }

        // Get schedule for this doctor on the specific day
        DoctorScheduleInterface oldSchedule = controller.getScheduleByDoctorAndDay(doctorId, day);
        if (oldSchedule == null) {
            System.out.println("No schedule found for Doctor " + doctorId + " on " + day + "!");
            return;
        }

        System.out.println("\nCurrent Schedule:");
        System.out.println(oldSchedule);

        // Ask if user wants to delete the schedule
        System.out.print("Do you want to delete this schedule? (yes/no): ");
        String deleteChoice = scanner.nextLine().trim().toLowerCase();
        if (deleteChoice.equals("yes") || deleteChoice.equals("y")) {
            if (controller.removeScheduleByDoctorAndDay(doctorId, day)) {
                System.out.println("Schedule deleted successfully!");
            } else {
                System.out.println("Failed to delete schedule.");
            }
            return; // exit after deletion
        }

        // Continue with update if user does not want to delete
        String name = doctorManager.getDoctor(doctorId).getFirstName() + " " +
                      doctorManager.getDoctor(doctorId).getLastName();
        System.out.println("Doctor Name: " + name);

        // Validate new start time
        System.out.print("Enter new Start Time (HH:mm, 08-20): ");
        String startTime = scanner.nextLine().trim();
        if (!startTime.matches("^(0[8-9]|1[0-9]|20):[0-5]\\d$")) {
            System.out.println("Invalid start time!");
            return;
        }

        // Validate new end time
        System.out.print("Enter new End Time (HH:mm, 08-20): ");
        String endTime = scanner.nextLine().trim();
        if (!endTime.matches("^(0[8-9]|1[0-9]|20):[0-5]\\d$") ||
            startTime.compareTo(endTime) >= 0) {
            System.out.println("Invalid end time! Must be after start time and within 08-20.");
            return;
        }
        if (!controller.isValidWorkingHours(startTime, endTime)) {
            System.out.println("Invalid schedule! A doctor must work at least 5 hours in a day.");
            return;
        }

        // Get room automatically
        RoomInterface room = roomManager.getRoomByDoctorID(doctorId);
        if (room == null) {
            System.out.println("No room assigned to this doctor!");
            return;
        }
        String roomID = room.getRoomID();
        System.out.println("Assigned Room: " + roomID);

        // Create updated schedule
        DoctorSchedule updated = new DoctorSchedule(doctorId, name, day, startTime, endTime, roomID);

        // Set availability
        System.out.print("Is Available (true/false): ");
        String availableInput = scanner.nextLine().trim();
        if (!availableInput.equalsIgnoreCase("true") && !availableInput.equalsIgnoreCase("false")) {
            System.out.println("Invalid input, defaulting to false.");
        }
        updated.setAvailable(Boolean.parseBoolean(availableInput));

        // Validate business rules when updating
        if (!controller.updateSchedule(updated)) {
            System.out.println("Cannot update schedule. Check business rules: " +
                               "one schedule/day per doctor, max 8 hours/day, max 5 days/week.");
        } else {
            System.out.println("Schedule updated successfully!");
        }
    }



    private void viewDoctorSchedule() {
        System.out.print("\nEnter Doctor ID: ");
        String doctorId = scanner.nextLine().trim();
        System.out.println(controller.getFormattedSchedule(doctorId));
    }

    private void viewDoctorsByDay() {
        System.out.print("\nEnter Day (Mon-Sat): ");
        String day = scanner.nextLine().trim();
        System.out.println(controller.getSchedulesByDay(day));
    }

    private void displayAllSchedules() {
        System.out.println("\n=== ALL DOCTOR SCHEDULES ===");
        Object[] keys = controller.getAllKeys();
        if (keys.length == 0) {
            System.out.println("No schedules available.");
            return;
        }
        for (Object key : keys) {
            DoctorSchedule schedule = (DoctorSchedule) controller.getScheduleByKey((String) key);
            System.out.println(schedule);
        }
    }
}
