package entity_implementation;

import entity_interface.DoctorInterface;

public class Doctor implements DoctorInterface {
    private String doctorID;
    private String firstName;
    private String lastName;
    private String specialization;
    private String email;
    private String phoneNumber;
    private String status; // Active, Inactive
    private int age;
    private String gender; // Male, Female, Other

    public Doctor(String doctorID, String firstName, String lastName,
                  String specialization, String email, String phoneNumber,
                  String status, int age, String gender) {
        this.doctorID = doctorID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.specialization = specialization;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.status = status;
        this.age = age;
        this.gender = gender;
    }

    @Override
    public String getDoctorID() { return doctorID; }
    @Override
    public void setDoctorID(String doctorID) { this.doctorID = doctorID; }

    @Override
    public String getFirstName() { return firstName; }
    @Override
    public void setFirstName(String firstName) { this.firstName = firstName; }

    @Override
    public String getLastName() { return lastName; }
    @Override
    public void setLastName(String lastName) { this.lastName = lastName; }

    @Override
    public String getSpecialization() { return specialization; }
    @Override
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    @Override
    public String getEmail() { return email; }
    @Override
    public void setEmail(String email) { this.email = email; }

    @Override
    public String getPhoneNumber() { return phoneNumber; }
    @Override
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    @Override
    public String getStatus() { return status; }
    @Override
    public void setStatus(String status) { this.status = status; }

    @Override
    public int getAge() { return age; }
    @Override
    public void setAge(int age) { this.age = age; }

    @Override
    public String getGender() { return gender; }
    @Override
    public void setGender(String gender) { this.gender = gender; }
    
    @Override
    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return "Doctor{" +
                "ID='" + doctorID + '\'' +
                ", Name='" + getFullName() + '\'' +
                ", Specialization='" + specialization + '\'' +
                ", Email='" + email + '\'' +
                ", Phone='" + phoneNumber + '\'' +
                ", Status='" + status + '\'' +
                ", Age=" + age +
                ", Gender='" + gender + '\'' +
                '}';
    }
}
