package boundary;

import customizeADT.CustomizeADT;
import entity_implementation.Treatment;
import entity_interface.TreatmentInterface;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.*;
import manager.TreatmentManager;
import utility.UIUtil;

public class TreatmentUI {
    private final TreatmentManager treatmentManager;
    private final Scanner sc;
    private final SimpleDateFormat dateFmt = new SimpleDateFormat("dd-MMM-yyyy");
    private String lastReport = null;

    public TreatmentUI(TreatmentManager treatmentManager, Scanner sc) {
        this.treatmentManager = treatmentManager;
        this.sc = sc;
    }

    public void start() {
        while (true) {
            String title = "--- TREATMENT MODULE  ---";
            String sep = UIUtil.separatorFor(title);
            System.out.println();
            System.out.println(sep);
            System.out.println(title);
            System.out.println(sep);
            System.out.println("1. Add/Modify treatment");
            System.out.println("2. View all treatments (printable report)");
            System.out.println("3. Reports");
            System.out.println("4. Export last report to file");
            System.out.println("5. Sort Treatments Menu");
            System.out.println("0. Back");
            System.out.print("Select: ");
            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1": addTreatment(); break;
                case "2": viewAllTreatments(); break;
                case "3": reportsMenu(); break;
                case "4": exportLastReport(); break;
                case "5": sortTreatmentsMenu(); break;
                case "0": return;
                default: System.out.println("Invalid option."); break;
            }
        }
    }
    
    private void sortTreatmentsMenu() {
    int choice;
    do {
        System.out.println("\n=== SORT TREATMENTS ===");
        System.out.println("1. By Date");
        System.out.println("2. By Patient ID");
        System.out.println("3. By Doctor ID");
        System.out.println("4. By Treatment ID");
        System.out.println("0. Back");
        System.out.print("Enter choice: ");
        try {
            choice = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            choice = -1;
        }

        switch (choice) {
            case 1 -> treatmentManager.displaySortedByDate();
            case 2 -> treatmentManager.displaySortedByPatientID();
            case 3 -> treatmentManager.displaySortedByDoctorID();
            case 4 -> treatmentManager.displaySortedByTreatmentID();
            case 0 -> System.out.println("Returning to Treatment Menu...");
            default -> System.out.println("Invalid choice. Try again.");
        }
    } while (choice != 0);
}

    private void addTreatment() {
        // collect inputs
        System.out.print("Treatment ID (leave blank to auto-generate): ");
        String id = sc.nextLine().trim();

        System.out.print("Consultation ID (leave blank if not applicable): ");
        String consultId = sc.nextLine().trim();

        System.out.print("Patient ID: ");
        String patientId = sc.nextLine().trim();

        System.out.print("Doctor ID: ");
        String doctorId = sc.nextLine().trim();

        System.out.print("Diagnosis: ");
        String diag = sc.nextLine().trim();

        System.out.print("Medication: ");
        String med = sc.nextLine().trim();

        System.out.print("Treatment cost (RM) (leave blank for 0.0): ");
        String tcS = sc.nextLine().trim();
        double cost = 0.0;
        if (!tcS.isEmpty()) {
            try {
                cost = Double.parseDouble(tcS);
            } catch (NumberFormatException e) {
                System.out.println("Invalid cost \"" + tcS + "\", using 0.0 instead.");
            }
        }

        // If consultation ID provided, prefer the specialized method that links treatment -> consultation
        // (the manager generates its own ID for this path, so any entered Treatment ID is not used)
        if (!consultId.isEmpty()) {
            if (!id.isEmpty()) {
                System.out.println("Note: a Consultation ID was provided, so the entered Treatment ID \""
                        + id + "\" is ignored — the system generates its own ID for consultation-linked treatments.");
            }
            TreatmentInterface t = treatmentManager.addTreatmentForConsultation(
                    consultId,
                    patientId,
                    doctorId,
                    diag,
                    med,
                    new Date(),
                    cost
            );
            System.out.println(t != null ? "Treatment recorded for consultation " + consultId : "Failed to record treatment.");
            return;
        }

        // fallback: create Treatment object and use manager.addTreatment
        Treatment tr = new Treatment();
        if (!id.isEmpty()) tr.setTreatmentID(id);
        else tr.setTreatmentID("T" + (System.currentTimeMillis() % 100000));
        tr.setConsultationID("");
        tr.setPatientID(patientId);
        tr.setDoctorID(doctorId);
        tr.setDiagnosis(diag);
        tr.setMedication(med);
        tr.setDate(new Date());
        tr.setCost(cost);

        boolean ok = false;
        try {
            treatmentManager.addTreatment(tr);
            ok = true;
        } catch (Exception e) {
            System.out.println("Failed to add treatment: " + e.getMessage());
        }
        if (ok) {
            System.out.println("Treatment added.");
        }
    }

    private void viewAllTreatments() {
        CustomizeADT<String, TreatmentInterface, TreatmentInterface> adt = getTreatmentADT();
        if (adt == null) {
            System.out.println("No treatment storage found.");
            return;
        }
        Object[] keys = adt.keys();
        if (keys == null || keys.length == 0) {
            System.out.println("No treatments available.");
            return;
        }

        // include Medication column
        String header = String.format("%-6s | %-8s | %-8s | %-10s | %-25s | %-15s | %-10s | %7s | %7s | %7s",
                "ID","Consult","Patient","Doctor","Diagnosis","Medication","Date","Treat","Med","Total");
        String title = "TREATMENT REPORT";
        String gen = "Generated at: " + dateFmt.format(new Date());
        String sep = UIUtil.separatorFor(title, gen, header);

        StringBuilder sb = new StringBuilder();
        sb.append(title).append("\n");
        sb.append(gen).append("\n");
        sb.append(sep).append("\n");
        sb.append(header).append("\n");
        sb.append(sep).append("\n");

        double sumTreat = 0.0, sumMed = 0.0, grand = 0.0;
        int count = 0;
        for (Object k : keys) {
            try {
                TreatmentInterface t = adt.get((String) k);
                if (t == null) continue;

                String tid = nullSafe(tryInvokeString(t, "getTreatmentID", "getId", "getID"));
                String consult = nullSafe(tryInvokeString(t, "getConsultationID", "getConsult"));
                String patient = nullSafe(tryInvokeString(t, "getPatientID", "getPatientId", "getPatient"));
                String doctor = nullSafe(tryInvokeString(t, "getDoctorID", "getDoctorId", "getDoctor"));
                String diagnosis = nullSafe(tryInvokeString(t, "getDiagnosis", "getReason", "getDescription"));
                String medText = nullSafe(tryInvokeString(t, "getMedication", "getMedicine", "getMed"));

                // sanitize
                tid = tid.replaceAll("[\\r\\n]+"," ").trim();
                consult = consult.replaceAll("[\\r\\n]+"," ").trim();
                patient = patient.replaceAll("[\\r\\n]+"," ").trim();
                doctor = doctor.replaceAll("[\\r\\n]+"," ").trim();
                diagnosis = diagnosis.replaceAll("[\\r\\n]+"," ").trim();
                medText = medText.replaceAll("[\\r\\n]+"," ").trim();

                // date
                String dateStr = tryInvokeString(t, "getDateAsString", "getDate");
                if (dateStr == null) {
                    Object dt = tryInvokeObject(t, "getDate");
                    if (dt instanceof Date) dateStr = dateFmt.format((Date) dt);
                }
                dateStr = nullSafe(dateStr).replaceAll("[\\r\\n]+"," ").trim();

                double treatCost = tryInvokeDouble(t, "getCost", "getTreatmentCost", "getTreatCost", "getTreatmentTotal");
                double medCost = tryInvokeDouble(t, "getMedicineCost", "getMedCost", "getMedicineTotal");
                double total = tryInvokeDouble(t, "getTotalCost", "getTotal", "getAmount");
                if (total == 0.0) total = treatCost + medCost;

                boolean hasMeaningfulField = !(tid.isEmpty() && consult.isEmpty() && patient.isEmpty()
                        && doctor.isEmpty() && diagnosis.isEmpty() && medText.isEmpty()
                        && (treatCost == 0.0 && medCost == 0.0));
                if (!hasMeaningfulField) continue;

                String diagShort = diagnosis.length() > 23 ? diagnosis.substring(0, 23) + "…" : diagnosis;
                String medShort = medText.length() > 13 ? medText.substring(0, 13) + "…" : medText;

                // print medication column as text, keep numeric Med column for medicine price
                sb.append(String.format("%-6s | %-8s | %-8s | %-10s | %-25s | %-15s | %-10s | %7.2f | %7.2f | %7.2f%n",
                        tid, consult, patient, doctor, diagShort, medShort, dateStr, treatCost, medCost, total));

                sumTreat += treatCost;
                sumMed += medCost;
                grand += total;
                count++;
            } catch (Exception e) {
                // skip problematic entry
            }
        }
        sb.append(sep).append("\n");
        sb.append(String.format("Totals: %d treatments | Sum Treat: RM%.2f | Sum Med: RM%.2f | Grand: RM%.2f%n",
                count, sumTreat, sumMed, grand));

        lastReport = sb.toString();
        System.out.println();
        System.out.println(lastReport);
    }

    private void reportsMenu() {
        while (true) {
            String title = "--- TREATMENT REPORTS ---";
            String sep = UIUtil.separatorFor(title);
            System.out.println();
            System.out.println(sep);
            System.out.println(title);
            System.out.println(sep);
            System.out.println("1. Treatments per patient");
            System.out.println("2. Top diagnoses");
            System.out.println("0. Back");
            System.out.print("Select: ");
            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1": reportTreatmentsPerPatient(); break;
                case "2": reportTopDiagnoses(); break;
                case "0": return;
                default: System.out.println("Invalid option."); break;
            }
        }
    }

    private void reportTreatmentsPerPatient() {
        CustomizeADT<String, TreatmentInterface, TreatmentInterface> adt = getTreatmentADT();
        if (adt == null) { System.out.println("No treatment storage found."); return; }
        Object[] keys = adt.keys();
        if (keys == null || keys.length == 0) { System.out.println("No treatments available."); return; }

        Map<String,Integer> counts = new TreeMap<>();
        for (Object k : keys) {
            TreatmentInterface t = adt.get((String) k);
            String pid = tryInvokeString(t, "getPatientID", "getPatientId", "getPatient");
            if (pid == null) pid = "Unknown";
            counts.put(pid, counts.getOrDefault(pid, 0) + 1);
        }

        String title = "TREATMENTS PER PATIENT REPORT";
        String gen = "Generated at: " + dateFmt.format(new Date());
        String sep = UIUtil.separatorFor(title, gen);
        StringBuilder sb = new StringBuilder();
        sb.append(title).append("\n");
        sb.append(gen).append("\n");
        sb.append(sep).append("\n");
        for (Map.Entry<String,Integer> e : counts.entrySet()) {
            sb.append(String.format("%-10s : %d%n", e.getKey(), e.getValue()));
        }
        lastReport = sb.toString();
        System.out.println();
        System.out.println(lastReport);
    }

    private void reportTopDiagnoses() {
        CustomizeADT<String, TreatmentInterface, TreatmentInterface> adt = getTreatmentADT();
        if (adt == null) { System.out.println("No treatment storage found."); return; }
        Object[] keys = adt.keys();
        if (keys == null || keys.length == 0) { System.out.println("No treatments available."); return; }

        Map<String,Integer> counts = new HashMap<>();
        for (Object k : keys) {
            TreatmentInterface t = adt.get((String) k);
            String diag = tryInvokeString(t, "getDiagnosis", "getReason", "getDescription");
            if (diag == null || diag.trim().isEmpty()) diag = "Unknown";
            counts.put(diag, counts.getOrDefault(diag, 0) + 1);
        }

        List<Map.Entry<String,Integer>> list = new ArrayList<>(counts.entrySet());
        list.sort((a,b)->b.getValue()-a.getValue());

        String title = "TOP DIAGNOSES REPORT";
        String gen = "Generated at: " + dateFmt.format(new Date());
        String sep = UIUtil.separatorFor(title, gen);
        StringBuilder sb = new StringBuilder();
        sb.append(title).append("\n");
        sb.append(gen).append("\n");
        sb.append(sep).append("\n");
        int rank = 1;
        for (Map.Entry<String,Integer> e : list) {
            sb.append(String.format("%2d. %-30s : %d%n", rank++, e.getKey(), e.getValue()));
            if (rank > 20) break;
        }
        lastReport = sb.toString();
        System.out.println();
        System.out.println(lastReport);
    }

    private void exportLastReport() {
        if (lastReport == null) {
            System.out.println("No report generated yet. Generate a report first (View all or Reports).");
            return;
        }
        System.out.print("Filename to export (e.g. treatment_report.txt): ");
        String fn = sc.nextLine().trim();
        if (fn.isEmpty()) fn = "treatment_report.txt";
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fn))) {
            bw.write(lastReport);
            System.out.println("Export successful: " + fn);
        } catch (IOException e) {
            System.out.println("Export failed: " + e.getMessage());
        }
    }

    private CustomizeADT<String, TreatmentInterface, TreatmentInterface> getTreatmentADT() {
        return treatmentManager.getAllTreatments();
    }

    private String tryInvokeString(Object target, String... names) {
        for (String n : names) {
            try {
                Method m = target.getClass().getMethod(n);
                Object v = m.invoke(target);
                if (v != null) return v.toString();
            } catch (Exception ignored) {}
        }
        return null;
    }

    private Object tryInvokeObject(Object target, String name) {
        try {
            Method m = target.getClass().getMethod(name);
            return m.invoke(target);
        } catch (Exception ignored) {}
        return null;
    }

    private double tryInvokeDouble(Object target, String... names) {
        for (String n : names) {
            try {
                Method m = target.getClass().getMethod(n);
                Object v = m.invoke(target);
                if (v instanceof Number) return ((Number) v).doubleValue();
                if (v instanceof String) return Double.parseDouble(((String) v).replaceAll("[^0-9.\\-]",""));
            } catch (Exception ignored) {}
        }
        return 0.0;
    }

    private String nullSafe(String s) { return s == null ? "N/A" : s; }
}
