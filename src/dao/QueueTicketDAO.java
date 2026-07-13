package dao;

import customizeADT.CustomizeADT;
import entity_implementation.QueueTicket;
import entity_interface.QueueTicketInterface;

import java.io.*;

public class QueueTicketDAO {

    private final String fileName = "src/data/queueTickets.txt";

    // Load CustomizeADT Queue from file
    public CustomizeADT<String, QueueTicketInterface, QueueTicketInterface> loadFromFile() {
        CustomizeADT<String, QueueTicketInterface, QueueTicketInterface> queueADT = new CustomizeADT<>();
        File file = new File(fileName);

        if (!file.exists()) {
            return queueADT; // empty queue if no file
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                // Format: ticketNumber|patientID|roomID|consultationID
                String[] parts = line.split("\\|");
                if (parts.length != 4) continue;

                int ticketNumber = Integer.parseInt(parts[0]);
                String patientID = parts[1];
                String roomID = parts[2];
                String consultationID = parts[3];

                QueueTicketInterface ticket = new QueueTicket(ticketNumber, patientID, roomID, consultationID);

                // Enqueue into ADT
                queueADT.enqueue(ticket);
            }
        } catch (Exception e) {
            System.out.println("Error loading queue tickets: " + e.getMessage());
        }

        return queueADT;
    }

    // Save CustomizeADT Queue to file
    public void saveToFile(CustomizeADT<String, QueueTicketInterface, QueueTicketInterface> queueADT) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            Object[] tickets = queueADT.toArray();
            for (Object obj : tickets) {
                if (obj != null) {
                    QueueTicketInterface ticket = (QueueTicketInterface) obj;
                    writer.write(ticket.getTicketNumber() + "|" +
                                 ticket.getPatientID() + "|" +
                                 ticket.getRoomID() + "|" +
                                 ticket.getConsultationID());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving queue tickets: " + e.getMessage());
        }
    }
}
