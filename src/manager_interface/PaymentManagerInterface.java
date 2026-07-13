package manager_interface;

import customizeADT.CustomizeADT;
import entity_interface.PaymentInterface;

public interface PaymentManagerInterface {
    String createPayment(String patientId, double amount, String details);
    boolean settlePayment(String paymentId);
    PaymentInterface getPayment(String paymentId);
    CustomizeADT<String, PaymentInterface, PaymentInterface> getPaymentsForPatient(String patientId);
    CustomizeADT<String, PaymentInterface, PaymentInterface> getAllPayments();
    double calculateOutstandingForPatient(String patientId); // sum pending payments

    // NEW: aggregate from consultation/treatment/medicine ADTs and create a payment record
    String createPaymentForPatient(String patientId);
}
