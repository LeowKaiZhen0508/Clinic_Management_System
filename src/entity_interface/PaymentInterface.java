package entity_interface;

import java.util.Date;

public interface PaymentInterface {
    String getPaymentId();
    void setPaymentId(String id);

    String getPatientId();
    void setPatientId(String patientId);

    double getAmount();
    void setAmount(double amount);

    String getDetails();
    void setDetails(String details);

    Date getDate();
    void setDate(Date date);

    String getStatus();
    void setStatus(String status);
}