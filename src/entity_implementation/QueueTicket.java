package entity_implementation;

import entity_interface.QueueTicketInterface;

public class QueueTicket implements QueueTicketInterface{
    private final int ticketNumber;
    private final String patientID;
    private final String roomID;
    private final String consultationID;
    
    public QueueTicket() {
        this.ticketNumber = 0;
        this.patientID = "";
        this.roomID = "";
        this.consultationID = "";
    }

    public QueueTicket(int ticketNumber, String patientID, String roomID, String consultationID) {
        this.ticketNumber = ticketNumber;
        this.patientID = patientID;
        this.roomID = roomID;
        this.consultationID = consultationID;  // assign
    }

    @Override
    public int getTicketNumber() {
        return ticketNumber;
    }

    @Override
    public String getPatientID() {
        return patientID;
    }

    @Override
    public String getRoomID() {
        return roomID;
    }
    
    @Override
    public String getConsultationID() {  // new getter
        return consultationID;
    }

}