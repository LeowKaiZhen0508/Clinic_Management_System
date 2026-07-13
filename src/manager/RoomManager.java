package manager;

import customizeADT.CustomizeADT;
import dao.RoomDAO;
import entity_interface.RoomInterface;
import manager_interface.RoomManagerInterface;
import entity_interface.DoctorInterface;
import java.util.Comparator;

public class RoomManager implements RoomManagerInterface {

    private CustomizeADT<String, RoomInterface, RoomInterface> roomADT;
    private final RoomDAO roomDAO;
    private final DoctorManager doctorManager;

    public RoomManager(DoctorManager doctorManager) {
        this.roomDAO = new RoomDAO();
        this.roomADT = roomDAO.loadFromFile();
        this.doctorManager = doctorManager;
    }

    @Override
    public boolean addRoom(RoomInterface room) {
        if (room == null) return false;

        if (roomADT.containsKey(room.getRoomID())) {
            System.out.println("Error: Room ID already exists.");
            return false;
        }

        DoctorInterface doctor = doctorManager.getDoctor(room.getDoctorID());
        if (doctor == null) {
            System.out.println("Error: Doctor ID does not exist.");
            return false;
        }

        room.setDoctorName(doctor.getFirstName() + " " + doctor.getLastName());

        roomADT.put(room.getRoomID(), room);
        roomDAO.saveToFile(roomADT); // persist changes
        return true;
    }

    @Override
    public RoomInterface getRoom(String roomID) {
        return roomID == null ? null : roomADT.get(roomID);
    }

    @Override
    public boolean removeRoom(String roomID) {
        if (roomID == null || !roomADT.containsKey(roomID)) return false;
        RoomInterface room = roomADT.get(roomID);
        if (room != null && !room.isAvailable()) {
            System.out.println("Error: Cannot remove room " + roomID + " while it is occupied.");
            return false;
        }
        roomADT.remove(roomID);
        roomDAO.saveToFile(roomADT); // persist changes
        return true;
    }

    @Override
    public void displayRooms() {
        Object[] allRooms = roomADT.values();
        if (allRooms.length == 0) {
            System.out.println("No rooms available.");
            return;
        }

        System.out.printf("%-5s %-15s %-15s %-20s %-10s %-15s%n",
                "No.", "Room ID", "Doctor ID", "Doctor Name", "Available", "Patient ID");
        System.out.println("--------------------------------------------------------------------------------");

        for (int i = 0; i < allRooms.length; i++) {
            RoomInterface room = (RoomInterface) allRooms[i];
            if (room != null) {
                System.out.printf("%-5d %-15s %-15s %-20s %-10s %-15s%n",
                i + 1,
                room.getRoomID(),                    // Room ID
                room.getDoctorID(),                  // Doctor ID
                room.getDoctorName(),                // Doctor Name
                room.isAvailable() ? "Yes" : "No",   // Available
                room.getPatientID() != null ? room.getPatientID() : "None"); // Patient ID
            }
        }
    }


    @Override
    public boolean containsRoom(String roomID) {
        return roomID != null && roomADT.containsKey(roomID);
    }

    @Override
    public int getRoomCount() {
        return roomADT.size();
    }

    @Override
    public RoomInterface[] getAvailableRooms() {
        Object[] allRooms = roomADT.values();
        int count = 0;

        // First count available rooms
        for (Object obj : allRooms) {
            RoomInterface room = (RoomInterface) obj;
            if (room != null && room.isAvailable()) {
                count++;
            }
        }

        // Create array to store them
        RoomInterface[] availableRooms = new RoomInterface[count];
        int index = 0;
        for (Object obj : allRooms) {
            RoomInterface room = (RoomInterface) obj;
            if (room != null && room.isAvailable()) {
                availableRooms[index++] = room;
            }
        }

        return availableRooms;
    }

    // Mark room as occupied
    public boolean occupyRoom(String roomID, String patientID) {
        RoomInterface room = getRoom(roomID);
        if (room != null && room.isAvailable()) {
            room.setAvailable(false);
            room.setPatientID(patientID);
            roomADT.put(roomID, room);
            roomDAO.saveToFile(roomADT);
            return true;
        }
        return false;
    }

    // Free a room
    public boolean freeRoom(String roomID) {
        RoomInterface room = getRoom(roomID);
        if (room != null && !room.isAvailable()) {
            room.setAvailable(true);
            room.setPatientID(null);
            roomADT.put(roomID, room);
            roomDAO.saveToFile(roomADT);
            return true;
        }
        return false;
    }
    
    // Get a room by Doctor ID (returns first match)
    public RoomInterface getRoomByDoctorID(String doctorID) {
        if (doctorID == null) return null;

        Object[] allRooms = roomADT.values();
        for (Object obj : allRooms) {
            RoomInterface room = (RoomInterface) obj;
            if (room != null && doctorID.equals(room.getDoctorID())) {
                return room; // return the first match
            }
        }
        return null; // not found
    }
    
    public RoomInterface[] getAllRooms() {
        Object[] all = roomADT.values();
        RoomInterface[] rooms = new RoomInterface[all.length];
        for (int i = 0; i < all.length; i++) {
            rooms[i] = (RoomInterface) all[i];
        }
        return rooms;
    }
    
    public RoomInterface getFirstAvailableRoom() {
        RoomInterface[] allRooms = getAllRooms();
        for (RoomInterface r : allRooms) {
            if (r.isAvailable()) return r;
        }
        return null;
    }
    
    @Override
    public boolean isPatientAssigned(String patientID) {
        Object[] allRooms = roomADT.values();
        for (Object obj : allRooms) {
            if (obj != null) {
                RoomInterface room = (RoomInterface) obj;
                if (patientID.equals(room.getPatientID())) {
                    return true; // patient already has a room
                }
            }
        }
        return false; // patient not assigned yet
    }
    
    // Inside RoomManager
    @Override
    public RoomInterface getRoomByPatientID(String patientID) {
        Object[] rooms = roomADT.values(); // get all stored rooms from the map
        for (Object obj : rooms) {
            if (obj != null) {
                RoomInterface room = (RoomInterface) obj;
                if (!room.isAvailable() && patientID.equals(room.getPatientID())) {
                    return room;
                }
            }
        }
        return null;
    }
    
    // Sorting
public void sortRoomsByRoomID() {
    roomADT.sortMapByValue(Comparator.comparing(RoomInterface::getRoomID));
}

public void sortRoomsByDoctorName() {
    roomADT.sortMapByValue(Comparator.comparing(RoomInterface::getDoctorName));
}

public void sortRoomsByAvailability() {
    roomADT.sortMapByValue((r1, r2) -> Boolean.compare(r2.isAvailable(), r1.isAvailable()));
}

// Display after sorting
public void displaySortedByRoomID() {
    sortRoomsByRoomID();
    displayRooms(); // your existing display method
}

public void displaySortedByDoctorName() {
    sortRoomsByDoctorName();
    displayRooms();
}

public void displaySortedByAvailability() {
    sortRoomsByAvailability();
    displayRooms();
}
    


}
