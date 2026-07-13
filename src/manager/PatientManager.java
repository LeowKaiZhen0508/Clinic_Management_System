package manager;

import customizeADT.CustomizeADT;
import dao.PatientDAO;
import entity_interface.PatientInterface;
import entity_interface.QueueTicketInterface;
import java.util.Comparator;
import manager_interface.PatientManagerInterface;

public class PatientManager implements PatientManagerInterface {
    private CustomizeADT<String, PatientInterface, PatientInterface> patientADT;      // map usage
    // Now patientQueueADT stores system QueueTicketInterface objects (admin-facing ADT queue)
    private final CustomizeADT<String, QueueTicketInterface, QueueTicketInterface> patientQueueADT; // queue usage (holds QueueTicketInterface)
    private PatientDAO patientDAO;

    // optional link to the system-wide QueueTicketManager
    private QueueTicketManager systemQueueManager = null;

    // local queue removed: patientQueueADT is now the admin/system ticket queue (integrated with QueueTicketManager)

    public PatientManager() {
        patientDAO = new PatientDAO();
        patientADT = patientDAO.retrieveFromFile();
        patientQueueADT = new CustomizeADT<>(); // now holds QueueTicketInterface objects
    }

    // wire system queue manager after both managers are created
    public void setSystemQueueManager(QueueTicketManager queueManager) {
        this.systemQueueManager = queueManager;
        // sync ADT queue from persistent system queue on wiring / startup
        if (this.systemQueueManager != null) {
            QueueTicketInterface[] tickets = this.systemQueueManager.getAllTickets();
            if (tickets != null) {
                for (QueueTicketInterface t : tickets) {
                    if (t != null) patientQueueADT.enqueue(t);
                }
            }
        }
    }

    // Admin can enable local queue operations (join/leave) when needed
    public void enableLocalQueueForAdmin() { /* kept for compatibility - no-op now */ }
    public void disableLocalQueueForAdmin() { /* kept for compatibility - no-op now */ }

    // Add a new patient (map)
    @Override
    public boolean addPatient(PatientInterface patient) {
        boolean added = false;
        if (!patientADT.containsKey(patient.getStudentID())) {
            patientADT.put(patient.getStudentID(), patient);
            patientDAO.saveToFile(patientADT);
            added = true;
        }
        return added;
    }

    // Get patient by ID (map)
    @Override
    public PatientInterface getPatient(String patientID) {
        return patientADT.get(patientID);
    }

    // Display all patients (implements PatientManagerInterface)
    @Override
    public void displayPatients() {
        if (patientADT.isEmpty()) {
            System.out.println("No patients available.");
            return;
        }

        System.out.println("====================================================================================================");
        System.out.printf("| %-5s | %-10s | %-20s | %-5s | %-6s | %-35s |\n",
                "No", "Student ID", "Patient Name", "Age", "Gender", "Email");
        System.out.println("====================================================================================================");

        Object[] keys = patientADT.keys(); // get all patient IDs
        for (int i = 0; i < keys.length; i++) {
            PatientInterface p = patientADT.get((String) keys[i]); // get patient by ID
            System.out.printf("| %-5d | %-10s | %-20s | %-5d | %-6s | %-35s |\n",
                    i + 1,
                    p.getStudentID(),
                    p.getName(),
                    p.getAge(),
                    p.getGender(),
                    p.getEmail());
        }

        System.out.println("====================================================================================================");
    }

    // Check if patient exists
    @Override
    public boolean containsPatient(String patientID) {
        return patientADT.containsKey(patientID);
    }

    // Update patient info (persist)
    @Override
    public boolean updatePatient(String patientID, PatientInterface updatedPatient) {
        if (!patientADT.containsKey(patientID)) return false;
        patientADT.put(patientID, updatedPatient);
        patientDAO.saveToFile(patientADT);
        return true;
    }

    // Remove patient (persist). Also removes any queue ticket the patient still
    // holds AND frees the room it occupied, so a deleted patient doesn't leave
    // a dangling queue entry or a permanently-occupied room (appointments/
    // consultations/payments for this ID are intentionally left in place as
    // historical records — only the active queue ticket, which represents
    // in-progress state, is cleaned up here).
    @Override
    public boolean removePatient(String patientID) {
        if (!patientADT.containsKey(patientID)) return false;
        if (isPatientInQueue(patientID) && systemQueueManager != null) {
            systemQueueManager.dequeueTicketForPatient(patientID); // removes ticket + frees room
            removeFromLocalADT(patientID); // keep the local admin-facing mirror in sync
        }
        patientADT.remove(patientID);
        patientDAO.saveToFile(patientADT);
        return true;
    }

    private void removeFromLocalADT(String patientID) {
        Object[] all = patientQueueADT.toArray();
        patientQueueADT.clear();
        for (Object o : all) {
            if (o == null) continue;
            QueueTicketInterface t = (QueueTicketInterface) o;
            if (!t.getPatientID().equals(patientID)) {
                patientQueueADT.enqueue(t);
            }
        }
    }

    // =========================
    // Admin/system queue integration using PatientManager's ADT
    // =========================
    // Enqueue patient into the system queue via QueueTicketManager and also into patientQueueADT
    public QueueTicketInterface enqueuePatientToSystemQueue(String patientID) {
        if (systemQueueManager == null) return null;
        if (!containsPatient(patientID)) return null;
        // avoid duplicate: check ADT for existing ticket for this patient
        if (isPatientInQueue(patientID)) return null;

        QueueTicketInterface ticket = systemQueueManager.addTicket(patientID);
        if (ticket != null) {
            patientQueueADT.enqueue(ticket); // keep ADT in sync (admin-facing)
        }
        return ticket;
    }

    // Dequeue the next system ticket. The persistent system queue (via
    // QueueTicketManager) is authoritative; the local admin-facing ADT is then
    // brought back in sync by removing the *same* ticket, rather than each
    // queue being dequeued independently (which could silently return two
    // different tickets if the two queues had ever drifted out of sync).
    public QueueTicketInterface dequeueSystemTicketFromADT() {
        if (systemQueueManager == null) return null;
        QueueTicketInterface persisted = systemQueueManager.dequeueTicket();
        if (persisted == null) return null;

        Object[] all = patientQueueADT.toArray();
        patientQueueADT.clear();
        for (Object o : all) {
            if (o == null) continue;
            QueueTicketInterface t = (QueueTicketInterface) o;
            if (t.getTicketNumber() != persisted.getTicketNumber()) {
                patientQueueADT.enqueue(t);
            }
        }
        return persisted;
    }

    // View all queued tickets from ADT (admin-facing)
    public QueueTicketInterface[] getAllQueuedTicketsFromADT() {
        Object[] arr = patientQueueADT.toArray();
        // count non-null
        int c = 0;
        for (Object o : arr) if (o != null) c++;
        QueueTicketInterface[] out = new QueueTicketInterface[c];
        int i = 0;
        for (Object o : arr) if (o != null) out[i++] = (QueueTicketInterface) o;
        return out;
    }

    // Check if patient is already in system/admin queue (ADT or system)
    public boolean isPatientInQueue(String patientID) {
        // check ADT first
        Object[] arr = patientQueueADT.toArray();
        for (Object o : arr) {
            if (o != null) {
                QueueTicketInterface t = (QueueTicketInterface) o;
                if (t.getPatientID().equals(patientID)) return true;
            }
        }
        // fallback to system manager if wired
        if (systemQueueManager != null) {
            try {
                return systemQueueManager.isPatientInQueue(patientID);
            } catch (Exception e) { /* ignore */ }
        }
        return false;
    }

    // Clear ADT queue and also clear system queue via QueueTicketManager (if desired)
    public void clearAllSystemQueueViaADT() {
        patientQueueADT.clear();
        if (systemQueueManager != null) systemQueueManager.clearAllTickets();
    }

    // Remove ticket by ticket number using ADT then sync to system queue (remove via requeue method)
    public boolean removeTicketFromADTByNumber(int ticketNumber) {
        // rebuild ADT skipping the ticket to remove
        Object[] all = patientQueueADT.toArray();
        CustomizeADT<String, QueueTicketInterface, QueueTicketInterface> remaining = new CustomizeADT<>();
        boolean removed = false;
        for (Object o : all) {
            if (o == null) continue;
            QueueTicketInterface t = (QueueTicketInterface) o;
            if (t.getTicketNumber() == ticketNumber) {
                removed = true;
            } else {
                remaining.enqueue(t);
            }
        }
        // replace ADT contents
        patientQueueADT.clear();
        Object[] rem = remaining.toArray();
        for (Object o : rem) if (o != null) patientQueueADT.enqueue((QueueTicketInterface) o);
        // persist change to system queue
        if (removed && systemQueueManager != null) {
            systemQueueManager.replaceQueueWith(remaining); // new helper to implement in QueueTicketManager (see notes)
        }
        return removed;
    }

    // Display patient queue (admin) using the ADT (shows system tickets)
    public void displayPatientQueue() {
        Object[] arr = patientQueueADT.toArray();
        if (arr == null || arr.length == 0) {
            System.out.println("No patients in queue.");
            return;
        }
        System.out.println("=== PATIENT QUEUE  ===");
        System.out.printf("| %-6s | %-10s | %-6s | %-12s |\n", "TNo", "PatientID", "Room", "ConsultationID");
        System.out.println("-------------------------------------------------------");
        for (Object o : arr) {
            if (o == null) continue;
            QueueTicketInterface t = (QueueTicketInterface) o;
            System.out.printf("| %-6d | %-10s | %-6s | %-12s |\n",
                    t.getTicketNumber(), t.getPatientID(), t.getRoomID(), t.getConsultationID());
        }
    }

    // Get patient count (map)
    @Override
    public int getPatientCount() {
        return patientADT.size();
    }

    // inside PatientManager (map)
    @Override
    public PatientInterface[] getAllPatients() {
        Object[] keys = patientADT.keys();   // get all IDs
        PatientInterface[] patients = new PatientInterface[keys.length];

        for (int i = 0; i < keys.length; i++) {
            patients[i] = patientADT.get((String) keys[i]);
        }

        return patients;
    }
    
    // =========================
    // Sorting Methods (using CustomizeADT merge sort)
    // =========================
    public void sortPatientsByName() {
        patientADT.sortMapByValue(Comparator.comparing(PatientInterface::getName, String.CASE_INSENSITIVE_ORDER));
    }

    public void sortPatientsByAge() {
        patientADT.sortMapByValue(Comparator.comparingInt(PatientInterface::getAge));
    }

    public void sortPatientsByStudentID() {
        patientADT.sortMapByValue(Comparator.comparing(PatientInterface::getStudentID));
    }

    // =========================
    // Display sorted patients
    // =========================
    public void displaySortedByName() {
        sortPatientsByName();
        displayPatients();
    }

    public void displaySortedByAge() {
        sortPatientsByAge();
        displayPatients();
    }

    public void displaySortedByStudentID() {
        sortPatientsByStudentID();
        displayPatients();
    }
}
