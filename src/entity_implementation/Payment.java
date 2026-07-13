package entity_implementation;

import entity_interface.PaymentInterface;
import java.util.Date;

public class Payment implements PaymentInterface {
    private String paymentId;
    private String patientId;
    private double amount;
    private String details;
    private Date date;
    private String status;

    public Payment() {
        this.date = new Date();
        this.status = "Pending";
        this.details = "";
    }

    public Payment(String paymentId, String patientId, double amount, String details, Date date, String status) {
        this.paymentId = paymentId;
        this.patientId = patientId;
        this.amount = amount;
        this.details = details;
        this.date = date;
        this.status = status;
    }

    @Override
    public String getPaymentId() { return paymentId; }
    @Override
    public void setPaymentId(String id) { this.paymentId = id; }

    @Override
    public String getPatientId() { return patientId; }
    @Override
    public void setPatientId(String patientId) { this.patientId = patientId; }

    @Override
    public double getAmount() { return amount; }
    @Override
    public void setAmount(double amount) { this.amount = amount; }

    @Override
    public String getDetails() { return details; }
    @Override
    public void setDetails(String details) { this.details = (details != null) ? details : ""; }

    @Override
    public Date getDate() { return date; }
    @Override
    public void setDate(Date date) { this.date = date; }

    @Override
    public String getStatus() { return status; }
    @Override
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("Payment[ID=%s, Patient=%s, Amount=RM%.2f, Date=%s, Status=%s, Details=%s]",
                paymentId, patientId, amount, date, status, details);
    }
}
