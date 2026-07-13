package entity_interface;

public interface PatientInterface {
    String getStudentID();
    void setStudentID(String studentID);

    String getName();
    void setName(String name);

    int getAge();
    void setAge(int age);

    String getGender();
    void setGender(String gender);

    // Add these for email
    String getEmail();
    void setEmail(String email);
}
