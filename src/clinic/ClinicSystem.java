package src.clinic;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClinicSystem {
    private Map<String, String> users = new HashMap<>();
    private Map<String, Patient> patients = new HashMap<>();
    private List<Appointment> appointments = new ArrayList<>();
    private String loggedInUser = null;

    public ClinicSystem() {
        // مستخدم افتراضي لتجربة تسجيل الدخول
        users.put("admin", "1234");
    }

    // 1. تسجيل الدخول
    public boolean login(String username, String password) {
        if (username != null && password != null && password.equals(users.get(username))) {
            loggedInUser = username;
            return true;
        }
        return false;
    }

    public boolean isLoggedIn() {
        return loggedInUser != null;
    }

    public void logout() {
        loggedInUser = null;
    }

    // 2. تسجيل مريض جديد
    public boolean registerPatient(String fullName, String phoneNumber, int age) {
        if (!isLoggedIn()) {
            return false;
        }
        if (fullName == null || fullName.isBlank() || phoneNumber == null || phoneNumber.isBlank() || age <= 0) {
            return false;
        }
        if (patients.containsKey(phoneNumber)) {
            return false;
        }
        patients.put(phoneNumber, new Patient(fullName, phoneNumber, age));
        return true;
    }

    public Patient getPatient(String phoneNumber) {
        return patients.get(phoneNumber);
    }

    // 3. حجز موعد + 4. التحقق من صحة التاريخ + 5. منع الحجز المزدوج
    public boolean bookAppointment(String patientPhone, String doctorName, LocalDate date, LocalTime timeSlot) {
        if (!isLoggedIn()) {
            return false;
        }
        if (!patients.containsKey(patientPhone)) {
            return false;
        }
        if (doctorName == null || doctorName.isBlank() || date == null || timeSlot == null) {
            return false;
        }
        // التحقق من أن التاريخ ليس في الماضي
        if (date.isBefore(LocalDate.now())) {
            return false;
        }
        // منع الحجز المزدوج لنفس الطبيب في نفس التاريخ والوقت
        for (Appointment app : appointments) {
            if (app.getDoctorName().equalsIgnoreCase(doctorName)
                    && app.getDate().equals(date)
                    && app.getTimeSlot().equals(timeSlot)
                    && !"CANCELLED".equalsIgnoreCase(app.getStatus())) {
                return false;
            }
        }
        appointments.add(new Appointment(patientPhone, doctorName, date, timeSlot, "BOOKED"));
        return true;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }
}