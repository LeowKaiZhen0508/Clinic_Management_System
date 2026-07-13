package manager;

import customizeADT.CustomizeADT;
import dao.QueueTicketDAO;
import entity_implementation.QueueTicket;
import entity_interface.ConsultationInterface;
import entity_interface.QueueTicketInterface;
import entity_interface.RoomInterface;
import java.util.Comparator;

public class QueueTicketManager {
    private final CustomizeADT<String, QueueTicketInterface, QueueTicketInterface> queueADT;
    private final QueueTicketDAO queueTicketDAO;
    private final RoomManager roomManager;
    private int lastTicketNumber = 0;
    private ConsultationManager consultationManager;

    public QueueTicketManager(RoomManager roomManager, ConsultationManager consultationManager) {
        this.roomManager = roomManager;
        this.consultationManager = consultationManager; // initialize it here
        this.queueTicketDAO = new QueueTicketDAO();
        this.queueADT = queueTicketDAO.loadFromFile();

        // find last ticket number
        Object[] allTicketsObj = queueADT.toArray();
        for (Object obj : allTicketsObj) {
            if (obj != null) {
                QueueTicketInterface t = (QueueTicketInterface) obj;
                if (t.getTicketNumber() > lastTicketNumber) {
                    lastTicketNumber = t.getTicketNumber();
                }
            }
        }
    }

    // Enqueue: add new ticket (persists via DAO)
    public QueueTicketInterface addTicket(String patientID) {
        if (isPatientInQueue(patientID)) {
            System.out.println("Patient is already in the queue.");
            return null;
        }

        // Find first available room
        RoomInterface room = roomManager.getFirstAvailableRoom();
        if (room == null) {
            System.out.println("No available room for this patient.");
            return null;
        }

        // Occupy the room
        roomManager.occupyRoom(room.getRoomID(), patientID);

        // Preview the consultation ID this ticket will likely become, using the
        // same collision-safe generator ConsultationManager itself uses when the
        // consultation is actually created (kept in sync — see generateNextConsultationID()).
        String nextConsultationID = consultationManager.generateNextConsultationID();

        // Generate next ticket number
        lastTicketNumber++;
        QueueTicketInterface ticket = new QueueTicket(lastTicketNumber, patientID, room.getRoomID(), nextConsultationID);

        // Enqueue into queue ADT
        queueADT.enqueue(ticket);

        // Save the queue to file
        queueTicketDAO.saveToFile(queueADT);

        return ticket;
    }

    // Get last consultation for a given patient
    public ConsultationInterface getLastConsultationByPatient(String patientID) {
        ConsultationInterface[] consultations = consultationManager.getConsultationsByPatientID(patientID);
        if (consultations == null || consultations.length == 0) return null;
        return consultations[consultations.length - 1];
    }

    // Dequeue next ticket from persistent queue and persist change
    public QueueTicketInterface dequeueTicket() {
        QueueTicketInterface ticket = (QueueTicketInterface) queueADT.dequeue();
        if (ticket != null) {
            roomManager.freeRoom(ticket.getRoomID());
            queueTicketDAO.saveToFile(queueADT);
        }
        return ticket;
    }

    // Peek at first ticket without removing
    public QueueTicketInterface peek() {
        return (QueueTicketInterface) queueADT.peekQueue();
    }

    // Removes the ticket belonging to a specific patient (wherever it sits in the
    // queue) and frees their room, instead of blindly popping the FIFO front —
    // needed when a specific patient is being consulted out of order (e.g.
    // multiple rooms running consultations in parallel).
    public QueueTicketInterface dequeueTicketForPatient(String patientID) {
        Object[] all = queueADT.toArray();
        for (Object obj : all) {
            if (obj == null) continue;
            QueueTicketInterface t = (QueueTicketInterface) obj;
            if (t.getPatientID().equals(patientID)) {
                if (removeTicketByNumber(t.getTicketNumber())) {
                    roomManager.freeRoom(t.getRoomID());
                    return t;
                }
                return null;
            }
        }
        return null;
    }

    // Get number of tickets in queue
    public int getQueueSize() {
        return queueADT.size();
    }

    // Prevent duplicate patient queue entries
    public boolean isPatientInQueue(String patientID) {
        Object[] all = queueADT.toArray();
        for (Object o : all) {
            if (o == null) continue;
            QueueTicketInterface t = (QueueTicketInterface) o;
            if (t.getPatientID().equals(patientID)) return true;
        }
        return false;
    }

    // Get all tickets as a typed array (used by UI/other managers)
    public QueueTicketInterface[] getAllTickets() {
        Object[] all = queueADT.toArray();
        // count non-null entries
        int count = 0;
        for (Object obj : all) {
            if (obj != null) count++;
        }
        QueueTicketInterface[] result = new QueueTicketInterface[count];
        int i = 0;
        for (Object obj : all) {
            if (obj != null) {
                result[i++] = (QueueTicketInterface) obj;
            }
        }
        return result;
    }

    // Clear all tickets in persistent queue and persist
    public void clearAllTickets() {
        queueADT.clear();
        queueTicketDAO.saveToFile(queueADT);
        lastTicketNumber = 0;
    }

    // Replace internal persistent queue with provided ADT contents, then persist and update lastTicketNumber
    public void replaceQueueWith(CustomizeADT<String, QueueTicketInterface, QueueTicketInterface> newQueueADT) {
        // clear current
        queueADT.clear();

        // enqueue all from provided ADT (preserves order)
        Object[] all = newQueueADT.toArray();
        for (Object o : all) {
            if (o != null) queueADT.enqueue((QueueTicketInterface) o);
        }

        // persist
        queueTicketDAO.saveToFile(queueADT);

        // recalc lastTicketNumber
        Object[] allNow = queueADT.toArray();
        lastTicketNumber = 0;
        for (Object obj : allNow) {
            if (obj != null) {
                QueueTicketInterface t = (QueueTicketInterface) obj;
                if (t.getTicketNumber() > lastTicketNumber) lastTicketNumber = t.getTicketNumber();
            }
        }
    }
    
    // ==========================
    // Sorting using CustomizeADT
    // ==========================
    public void sortTicketsByTicketNumber() {
        queueADT.sortMapByValue(Comparator.comparingInt(QueueTicketInterface::getTicketNumber));
    }

    public void sortTicketsByPatientID() {
        queueADT.sortMapByValue(Comparator.comparing(QueueTicketInterface::getPatientID));
    }

    public void sortTicketsByRoomID() {
        queueADT.sortMapByValue(Comparator.comparing(QueueTicketInterface::getRoomID));
    }

    // ==========================
    // Display Methods
    // ==========================
    public void displayQueue() {
    Object[] tickets = queueADT.toArray(); // use toArray() instead of values()
    if (tickets.length == 0) {
        System.out.println("No tickets in queue.");
        return;
    }

    System.out.println("=== QUEUE TICKETS ===");
    System.out.printf("%-10s %-10s %-10s %-15s%n", "Ticket#", "PatientID", "RoomID", "ConsultationID");
    System.out.println("--------------------------------------------");

    for (Object obj : tickets) {
        if (obj == null) continue;
        QueueTicketInterface t = (QueueTicketInterface) obj;
        System.out.printf("%-10d %-10s %-10s %-15s%n",
                t.getTicketNumber(),
                t.getPatientID(),
                t.getRoomID(),
                t.getConsultationID());
    }
}

    public void displaySortedByTicketNumber() {
        sortTicketsByTicketNumber();
        displayQueue();
    }

    public void displaySortedByPatientID() {
        sortTicketsByPatientID();
        displayQueue();
    }

    public void displaySortedByRoomID() {
        sortTicketsByRoomID();
        displayQueue();
    }
    
// Tickets live on the ADT's *queue* side (added via enqueue()), not its map
// side — keys()/get(K)/remove(K) operate on an entirely separate, always-empty
// backing array here, so this used to never find a match. Rebuild the queue
// instead, excluding the target ticket.
public boolean removeTicketByNumber(int ticketNumber) {
    Object[] all = queueADT.toArray();
    boolean found = false;
    java.util.List<QueueTicketInterface> remaining = new java.util.ArrayList<>();
    for (Object obj : all) {
        if (obj == null) continue;
        QueueTicketInterface t = (QueueTicketInterface) obj;
        if (t.getTicketNumber() == ticketNumber) {
            found = true;
        } else {
            remaining.add(t);
        }
    }
    if (!found) return false;

    queueADT.clear();
    for (QueueTicketInterface t : remaining) {
        queueADT.enqueue(t);
    }
    queueTicketDAO.saveToFile(queueADT); // persist changes
    return true;
}
}
