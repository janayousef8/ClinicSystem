package src.clinic;

public class Patient {
    private String fullName;
    private String phoneNumber;
    private int age;

    public Patient(String fullName, String phoneNumber, int age) {
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.age = age;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public int getAge() {
        return age;
    }
}