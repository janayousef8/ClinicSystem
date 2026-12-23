package clinic;

import java.util.ArrayList;
import java.util.List;

public class Patient {
    private String fullName;
    private String phoneNumber;
    private int age;
    private List<Appointment> visitHistory;

    public Patient(String fullName, String phoneNumber, int age) {
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.age = age;
        this.visitHistory = new ArrayList<>();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("\\d{10}");
    }

    public static boolean isValidAge(int age) {
        return age >= 1 && age <= 120;
    }

    public boolean updateProfile(String newPhone, int newAge) {
        if (!isValidPhone(newPhone) || !isValidAge(newAge)) {
            return false;
        }
        this.phoneNumber = newPhone;
        this.age = newAge;
        return true;
    }

    public void saveToDatabase() {
        DatabaseManager.addPatient(this.fullName, this.phoneNumber);
    }

    public void addVisitRecord(Appointment appointment) {
        if (appointment != null) {
            this.visitHistory.add(appointment);
        }
    }

    public List<Appointment> getPastVisits() {
        List<Appointment> past = new ArrayList<>();
        for (Appointment appt : visitHistory) {
            String status = appt.getStatus();
            if ("Completed".equalsIgnoreCase(status) || "Cancelled".equalsIgnoreCase(status)) {
                past.add(appt);
            }
        }
        return past;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public int getAge() {
        return age;
    }

    public List<Appointment> getVisitHistory() {
        return visitHistory;
    }
}

