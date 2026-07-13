package manager;

import customizeADT.CustomizeADT;
import dao.TreatmentDAO;
import entity_implementation.Treatment;
import entity_interface.TreatmentInterface;
import java.util.Comparator;
import java.util.Date;
import manager_interface.TreatmentManagerInterface;
import utility.ReportUtil;

public class TreatmentManager implements TreatmentManagerInterface {
    private CustomizeADT<String, TreatmentInterface, TreatmentInterface> treatmentADT;
    private TreatmentDAO treatmentDAO;

    public TreatmentManager() {
        this.treatmentDAO = new TreatmentDAO();
        this.treatmentADT = treatmentDAO.loadFromFile();
        if (this.treatmentADT == null) this.treatmentADT = new CustomizeADT<>();
    }

    // Existing method: add treatment object directly
    @Override
    public void addTreatment(TreatmentInterface treatment) {
        treatmentADT.put(treatment.getTreatmentID(), treatment);
        saveTreatments();
    }

    // Generates an ID that isn't currently in use, so a removed treatment's
    // freed-up "Tn" slot can never collide with (and silently overwrite) a
    // still-live treatment.
    private String generateNextTreatmentID() {
        int n = treatmentADT.size() + 1;
        String id = "T" + n;
        while (treatmentADT.containsKey(id)) {
            n++;
            id = "T" + n;
        }
        return id;
    }

    // Overloaded helper: create & add treatment with separate treatment/medicine costs
    public TreatmentInterface addTreatmentForConsultation(String consultationID,
                                                          String patientID,
                                                          String doctorID,
                                                          String diagnosis,
                                                          String medication,
                                                          Date date,
                                                          double treatmentCost,
                                                          double medicineCost) {
        if (patientID == null || patientID.trim().isEmpty()) return null;
        String treatmentID = generateNextTreatmentID();
        Treatment t = new Treatment();
        t.setTreatmentID(treatmentID);
        t.setConsultationID(consultationID == null ? "" : consultationID);
        t.setPatientID(patientID);
        t.setDoctorID(doctorID == null ? "" : doctorID);
        t.setDiagnosis(diagnosis == null ? "" : diagnosis);
        t.setMedication(medication == null ? "" : medication);
        t.setDate(date == null ? new Date() : date);
        t.setCost(treatmentCost);
        t.setMedicineCost(medicineCost);
        treatmentADT.put(treatmentID, t);
        saveTreatments();
        return t;
    }

    // Backwards-compatible wrapper: single cost param treated as treatmentCost, medicineCost = 0
    public TreatmentInterface addTreatmentForConsultation(String consultationID,
                                                          String patientID,
                                                          String doctorID,
                                                          String diagnosis,
                                                          String medication,
                                                          Date date,
                                                          double treatmentCost) {
        return addTreatmentForConsultation(consultationID, patientID, doctorID, diagnosis, medication, date, treatmentCost, 0.0);
    }

    /**
     * Record a medicine dispense for a patient. If an existing treatment for the patient
     * (preferably with same consultationID) exists, update its medicineCost and medication text.
     * Otherwise create a new treatment record with treatmentCost=0 and medicineCost set.
     */
    public TreatmentInterface recordOrUpdateDispense(String consultationID,
                                                     String patientID,
                                                     String doctorID,
                                                     String medicationText,
                                                     Date date,
                                                     double medicineCost) {
        if (patientID == null || patientID.trim().isEmpty()) return null;

        // try to find best existing treatment for this patient
        Object[] keys = treatmentADT.keys();
        Treatment best = null;
        Date bestDate = null;
        for (Object k : keys) {
            TreatmentInterface ti = treatmentADT.get((String) k);
            if (ti == null) continue;
            if (!patientID.equals(ti.getPatientID())) continue;

            // prefer exact consultation match
            if (consultationID != null && !consultationID.isEmpty() && consultationID.equals(ti.getConsultationID())) {
                best = (ti instanceof Treatment) ? (Treatment) ti : null;
                break;
            }

            // otherwise select most recent treatment for this patient
            try {
                Date d = ti.getDate();
                if (best == null) {
                    best = (ti instanceof Treatment) ? (Treatment) ti : null;
                    bestDate = d;
                } else if (d != null && (bestDate == null || d.after(bestDate))) {
                    best = (ti instanceof Treatment) ? (Treatment) ti : null;
                    bestDate = d;
                }
            } catch (Exception ignored) {}
        }

        if (best != null) {
            // update existing
            try {
                // accumulate medicine cost if any
                double prevMed = 0.0;
                try { prevMed = best.getMedicineCost(); } catch (Exception ignored) {}
                best.setMedicineCost(prevMed + medicineCost);
                best.setMedication((best.getMedication() == null || best.getMedication().isEmpty())
                        ? medicationText
                        : best.getMedication() + "; " + medicationText);
                if (date != null) best.setDate(date);
                treatmentADT.put(best.getTreatmentID(), best);
                saveTreatments();
                return best;
            } catch (Exception ignored) {}
        }

        // no suitable existing treatment found -> create new
        return addTreatmentForConsultation(
                consultationID == null ? "" : consultationID,
                patientID,
                doctorID == null ? "" : doctorID,
                "Dispensed medicine",
                medicationText == null ? "" : medicationText,
                date == null ? new Date() : date,
                0.0,
                medicineCost
        );
    }

    @Override
    public CustomizeADT<String, TreatmentInterface, TreatmentInterface> getAllTreatments() {
        return treatmentADT;
    }

    @Override
    public CustomizeADT<String, TreatmentInterface, TreatmentInterface> getTreatmentsForPatient(String patientID) {
        CustomizeADT<String, TreatmentInterface, TreatmentInterface> patientTreatments = new CustomizeADT<>();
        Object[] keys = treatmentADT.keys();
        for (Object key : keys) {
            TreatmentInterface t = treatmentADT.get((String) key);
            if (t != null && patientID != null && patientID.equals(t.getPatientID())) {
                patientTreatments.put(t.getTreatmentID(), t);
            }
        }
        return patientTreatments;
    }

    // human readable history for a patient
    public String getTreatmentHistoryReport(String patientID) {
        CustomizeADT<String, TreatmentInterface, TreatmentInterface> adt = getTreatmentsForPatient(patientID);
        Object[] keys = adt.keys();
        if (keys == null || keys.length == 0) return "No treatment history for patient " + patientID;
        StringBuilder sb = new StringBuilder();
        sb.append("=== Treatment History for ").append(patientID).append(" ===\n");
        sb.append(String.format("%-6s | %-10s | %-12s | %-20s | %-10s%n",
                "TID", "ConsultID", "DoctorID", "Diagnosis", "Date"));
        for (Object k : keys) {
            TreatmentInterface t = adt.get((String) k);
            if (t == null) continue;
            String dateStr = t.getDate() == null ? "N/A" : t.getDate().toString();
            sb.append(String.format("%-6s | %-10s | %-12s | %-20s | %-10s%n",
                    t.getTreatmentID(),
                    t.getConsultationID(),
                    t.getDoctorID(),
                    (t.getDiagnosis() == null ? "N/A" : t.getDiagnosis()),
                    dateStr));
        }
        return sb.toString();
    }

    @Override
    public void loadTreatments() {
        this.treatmentADT = treatmentDAO.loadFromFile();
        if (this.treatmentADT == null) this.treatmentADT = new CustomizeADT<>();
    }

    @Override
    public void saveTreatments() {
        treatmentDAO.saveToFile(treatmentADT);
    }

    // small helper: remove a treatment (if you need)
    public boolean removeTreatment(String treatmentID) {
        if (treatmentADT.get(treatmentID) == null) return false;
        treatmentADT.remove(treatmentID);
        saveTreatments();
        return true;
    }

    // ============================
    // REPORTS (Treatment)
    // ============================

    public String reportTreatmentsPerPatient() {
        Object[] keys = treatmentADT.keys();
        if (keys == null || keys.length == 0) return "No treatments available.";
        CustomizeADT<String, Integer, Integer> perPatient = new CustomizeADT<>();
        for (Object k : keys) {
            TreatmentInterface t = treatmentADT.get((String) k);
            if (t == null) continue;
            String pid = t.getPatientID();
            Integer current = perPatient.get(pid);
            perPatient.put(pid, current == null ? 1 : current + 1);
        }
        StringBuilder sb = new StringBuilder("=== Treatments per Patient ===\n");
        Object[] patientKeys = perPatient.keys();
        for (Object pid : patientKeys) {
            sb.append(String.format("%s : %d\n", pid, perPatient.get((String) pid)));
        }
        return sb.toString();
    }

    public String reportTopDiagnoses(int topN) {
        Object[] keys = treatmentADT.keys();
        if (keys == null || keys.length == 0) return "No treatments available.";
        CustomizeADT<String, Integer, Integer> diagCount = new CustomizeADT<>();
        for (Object k : keys) {
            TreatmentInterface t = treatmentADT.get((String) k);
            if (t == null) continue;
            String d = t.getDiagnosis() == null ? "Unknown" : t.getDiagnosis().trim();
            Integer current = diagCount.get(d);
            diagCount.put(d, current == null ? 1 : current + 1);
        }
        StringBuilder sb = new StringBuilder("=== Top Diagnoses ===\n");
        Object[] diagKeys = diagCount.keys();
        for (Object diag : diagKeys) {
            sb.append(String.format("%s : %d\n", diag, diagCount.get((String) diag)));
        }
        return sb.toString();
    }

    /**
     * Convenience: export a report text to file using shared ReportUtil.
     */
    public boolean exportReport(String filename, String reportContent) {
        return ReportUtil.exportToFile(filename, reportContent);
    }
    
    public void sortTreatmentsByDate() {
    treatmentADT.sortMapByValue(Comparator.comparing(TreatmentInterface::getDate));
}

public void sortTreatmentsByPatientID() {
    treatmentADT.sortMapByValue(Comparator.comparing(TreatmentInterface::getPatientID, String.CASE_INSENSITIVE_ORDER));
}

public void sortTreatmentsByDoctorID() {
    treatmentADT.sortMapByValue(Comparator.comparing(TreatmentInterface::getDoctorID, String.CASE_INSENSITIVE_ORDER));
}

public void sortTreatmentsByTreatmentID() {
    treatmentADT.sortMapByValue(Comparator.comparing(TreatmentInterface::getTreatmentID, String.CASE_INSENSITIVE_ORDER));
}

// =========================
// Display sorted treatments
// =========================
public void displaySortedByDate() {
    sortTreatmentsByDate();
    displayTreatments();
}

public void displaySortedByPatientID() {
    sortTreatmentsByPatientID();
    displayTreatments();
}

public void displaySortedByDoctorID() {
    sortTreatmentsByDoctorID();
    displayTreatments();
}

public void displaySortedByTreatmentID() {
    sortTreatmentsByTreatmentID();
    displayTreatments();
}

// =========================
// Display all treatments
// =========================
public void displayTreatments() {
    Object[] allTreatments = treatmentADT.values();
    if (allTreatments == null || allTreatments.length == 0) {
        System.out.println("No treatments available.");
        return;
    }

    System.out.printf("%-5s %-10s %-10s %-12s %-20s %-10s %-10s%n",
            "No.", "TID", "ConsultID", "PatientID", "Diagnosis", "DoctorID", "Date");
    System.out.println("--------------------------------------------------------------------------------");

    for (int i = 0; i < allTreatments.length; i++) {
        TreatmentInterface t = (TreatmentInterface) allTreatments[i];
        if (t != null) {
            String dateStr = t.getDate() == null ? "N/A" : t.getDate().toString();
            System.out.printf("%-5d %-10s %-10s %-12s %-20s %-10s %-10s%n",
                    i + 1,
                    t.getTreatmentID() == null ? "N/A" : t.getTreatmentID(),
                    t.getConsultationID() == null ? "N/A" : t.getConsultationID(),
                    t.getPatientID() == null ? "N/A" : t.getPatientID(),
                    t.getDiagnosis() == null ? "N/A" : t.getDiagnosis(),
                    t.getDoctorID() == null ? "N/A" : t.getDoctorID(),
                    dateStr);
        }
    }
}
}
