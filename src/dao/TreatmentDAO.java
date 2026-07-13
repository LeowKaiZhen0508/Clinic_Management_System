package dao;

import customizeADT.CustomizeADT;
import entity_implementation.Treatment;
import entity_interface.TreatmentInterface;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class TreatmentDAO {
    private static final String FILE_PATH = "src/data/treatment.txt";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    // Load treatments from file into CustomizeADT keyed by treatmentID
    @SuppressWarnings("unchecked")
    public CustomizeADT<String, TreatmentInterface, TreatmentInterface> loadFromFile() {
        CustomizeADT<String, TreatmentInterface, TreatmentInterface> adt = new CustomizeADT<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            int autoCounter = 1;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(";");
                // Normalize fields
                String treatmentID = null;
                String patientID = "";
                String doctorID = "";
                String diagnosis = "";
                String medication = "";
                Date date = null;
                double treatmentCost = 0.0;
                double medicineCost = 0.0;

                try {
                    if (parts[0].startsWith("T")) {
                        // normalized format: TID;patientID;doctorID;diagnosis;medication;date;treatmentCost;medicineCost(optional)
                        treatmentID = parts.length > 0 ? parts[0] : null;
                        patientID = parts.length > 1 ? parts[1] : "";
                        doctorID = parts.length > 2 ? parts[2] : "";
                        diagnosis = parts.length > 3 ? parts[3] : "";
                        medication = parts.length > 4 ? parts[4] : "";
                        if (parts.length > 5 && !parts[5].isEmpty()) date = DATE_FORMAT.parse(parts[5]);
                        if (parts.length > 6 && !parts[6].isEmpty()) treatmentCost = Double.parseDouble(parts[6]);
                        if (parts.length > 7 && !parts[7].isEmpty()) medicineCost = Double.parseDouble(parts[7]);
                    } else {
                        // legacy/alternate format: patientID;... ;date;cost  (ambiguous single cost)
                        patientID = parts.length > 0 ? parts[0] : "";
                        diagnosis = parts.length > 1 ? parts[1] : "";
                        if (parts.length > 2 && !parts[2].isEmpty()) {
                            // extra notes may be present, append
                            diagnosis = diagnosis + " " + parts[2];
                        }
                        doctorID = parts.length > 3 ? parts[3] : "";
                        medication = parts.length > 4 ? parts[4] : "";
                        if (parts.length > 5 && !parts[5].isEmpty()) date = DATE_FORMAT.parse(parts[5]);
                        if (parts.length > 6 && !parts[6].isEmpty()) {
                            double primaryCost = Double.parseDouble(parts[6]);
                            // Heuristic: if doctorID empty or diagnosis starts with "Dispensed", treat as medicineCost
                            if ((doctorID == null || doctorID.isEmpty()) ||
                                    diagnosis.toLowerCase().startsWith("dispensed")) {
                                medicineCost = primaryCost;
                            } else {
                                treatmentCost = primaryCost;
                            }
                        }
                        // generate treatment id for legacy rows
                        treatmentID = "T" + autoCounter++;
                    }
                } catch (ParseException | NumberFormatException ex) {
                    // skip malformed line but continue
                    continue;
                }

                Treatment t = new Treatment();
                t.setTreatmentID(treatmentID == null ? "T" + System.currentTimeMillis() : treatmentID);
                t.setPatientID(patientID);
                t.setDoctorID(doctorID);
                t.setDiagnosis(diagnosis);
                t.setMedication(medication);
                t.setDate(date == null ? new Date() : date);
                t.setCost(treatmentCost);
                t.setMedicineCost(medicineCost);
                adt.put(t.getTreatmentID(), t);
            }
        } catch (IOException e) {
            // file may not exist yet — return empty ADT
        }
        return adt;
    }

    // Save treatments: each line format -> treatmentID;patientID;doctorID;diagnosis;medication;yyyy-MM-dd;treatmentCost;medicineCost
    public void saveToFile(CustomizeADT<String, TreatmentInterface, TreatmentInterface> adt) {
        try (FileWriter fw = new FileWriter(FILE_PATH, false)) {
            Object[] keys = adt.keys();
            for (Object k : keys) {
                if (k == null) continue;
                TreatmentInterface t = adt.get((String) k);
                if (t == null) continue;
                String dateStr = "";
                try {
                    Date d = t.getDate();
                    if (d != null) dateStr = DATE_FORMAT.format(d);
                } catch (Exception ignored) {}
                double treatCost = t.getCost();
                double medCost = t.getMedicineCost();
                String line = String.format("%s;%s;%s;%s;%s;%s;%.2f;%.2f",
                        safe(t.getTreatmentID()),
                        safe(t.getPatientID()),
                        safe(t.getDoctorID()),
                        safe(t.getDiagnosis()),
                        safe(t.getMedication()),
                        dateStr,
                        treatCost,
                        medCost);
                fw.write(line + System.lineSeparator());
            }
        } catch (IOException e) {
            // ignore save errors for now
        }
    }

    private String safe(String s) { return s == null ? "" : s.replace(";", " "); }
}
