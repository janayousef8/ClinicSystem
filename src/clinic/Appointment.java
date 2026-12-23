package clinic;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private String appointmentId;
    private Patient patient;
    private Doctor doctor;
    private LocalDate date;
    private LocalTime time;
    private String status;
    private String notes;

    public Appointment(String appointmentId, Patient patient, Doctor doctor, LocalDate date, LocalTime time) {
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.date = date;
        this.time = time;
        this.status = "Confirmed";
        this.notes = "";
    }

    public static boolean isValidDiscount(double discountPercent) {
        return discountPercent >= 0 && discountPercent <= 50;
    }

    public boolean completeAppointment(String consultationNotes) {
        if (!"Arrived".equalsIgnoreCase(this.status)) {
            return false;
        }
        this.status = "Completed";
        this.notes = consultationNotes != null ? consultationNotes : "";
        if (this.patient != null && !this.patient.getVisitHistory().contains(this)) {
            this.patient.addVisitRecord(this);
        }
        return true;
    }

    public double calculateFinalFee(double discountPercent) {
        if (!isValidDiscount(discountPercent)) {
            throw new IllegalArgumentException("Invalid discount percentage");
        }
        double baseFee = doctor != null ? doctor.getConsultationFee() : 0.0;
        return baseFee - (baseFee * (discountPercent / 100.0));
    }

    public void saveToDatabase(int patientId, int doctorId, int sessionId) {
        DatabaseManager.addAppointment(patientId, doctorId, sessionId, this.status);
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }
}
