package dao;

import customizeADT.CustomizeADT;
import entity_implementation.Room;
import entity_interface.RoomInterface;

import java.io.*;

public class RoomDAO {

    private final String fileName = "src/data/room.txt";

    // Save all rooms to file
    public void saveToFile(CustomizeADT<String, RoomInterface, RoomInterface> roomADT) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            Object[] keys = roomADT.keys();
            for (Object key : keys) {
                RoomInterface room = roomADT.get((String) key);
                writer.write(safe(room.getRoomID()) + "|" +
                        safe(room.getDoctorID()) + "|" +
                        safe(room.getDoctorName()) + "|" +
                        room.isAvailable() + "|" +
                        safe(room.getPatientID()));
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String safe(String s) {
        return s == null ? "" : s.replace("|", " ");
    }

    // Load all rooms from file
    public CustomizeADT<String, RoomInterface, RoomInterface> loadFromFile() {
        CustomizeADT<String, RoomInterface, RoomInterface> roomADT = new CustomizeADT<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    Room room = new Room();
                    room.setRoomID(parts[0]);
                    room.setDoctorID(parts[1]);           // ✅ fixed
                    room.setDoctorName(parts[2]);         // ✅ fixed
                    room.setAvailable(Boolean.parseBoolean(parts[3]));
                    if (parts.length >= 5 && !parts[4].isEmpty()) {
                        room.setPatientID(parts[4]);
                    }
                    roomADT.put(room.getRoomID(), room);
                } else if (!line.isBlank()) {
                    System.err.println("Skipping malformed room record: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Room file not found. Starting with empty list.");
        } catch (IOException e) {
            e.printStackTrace();
        }

        return roomADT;
    }
}
