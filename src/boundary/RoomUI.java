package boundary;

import entity_interface.RoomInterface;
import entity_implementation.Room;
import entity_interface.DoctorInterface;
import java.util.Comparator;
import manager.*;

import java.util.Scanner;

public class RoomUI {

    private final Scanner scanner;
    private final RoomManager roomManager;
    private final DoctorManager doctorManager;   

    public RoomUI(RoomManager roomManager, DoctorManager doctorManager, Scanner scanner) {
        this.roomManager = roomManager;
        this.doctorManager = doctorManager;
        this.scanner = scanner;
    }

    public void start() {
    int choice;
    do {
        choice = getMenuChoice();
        switch (choice) {
            case 1 -> addRoom();
            case 2 -> removeRoom();
            case 3 -> listAllRooms();
            case 4 -> viewAvailableRooms();
            case 5 -> viewSortedRoomsMenu(); // NEW sorting submenu
            case 0 -> System.out.println("Returning to Main Menu...");
            default -> System.out.println("Invalid choice!");
        }
    } while (choice != 0);
}

private int getMenuChoice() {
    System.out.println("\n=== ROOM MENU ===");
    System.out.println("1. Add new room");
    System.out.println("2. Remove room");
    System.out.println("3. List all rooms");
    System.out.println("4. View available rooms");
    System.out.println("5. Sort and display rooms"); // NEW
    System.out.println("0. Quit");
    System.out.print("Enter choice: ");
    try {
        return Integer.parseInt(scanner.nextLine());
    } catch (NumberFormatException e) {
        System.out.println("Invalid input! Please enter a number.");
        return -1;
    }
}

// Sorting submenu
private void viewSortedRoomsMenu() {
    int choice;
    do {
        System.out.println("\n=== SORT ROOMS ===");
        System.out.println("1. Sort by Room ID");
        System.out.println("2. Sort by Doctor Name");
        System.out.println("3. Sort by Availability");
        System.out.println("0. Back");
        System.out.print("Enter choice: ");
        try {
            choice = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter a number.");
            choice = -1;
        }

        switch (choice) {
            case 1 -> roomManager.displaySortedByRoomID();
            case 2 -> roomManager.displaySortedByDoctorName();
            case 3 -> roomManager.displaySortedByAvailability();
            case 0 -> System.out.println("Returning to Room Menu...");
            default -> System.out.println("Invalid choice!");
        }
    } while (choice != 0);
}

    private void addRoom() {
        System.out.print("Enter Room ID (format: RXX, e.g. R01): ");
        String roomID = scanner.nextLine().trim();

        if (!roomID.matches("^R\\d{2}$")) {
            System.out.println("Error: Invalid Room ID format! Must start with 'R' followed by 2 digits (e.g., R01).");
            return; 
        }

        if (roomManager.containsRoom(roomID)) { 
            System.out.println("Error: Room ID already exists in the system.");
            return; 
        }

        System.out.print("Enter Doctor ID: ");
        String doctorID = scanner.nextLine().trim();

        DoctorInterface doctor = doctorManager.getDoctor(doctorID);
        if (doctor == null) {
            System.out.println("Error: Doctor ID does not exist! Please add the doctor first.");
            return; 
        }
        
        RoomInterface assignedRoom = roomManager.getRoomByDoctorID(doctorID);
        if (assignedRoom != null) {
            System.out.println("Error: Doctor ID is already assigned to Room " + assignedRoom.getRoomID());
            return;
        }

        String doctorName = doctor.getFirstName() + " " + doctor.getLastName();

        Room room = new Room(roomID, doctorID, doctorName, true);

        if (roomManager.addRoom(room)) {
            System.out.println("Room added successfully!");
        } else {
            System.out.println("Error: Could not add room.");
        }
    }

    private void removeRoom() {
        System.out.print("Enter Room ID to remove: ");
        String roomID = scanner.nextLine().trim();
        if (roomManager.removeRoom(roomID)) {
            System.out.println("Room removed successfully!");
        } else {
            System.out.println("Room not found.");
        }
    }

    private void listAllRooms() {
        System.out.println("\n=== ALL ROOMS ===");
        roomManager.displayRooms();
    }

    private void viewAvailableRooms() {
        System.out.println("\n=== AVAILABLE ROOMS ===");
        RoomInterface[] rooms = roomManager.getAvailableRooms();

        if (rooms.length == 0) {
            System.out.println("No rooms are currently available.");
        } else {
            // Table header
            System.out.printf("%-5s %-15s %-20s %-10s%n", "No.", "Room ID", "Doctor Name", "Available");
            System.out.println("-----------------------------------------------------");

            // Table rows
            for (int i = 0; i < rooms.length; i++) {
                RoomInterface room = rooms[i];
                System.out.printf("%-5d %-15s %-20s %-10s%n",
                        i + 1,
                        room.getRoomID(),
                        room.getDoctorName(),
                        room.isAvailable() ? "Yes" : "No");
            }
        }
    }
    

}
