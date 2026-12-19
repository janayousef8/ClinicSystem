package src.clinic;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private String patientPhone;
    private String doctorName;
    private LocalDate date;
    private LocalTime timeSlot;
    private String status;

    public Appointment(String patientPhone, String doctorName, LocalDate date, LocalTime timeSlot, String status) {
        this.patientPhone = patientPhone;
        this.doctorName = doctorName;
        this.date = date;
        this.timeSlot = timeSlot;
        this.status = status;
    }

    public String getPatientPhone() { return patientPhone; }
    public String getDoctorName() { return doctorName; }
    public LocalDate getDate() { return date; }
    public LocalTime getTimeSlot() { return timeSlot; }
    public String getStatus() { return status; }
}