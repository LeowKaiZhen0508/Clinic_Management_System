package manager;

import customizeADT.CustomizeADT;
import dao.PaymentDAO;
import entity_implementation.Payment;
import entity_interface.ConsultationInterface;
import entity_interface.PaymentInterface;
import entity_interface.TreatmentInterface; // added import
import java.util.Comparator;
import java.util.Date;
import java.util.UUID;
import manager_interface.PaymentManagerInterface;

public class PaymentManager implements PaymentManagerInterface {
    private CustomizeADT<String, PaymentInterface, PaymentInterface> payments;
    private PaymentDAO dao;
    private ConsultationManager consultationManager; // optional
    private TreatmentManager treatmentManager; // optional
    private MedicineManager medicineManager; // optional

    // Backwards-compatible constructor (keeps old two-arg usage)
    public PaymentManager(ConsultationManager consultationManager, TreatmentManager treatmentManager) {
        this(consultationManager, treatmentManager, null);
    }

    // Main constructor with optional medicine manager
    public PaymentManager(ConsultationManager consultationManager, TreatmentManager treatmentManager, MedicineManager medicineManager) {
        this.dao = new PaymentDAO();
        try {
            this.payments = dao.loadFromFile();
        } catch (Exception e) {
            System.err.println("Error loading payments from file: " + e.getMessage());
            e.printStackTrace();
            this.payments = null;
        }
        if (this.payments == null) this.payments = new CustomizeADT<>();
        this.consultationManager = consultationManager;
        this.treatmentManager = treatmentManager;
        this.medicineManager = medicineManager;
    }

    @Override
    public String createPayment(String patientId, double amount, String details) {
        if (amount < 0) {
            System.err.println("Payment amount cannot be negative.");
            return null;
        }
        String id = "P" + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 8).toUpperCase();
        Payment p = new Payment();
        p.setPaymentId(id);
        p.setPatientId(patientId);
        p.setAmount(amount);
        p.setDetails(details);
        p.setDate(new Date());
        p.setStatus("Pending");
        payments.put(id, p);
        try {
            dao.saveToFile(payments);
        } catch (Exception e) {
            System.err.println("Failed to save payments after createPayment: " + e.getMessage());
            e.printStackTrace();
        }
        return id;
    }

    @Override
    public boolean settlePayment(String paymentId) {
        if (payments == null) {
            System.err.println("payments ADT is null in settlePayment()");
            return false;
        }
        PaymentInterface p = payments.get(paymentId);
        if (p == null) {
            System.err.println("settlePayment: payment not found for id=" + paymentId);
            return false;
        }
        p.setStatus("Paid");
        try {
            dao.saveToFile(payments);
        } catch (Exception e) {
            System.err.println("Failed to save payments after settlePayment: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
        return true;
    }

    @Override
    public PaymentInterface getPayment(String paymentId) {
        if (payments == null) {
            return null;
        }
        return payments.get(paymentId);
    }

    @Override
    public CustomizeADT<String, PaymentInterface, PaymentInterface> getPaymentsForPatient(String patientId) {
        CustomizeADT<String, PaymentInterface, PaymentInterface> out = new CustomizeADT<>();
        if (payments == null) return out;
        Object[] keys = payments.keys();
        if (keys == null || keys.length == 0) return out;
        for (Object k : keys) {
            try {
                PaymentInterface p = payments.get((String) k);
                if (p != null && patientId.equals(p.getPatientId())) {
                    out.put(p.getPaymentId(), p);
                }
            } catch (ClassCastException cce) {
                System.err.println("Invalid key type in payments.keys(): " + cce.getMessage());
            } catch (Exception e) {
                System.err.println("Unexpected error iterating payments in getPaymentsForPatient: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return out;
    }

    @Override
    public CustomizeADT<String, PaymentInterface, PaymentInterface> getAllPayments() {
        return payments;
    }

    @Override
    public double calculateOutstandingForPatient(String patientId) {
        double sum = 0.0;
        if (payments != null) {
            Object[] keys = payments.keys();
            if (keys != null) {
                for (Object k : keys) {
                    try {
                        PaymentInterface p = payments.get((String) k);
                        if (p != null && patientId.equals(p.getPatientId()) && "Pending".equalsIgnoreCase(p.getStatus())) {
                            sum += p.getAmount();
                        }
                    } catch (ClassCastException cce) {
                        System.err.println("Invalid key type in payments.keys(): " + cce.getMessage());
                    } catch (Exception e) {
                        System.err.println("Unexpected error iterating payments in calculateOutstandingForPatient: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            }
        } else {
            System.err.println("payments ADT is null in calculateOutstandingForPatient()");
        }

        // Optionally include treatment totals
        if (treatmentManager != null) {
            CustomizeADT<String, TreatmentInterface, TreatmentInterface> t = null;
            try {
                t = treatmentManager.getTreatmentsForPatient(patientId);
            } catch (Exception e) {
                System.err.println("Error obtaining treatments for patient from treatmentManager: " + e.getMessage());
                e.printStackTrace();
            }
            if (t != null) {
                Object[] tkeys = t.keys();
                if (tkeys != null) {
                    for (Object tk : tkeys) {
                        TreatmentInterface tr = t.get((String) tk);
                        if (tr != null) sum += tr.getTotalCost();
                    }
                }
            }
        }

        return sum;
    }

    
    @Override
    public String createPaymentForPatient(String patientId) {
        double consultationTotal = 0.0;
        double treatmentTotal = 0.0;
        double medicineTotal = 0.0;
        StringBuilder details = new StringBuilder();

        // Consultations (use ConsultationManager.getConsultationsByPatientID)
        if (consultationManager != null) {
            try {
                ConsultationInterface[] cons = consultationManager.getConsultationsByPatientID(patientId);
                if (cons != null) {
                    for (ConsultationInterface c : cons) {
                        if (c == null) continue;
                        double fee = c.getFee();
                        consultationTotal += fee;
                        details.append(String.format("Consultation %s: RM%.2f; ", c.getConsultationID(), fee));
                    }
                }
            } catch (Exception e) {
                System.err.println("Error aggregating consultations: " + e.getMessage());
                e.printStackTrace();
            }
        }

        // Treatments (procedure cost + any dispensed-medicine cost recorded on the treatment)
        if (treatmentManager != null) {
            try {
                CustomizeADT<String, TreatmentInterface, TreatmentInterface> t = treatmentManager.getTreatmentsForPatient(patientId);
                if (t != null) {
                    Object[] tkeys = t.keys();
                    if (tkeys != null) {
                        for (Object tk : tkeys) {
                            TreatmentInterface tr = t.get((String) tk);
                            if (tr == null) continue;
                            treatmentTotal += tr.getCost();
                            details.append(String.format("Treatment %s: RM%.2f; ", tr.getTreatmentID(), tr.getCost()));

                            double medCost = tr.getMedicineCost();
                            if (medCost > 0) {
                                medicineTotal += medCost;
                                details.append(String.format("Medicine (Treatment %s): RM%.2f; ", tr.getTreatmentID(), medCost));
                            }
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Error aggregating treatments: " + e.getMessage());
                e.printStackTrace();
            }
        }

        double grandTotal = consultationTotal + treatmentTotal + medicineTotal;
        if (details.length() == 0) details.append("Auto-billing for patient " + patientId + "; ");
        details.append(String.format("Totals => Consultation: RM%.2f; Treatment: RM%.2f; Medicine: RM%.2f; GrandTotal: RM%.2f",
                consultationTotal, treatmentTotal, medicineTotal, grandTotal));

        // create payment record
        try {
            return createPayment(patientId, grandTotal, details.toString());
        } catch (Exception e) {
            System.err.println("Failed to create aggregated payment: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    // =========================
    // Sorting Methods (using CustomizeADT merge sort)
    // =========================
    public void sortPaymentsByPaymentID() {
        payments.sortMapByValue(Comparator.comparing(PaymentInterface::getPaymentId, String.CASE_INSENSITIVE_ORDER));
    }

    public void sortPaymentsByPatientID() {
        payments.sortMapByValue(Comparator.comparing(PaymentInterface::getPatientId, String.CASE_INSENSITIVE_ORDER));
    }

    public void sortPaymentsByAmount() {
        payments.sortMapByValue(Comparator.comparingDouble(PaymentInterface::getAmount));
    }

    public void sortPaymentsByStatus() {
        payments.sortMapByValue(Comparator.comparing(PaymentInterface::getStatus, String.CASE_INSENSITIVE_ORDER));
    }

    public void sortPaymentsByDate() {
        payments.sortMapByValue(Comparator.comparing(PaymentInterface::getDate));
    }

    // =========================
    // Display sorted payments
    // =========================
    public void displaySortedByPaymentID() {
        sortPaymentsByPaymentID();
        displayPayments();
    }

    public void displaySortedByPatientID() {
        sortPaymentsByPatientID();
        displayPayments();
    }

    public void displaySortedByAmount() {
        sortPaymentsByAmount();
        displayPayments();
    }

    public void displaySortedByStatus() {
        sortPaymentsByStatus();
        displayPayments();
    }

    public void displaySortedByDate() {
        sortPaymentsByDate();
        displayPayments();
    }
    
    public void displayPayments() {
    Object[] allObjects = payments.values();
    if (allObjects.length == 0) {
        System.out.println("No payments available.");
        return;
    }

    for (Object obj : allObjects) {
        PaymentInterface p = (PaymentInterface) obj; // safe cast
        System.out.println("======================================");
        System.out.println("Payment ID   : " + p.getPaymentId());
        System.out.println("Patient ID   : " + p.getPatientId());
        System.out.println("Amount       : RM" + String.format("%.2f", p.getAmount()));
        System.out.println("Status       : " + p.getStatus());
        System.out.println("Date         : " + p.getDate());
        System.out.println("Details      : " + p.getDetails());
        System.out.println("======================================\n");
    }
}
}
