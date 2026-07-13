package boundary;

import customizeADT.CustomizeADT;
import entity_interface.PaymentInterface;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;
import manager.PaymentManager;
import utility.UIUtil;

public class PaymentUI {
    private final PaymentManager paymentManager;
    private final Scanner sc;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MMM-yyyy HH:mm");

    public PaymentUI(PaymentManager paymentManager, Scanner sc) {
        this.paymentManager = paymentManager;
        this.sc = sc;
    }

    public void start() {
        while (true) {
            String title = "=== PAYMENT MENU ===";
            String sep = UIUtil.separatorFor(title);
            System.out.println();
            System.out.println(sep);
            System.out.println(title);
            System.out.println(sep);
            System.out.println("1. Create manual payment record for patient");
            System.out.println("2. Auto-create aggregated payment for patient (consultation/treatment/medicine)");
            System.out.println("3. List payments for patient");
            System.out.println("4. Show outstanding amount for patient");
            System.out.println("5. Show receipt for a payment and optionally pay it");
            System.out.println("0. Back / Exit");
            System.out.print("Select: ");
            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1":
                    createPayment();
                    break;
                case "2":
                    autoCreateAggregatedPayment();
                    break;
                case "3":
                    listPaymentsForPatient();
                    break;
                case "4":
                    showOutstandingForPatient();
                    break;
                case "5":
                    showAndPayReceipt();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void createPayment() {
        System.out.print("Patient ID: ");
        String pid = sc.nextLine().trim();
        System.out.print("Amount (RM): ");
        double amt = 0;
        try {
            amt = Double.parseDouble(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount.");
            return;
        }
        if (amt < 0) {
            System.out.println("Amount cannot be negative.");
            return;
        }
        System.out.print("Details / breakdown: ");
        String details = sc.nextLine().trim();
        String id = paymentManager.createPayment(pid, amt, details);
        if (id != null) {
            System.out.println("Payment record created: " + id);
        } else {
            System.out.println("Failed to create payment record.");
        }
    }

    private void autoCreateAggregatedPayment() {
        System.out.print("Patient ID: ");
        String pid = sc.nextLine().trim();
        String paymentId = paymentManager.createPaymentForPatient(pid);
        if (paymentId != null) {
            System.out.println("Aggregated payment created: " + paymentId);
            PaymentInterface p = paymentManager.getPayment(paymentId);
            if (p != null) {
                printReceipt(p);
                System.out.print("Pay now? (y/n): ");
                String ans = sc.nextLine().trim().toLowerCase();
                if ("y".equals(ans) || "yes".equals(ans)) {
                    boolean ok = paymentManager.settlePayment(paymentId);
                    if (ok) {
                        System.out.println("Payment successful. Receipt (paid):");
                        printReceipt(paymentManager.getPayment(paymentId));
                    } else {
                        System.out.println("Payment failed (could not mark as paid).");
                    }
                }
            }
        } else {
            System.out.println("Failed to create aggregated payment (check managers/data).");
        }
    }

    private void listPaymentsForPatient() {
        System.out.print("Patient ID: ");
        String pid = sc.nextLine().trim();
        CustomizeADT<String, PaymentInterface, PaymentInterface> payments = paymentManager.getPaymentsForPatient(pid);
        if (payments == null) {
            System.out.println("No payments ADT available.");
            return;
        }
        Object[] keys = payments.keys();
        if (keys == null || keys.length == 0) {
            System.out.println("No payments found for this patient.");
            return;
        }
        String title = "Payments for patient " + pid;
        String header = String.format("%-12s %-10s %10s %-8s", "PaymentID", "PatientID", "Amount(RM)", "Status");
        String sep = UIUtil.separatorFor(title, header);
        System.out.println(sep);
        System.out.println(title);
        System.out.println(sep);
        System.out.println(header);
        System.out.println(sep);
        for (Object k : keys) {
            PaymentInterface p = payments.get((String) k);
            if (p != null) {
                System.out.printf("%-12s %-10s RM%8.2f %-8s%n",
                        p.getPaymentId(),
                        p.getPatientId(),
                        p.getAmount(),
                        p.getStatus());
            }
        }
        System.out.println(sep);
    }

    private void showOutstandingForPatient() {
        System.out.print("Patient ID: ");
        String pid = sc.nextLine().trim();
        double outstanding = paymentManager.calculateOutstandingForPatient(pid);
        System.out.printf("Estimated outstanding amount for patient %s: RM%.2f%n", pid, outstanding);
    }

    private void showAndPayReceipt() {
        System.out.print("Payment ID: ");
        String id = sc.nextLine().trim();
        PaymentInterface p = paymentManager.getPayment(id);
        if (p == null) {
            System.out.println("Payment not found for ID: " + id);
            return;
        }
        printReceipt(p);
        if (!"Paid".equalsIgnoreCase(p.getStatus())) {
            System.out.print("Pay now? (y/n): ");
            String ans = sc.nextLine().trim().toLowerCase();
            if ("y".equals(ans) || "yes".equals(ans)) {
                boolean ok = paymentManager.settlePayment(id);
                if (ok) {
                    System.out.println("Payment successful. Updated receipt:");
                    printReceipt(paymentManager.getPayment(id));
                } else {
                    System.out.println("Failed to mark payment as paid.");
                }
            }
        } else {
            System.out.println("Payment is already marked as Paid.");
        }
    }

    private void printReceipt(PaymentInterface p) {
        if (p == null) return;
        String clinicLine = "Clinic: My Clinic";
        String idLine = "Payment ID : " + nullSafe(p.getPaymentId());
        String pidLine = "Patient ID : " + nullSafe(p.getPatientId());
        Date d = p.getDate();
        String dateLine = "Date       : " + (d == null ? "N/A" : dateFormat.format(d));
        String itemsHeader = String.format("%-33s %4s %11s", "Item", "Qty", "Amount(RM)");

        String sep = UIUtil.separatorFor("---- RECEIPT ----", clinicLine, idLine, pidLine, dateLine, itemsHeader);

        System.out.println();
        System.out.println(sep);
        System.out.println("---- RECEIPT ----");
        System.out.println(clinicLine);
        System.out.println(idLine);
        System.out.println(pidLine);
        System.out.println(dateLine);
        System.out.println(sep);
        System.out.println(itemsHeader);

        String details = p.getDetails();
        if (details != null && !details.trim().isEmpty()) {
            String[] parts = details.split(";");
            for (String part : parts) {
                part = part.trim();
                if (part.isEmpty()) continue;
                String itemLabel = part;
                String qtyStr = "";
                double amt = 0.0;
                try {
                    int idx = part.lastIndexOf("RM");
                    if (idx >= 0) {
                        String num = part.substring(idx + 2).replaceAll("[^0-9.,]", "").trim();
                        num = num.replace(",", "");
                        amt = Double.parseDouble(num);
                        itemLabel = part.substring(0, idx).trim();
                    }
                } catch (Exception ignored) {}

                try {
                    java.util.regex.Matcher m = java.util.regex.Pattern.compile("x\\s*(\\d+)").matcher(part);
                    if (m.find()) {
                        qtyStr = m.group(1);
                    }
                } catch (Exception ignored) {}

                if (itemLabel.toLowerCase().startsWith("consultation")) {
                    itemLabel = itemLabel.replaceAll("^Consultation\\s*", "Consultation ");
                } else if (itemLabel.toLowerCase().startsWith("treatment")) {
                    itemLabel = itemLabel.replaceAll("^Treatment\\s*", "Treatment ");
                } else if (itemLabel.toLowerCase().startsWith("medicine")) {
                    itemLabel = itemLabel.replaceFirst("^[Mm]edicine\\s*[:]?\\s*", "Medicine: ");
                }

                System.out.printf("%-33s %4s %11.2f%n",
                        itemLabel,
                        (qtyStr.isEmpty() ? "" : qtyStr),
                        amt);
            }
        } else {
            System.out.printf("%-33s %4s %11.2f%n", "No breakdown available", "", 0.0);
        }

        String bottomSep = UIUtil.separatorFor(sep);
        System.out.println(bottomSep);
        System.out.printf("%-40s RM%8.2f%n", "TOTAL", p.getAmount());
        System.out.println("Status: " + nullSafe(p.getStatus()));
        if ("Paid".equalsIgnoreCase(p.getStatus())) {
            System.out.println("Thank you for your payment.");
        }
        System.out.println(bottomSep);
    }

    private String nullSafe(String v) { return v == null ? "N/A" : v; }
}
