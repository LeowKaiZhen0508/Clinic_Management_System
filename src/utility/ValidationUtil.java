package utility;

import entity_implementation.Doctor;
import java.util.regex.Pattern;

public final class ValidationUtil {

    private ValidationUtil() {
        throw new AssertionError("Cannot instantiate utility class.");
    }

    // ================= Existing Regex =================
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

    private static final String NAME_REGEX = "^[a-zA-Z\\s.'-]+$"; 
    private static final Pattern NAME_PATTERN = Pattern.compile(NAME_REGEX);

    private static final String ID_REGEX = "^[A-Za-z0-9_-]+$"; 
    private static final Pattern ID_PATTERN = Pattern.compile(ID_REGEX);

    // ================= Doctor Validation =================
    public static void validateDoctorId(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            throw new IllegalArgumentException("Doctor ID cannot be null or empty.");
        }
        
        if (!doctorId.matches("^D\\d{3}$")) {
            throw new IllegalArgumentException("Error: Doctor ID must be in DXXX format (e.g., D001, D123).");
        }
        
        if (!ID_PATTERN.matcher(doctorId).matches()) {
            throw new IllegalArgumentException("Doctor ID can only contain letters, numbers, hyphens, and underscores.");
        }
    }

    public static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Doctor name cannot be null or empty.");
        }
        if (!NAME_PATTERN.matcher(name).matches()) {
            throw new IllegalArgumentException("Doctor name can only contain letters, spaces, apostrophes, hyphens, and dots.");
        }
    }

    public static void validateAge(int age) {
        if (age < 25) {
            throw new IllegalArgumentException("Doctor age must be at least 25 years old.");
        }
        if (age > 70) {
            throw new IllegalArgumentException("Doctor age cannot exceed 70 years.");
        }
    }

    public static void validateGender(String gender) {
        if (gender == null || gender.isBlank()){
            throw new IllegalArgumentException("Gender cannot be null or empty.");
        }
        
        String lowerGender = gender.toLowerCase().trim();
        if (!lowerGender.equals("female") && !lowerGender.equals("male")){
            throw new IllegalArgumentException("Doctor gender must be 'female' or 'male'.");
        }
    }

    public static void validateSpecialization(String specialization) {
        if (specialization == null || specialization.isBlank()) {
            throw new IllegalArgumentException("Doctor specialization cannot be null or empty.");
        }
        
        boolean isValid = specialization.equalsIgnoreCase("Neurologist") ||
                         specialization.equalsIgnoreCase("Cardiologist") ||
                         specialization.equalsIgnoreCase("Pediatrician") ||
                         specialization.equalsIgnoreCase("Orthopedic") ||
                         specialization.equalsIgnoreCase("Dermatologist") ||
                         specialization.equalsIgnoreCase("Psychiatrist") ||
                         specialization.equalsIgnoreCase("Surgeon") ||
                         specialization.equalsIgnoreCase("Gynecologist") ||
                         specialization.equalsIgnoreCase("Ophthalmologist") ||
                         specialization.equalsIgnoreCase("ENT Specialist") ||
                         specialization.equalsIgnoreCase("Dentist") ||
                         specialization.equalsIgnoreCase("Radiologist") ||
                         specialization.equalsIgnoreCase("Anesthesiologist") ||
                         specialization.equalsIgnoreCase("Oncologist") ||
                         specialization.equalsIgnoreCase("Urologist") ||
                         specialization.equalsIgnoreCase("Endocrinologist") ||
                         specialization.equalsIgnoreCase("Gastroenterologist") ||
                         specialization.equalsIgnoreCase("Pulmonologist") ||
                         specialization.equalsIgnoreCase("Nephrologist") ||
                         specialization.equalsIgnoreCase("Rheumatologist");
        
        if (!isValid) {
            throw new IllegalArgumentException("Invalid specialization."); 
        }
    }

    public static void displayAvailableSpecializations() {
        System.out.println("\n=== AVAILABLE SPECIALIZATIONS ===");
        System.out.println("1. Neurologist          2. Cardiologist");
        System.out.println("3. Pediatrician         4. Orthopedic");
        System.out.println("5. Dermatologist        6. Psychiatrist");
        System.out.println("7. Surgeon              8. Gynecologist");
        System.out.println("9. Ophthalmologist      10. ENT Specialist");
        System.out.println("11. Dentist             12. Radiologist");
        System.out.println("13. Anesthesiologist    14. Oncologist");
        System.out.println("15. Urologist           16. Endocrinologist");
        System.out.println("17. Gastroenterologist  18. Pulmonologist");
        System.out.println("19. Nephrologist        20. Rheumatologist");
        System.out.println();
    }

    public static void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or empty.");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Email must be a valid email address (e.g., example@gmail.com).");
        }
    }

    public static void validatePhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be null or empty.");
        }
        
        String cleanPhone = phoneNumber.replaceAll("[\\s\\-()]", "");
        
        if (!cleanPhone.matches("^[0-9]+$")) {
            throw new IllegalArgumentException("Phone number must contain only digits.");
        }
        
        if (cleanPhone.length() < 10 || cleanPhone.length() > 11) {
            throw new IllegalArgumentException("Phone number must be 10 or 11 digits long.");
        }
        
        if (!cleanPhone.startsWith("01")) {
            throw new IllegalArgumentException("Phone number must start with '01' for Malaysian mobile numbers.");
        }
        
        if (cleanPhone.length() >= 3) {
            String firstThreeDigits = cleanPhone.substring(0, 3);
            try {
                int prefix = Integer.parseInt(firstThreeDigits);
                if (prefix < 10 || prefix > 19) {
                    throw new IllegalArgumentException("Phone number must start with 010-019. Invalid prefix: " + firstThreeDigits);
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid phone number format.");
            }
        }
    }

    public static void validateDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor object cannot be null.");
        }
        validateDoctorId(doctor.getDoctorID());
        validateName(doctor.getFullName());
        validateAge(doctor.getAge());
        validateGender(doctor.getGender());
        validateSpecialization(doctor.getSpecialization());
        validateEmail(doctor.getEmail());
        validatePhoneNumber(doctor.getPhoneNumber());
    }

    // ================= Medicine Validation =================
    public static void validateMedicineName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Medicine name cannot be empty.");
        }
        if (name.length() > 50) {
            throw new IllegalArgumentException("Medicine name cannot exceed 50 characters.");
        }
    }

    public static void validateMedicineDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Medicine description cannot be empty.");
        }
        if (description.length() > 200) {
            throw new IllegalArgumentException("Medicine description cannot exceed 200 characters.");
        }
    }

    public static void validateMedicinePrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Medicine price must be greater than 0.");
        }
        if (price > 10000) {
            throw new IllegalArgumentException("Medicine price cannot exceed RM10,000.");
        }
    }

    public static void validateMedicineStock(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        if (quantity > 10000) {
            throw new IllegalArgumentException("Stock quantity cannot exceed 10,000 units.");
        }
    }

    public static void validateReorderLevel(int reorderLevel) {
        if (reorderLevel < 0) {
            throw new IllegalArgumentException("Reorder level cannot be negative.");
        }
    }

    public static void validateMedicineCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Medicine category cannot be empty.");
        }
        String[] validCategories = {"Antibiotic", "Painkiller", "Vitamin", "Antihistamine", "Antidepressant", "Blood Pressure", "Diabetes", "Other"};
        boolean isValid = false;
        for (String validCat : validCategories) {
            if (validCat.equalsIgnoreCase(category)) {
                isValid = true;
                break;
            }
        }
        if (!isValid) {
            throw new IllegalArgumentException("Invalid category. Valid categories: " +  String.join(", ", validCategories));
        }
    }

    // ================= Patient Validation =================
    private static final String PATIENT_EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(gmail\\.com|yahoo\\.com|student\\.tarc\\.edu\\.my)$";
    private static final Pattern PATIENT_EMAIL_PATTERN = Pattern.compile(PATIENT_EMAIL_REGEX);

    public static void validatePatientName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Patient name cannot be empty.");
        }
        if (!NAME_PATTERN.matcher(name).matches()) {
            throw new IllegalArgumentException("Patient name can only contain letters, spaces, apostrophes, hyphens, and dots.");
        }
    }

    public static void validatePatientAge(int age) {
        if (age < 15 || age > 50) {
            throw new IllegalArgumentException("Patient age must be between 15 and 50.");
        }
    }

    public static void validatePatientEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Patient email cannot be empty.");
        }
        if (!PATIENT_EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Email must end with @gmail.com, @yahoo.com, or @student.tarc.edu.my.");
        }
    }
    
    
    // Delegate to the same rules used when a doctor is first created (validateName/
    // validateAge/validateEmail), so editing a profile can never reject data that
    // was accepted at creation time (e.g. names with apostrophes/hyphens, or a
    // non-Gmail/Yahoo email).
    public static void validateDoctorName(String name) {
        validateName(name);
    }

    public static void validateDoctorAge(int age) {
        validateAge(age);
    }

    public static void validateDoctorEmail(String email) {
        validateEmail(email);
    }
}
