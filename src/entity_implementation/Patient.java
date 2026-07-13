package entity_implementation;

import entity_interface.PatientInterface;

public class Patient implements PatientInterface {
    private String studentID;
    private String name;
    private int age;
    private String gender;
    private String email;  

    public Patient(String studentID) {
        this.studentID = studentID;
        this.name = "";
        this.age = 0;
        this.gender = "";
        this.email = "";
    }

    public Patient(String studentID, String name) {
        this.studentID = studentID;
        this.name = name;
        this.age = 0;
        this.gender = "";
        this.email = "";
    }

    public Patient(String studentID, String name, int age, String gender, String email) {
        this.studentID = studentID;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.email = email;
    }

    @Override
    public String getStudentID() {
        return studentID;
    }

    @Override
    public void setStudentID(String studentID) {
        this.studentID = studentID;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public int getAge() {
        return age;
    }

    @Override
    public void setAge(int age) {
        this.age = age;
    }

    @Override
    public String getGender() {
        return gender;
    }

    @Override
    public void setGender(String gender) {
        this.gender = gender;
    }

    // New email getter and setter
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return "StudentID: " + studentID + 
               ", Name: " + name + 
               ", Age: " + age + 
               ", Gender: " + gender + 
               ", Email: " + (email.isEmpty() ? "N/A" : email);
    }
}
