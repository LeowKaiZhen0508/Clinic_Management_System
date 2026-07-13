package boundary;

import entity_interface.QueueTicketInterface;
import java.util.Scanner;
import manager.*;

public class QueueTicketUI {
    private final QueueTicketManager ticketManager;
    private final PatientManager patientManager;
    private final ConsultationManager consultationManager; // declare
    private final Scanner scanner;
    private final RoomManager roomManager;

    public QueueTicketUI(QueueTicketManager ticketManager,
                         PatientManager patientManager,
                         ConsultationManager consultationManager,
                         RoomManager roomManager,
                         Scanner scanner) {
        this.ticketManager = ticketManager;
        this.patientManager = patientManager;
        this.consultationManager = consultationManager;
        this.roomManager = roomManager; // initialize
        this.scanner = scanner;
    }

    public void start() {
        int choice;
        do {
            System.out.println("\n=== QUEUE TICKET MENU ===");
            System.out.println("1. Get new queue ticket");
            System.out.println("2. Serve next ticket");
            System.out.println("3. Display all tickets");
            System.out.println("0. Back to main menu");
            System.out.print("Enter your choice: ");
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input!");
                choice = -1;
            }

            switch (choice) {
                case 1 -> getNewTicket();
                case 2 -> serveNextTicket();
                case 3 -> {
                    // print all tickets from manager (no direct display method assumed)
                    entity_interface.QueueTicketInterface[] tickets = ticketManager.getAllTickets();
                    if (tickets == null || tickets.length == 0) {
                        System.out.println("No tickets in the queue.");
                    } else {
                        System.out.println("\n=== ALL QUEUE TICKETS ===");
                        System.out.printf("| %-6s | %-10s | %-6s | %-12s |\n", "TNo", "PatientID", "Room", "ConsultationID");
                        System.out.println("-------------------------------------------------------");
                        for (entity_interface.QueueTicketInterface t : tickets) {
                            if (t == null) continue;
                            System.out.printf("| %-6d | %-10s | %-6s | %-12s |\n",
                                    t.getTicketNumber(), t.getPatientID(), t.getRoomID(), t.getConsultationID());
                        }
                    }
                }
                case 0 -> System.out.println("Returning to main menu...");
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    private void getNewTicket() {
        System.out.print("Enter patient ID: ");
        String patientID = scanner.nextLine().trim();

        // Validate patient exists
        if (!patientManager.containsPatient(patientID)) {
            System.out.println("Error: Patient ID does not exist.");
            return;
        }

        if (ticketManager.isPatientInQueue(patientID)) {
            System.out.println("Error: Patient " + patientID + " already has a ticket in the queue.");
            return;
        }

        // Check if patient already has a room assigned
        if (roomManager.isPatientAssigned(patientID)) {
            System.out.println("Error: Patient already has a room assigned. Cannot add another ticket.");
            return;
        }

        // Only pass patientID
        QueueTicketInterface ticket = ticketManager.addTicket(patientID);
        if (ticket != null) {
            System.out.println("Ticket created successfully!");
            System.out.println("Ticket Number: " + ticket.getTicketNumber());
            System.out.println("Assigned Room: " + ticket.getRoomID());
        }
    }


    private void serveNextTicket() {
        QueueTicketInterface ticket = ticketManager.dequeueTicket();
        if (ticket != null) {
            System.out.println("Serving Ticket Number: " + ticket.getTicketNumber());
            System.out.println("Patient ID: " + ticket.getPatientID());
            System.out.println("Room ID: " + ticket.getRoomID());
        } else {
            System.out.println("No tickets in the queue.");
        }
    }
}


