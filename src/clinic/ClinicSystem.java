package clinic;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ClinicSystem {
    private Session session;
    private List<Patient> patients;
    private List<Doctor> doctors;
    private List<Appointment> appointments;
    private int idCounter;

    public ClinicSystem() {
        this.session = new Session();
        this.patients = new ArrayList<>();
        this.doctors = new ArrayList<>();
        this.appointments = new ArrayList<>();
        this.idCounter = 1;
        DatabaseManager.initializeDatabase();
    }

    public boolean login(String email, String password) {
        return session.login(email, password);
    }

    public void logout() {
        session.logout();
    }

    public boolean isLoggedIn() {
        return session.isLoggedIn();
    }

    public String registerPatient(String fullName, String phoneNumber, int age) {
        if (!Patient.isValidPhone(phoneNumber)) {
            return "Invalid phone number";
        }
        if (!Patient.isValidAge(age)) {
            return "Age must be between 1 and 120";
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            return "Invalid patient name";
        }
        Patient newPatient = new Patient(fullName.trim(), phoneNumber, age);
        patients.add(newPatient);
        newPatient.saveToDatabase();
        return "Patient registered successfully";
    }

    public List<Patient> searchPatient(String query) {
        List<Patient> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return results;
        }
        String q = query.trim().toLowerCase();
        for (Patient p : patients) {
            boolean nameMatch = p.getFullName() != null && p.getFullName().toLowerCase().contains(q);
            boolean phoneMatch = p.getPhoneNumber() != null && p.getPhoneNumber().contains(q);
            if (nameMatch || phoneMatch) {
                results.add(p);
            }
        }
        return results;
    }

    public String updatePatientProfile(Patient patient, String newPhone, int newAge) {
        if (patient == null) {
            return "Patient not found";
        }
        if (!Patient.isValidPhone(newPhone)) {
            return "Invalid phone number";
        }
        if (!Patient.isValidAge(newAge)) {
            return "Age must be between 1 and 120";
        }
        patient.updateProfile(newPhone, newAge);
        return "Patient profile updated successfully";
    }

    public String addDoctor(String name, String specialty, double consultationFee) {
        if (!Doctor.isValidFee(consultationFee)) {
            return "Consultation fee must be greater than 0";
        }
        if (name == null || name.trim().isEmpty() || specialty == null || specialty.trim().isEmpty()) {
            return "Invalid doctor details";
        }
        Doctor newDoctor = new Doctor(name.trim(), specialty.trim(), consultationFee);
        doctors.add(newDoctor);
        newDoctor.saveToDatabase();
        return "Doctor added successfully";
    }

    public boolean setDoctorWorkingHours(Doctor doctor, LocalTime start, LocalTime end) {
        if (doctor == null) {
            return false;
        }
        return doctor.setWorkingHours(start, end);
    }

    private boolean isSlotBooked(Doctor doctor, LocalDate date, LocalTime time) {
        for (Appointment appt : appointments) {
            boolean sameDoctor = appt.getDoctor().equals(doctor);
            boolean sameDate = appt.getDate().equals(date);
            boolean sameTime = appt.getTime().equals(time);
            boolean active = !"Cancelled".equalsIgnoreCase(appt.getStatus());
            if (sameDoctor && sameDate && sameTime && active) {
                return true;
            }
        }
        return false;
    }

    public String bookAppointment(Patient patient, Doctor doctor, LocalDate date, LocalTime time) {
        if (patient == null || doctor == null || date == null || time == null) {
            return "Missing booking details";
        }
        if (date.isBefore(LocalDate.now())) {
            return "Cannot book an appointment in the past";
        }
        if (!doctor.isWithinWorkingHours(time)) {
            return "Outside doctor working hours";
        }
        if (isSlotBooked(doctor, date, time)) {
            return "This time slot is already booked";
        }
        String id = "APT-" + (idCounter++);
        Appointment appt = new Appointment(id, patient, doctor, date, time);
        appointments.add(appt);
        patient.addVisitRecord(appt);
        return "Confirmed";
    }

    public String rescheduleAppointment(Appointment appointment, LocalDate newDate, LocalTime newTime) {
        if (appointment == null || !"Confirmed".equalsIgnoreCase(appointment.getStatus())) {
            return "Appointment cannot be rescheduled";
        }
        if (newDate.isBefore(LocalDate.now())) {
            return "Cannot book an appointment in the past";
        }
        if (isSlotBooked(appointment.getDoctor(), newDate, newTime)) {
            return "This time slot is already booked";
        }
        appointment.setDate(newDate);
        appointment.setTime(newTime);
        return "Appointment updated successfully";
    }

    public String cancelAppointment(Appointment appointment) {
        if (appointment == null) {
            return "Appointment not found";
        }
        appointment.setStatus("Cancelled");
        return "Cancelled";
    }

    public List<Appointment> getDailySchedule(Doctor doctor, LocalDate date) {
        List<Appointment> daily = new ArrayList<>();
        if (doctor == null || date == null) {
            return daily;
        }
        for (Appointment appt : appointments) {
            if (appt.getDoctor().equals(doctor) && appt.getDate().equals(date)) {
                daily.add(appt);
            }
        }
        daily.sort(Comparator.comparing(Appointment::getTime));
        return daily;
    }

    public String checkInPatient(Appointment appointment) {
        if (appointment == null || !"Confirmed".equalsIgnoreCase(appointment.getStatus())) {
            return "Cannot check in";
        }
        appointment.setStatus("Arrived");
        return "Arrived";
    }

    public String completeAppointmentAndAddNotes(Appointment appointment, String notes) {
        if (appointment == null) {
            return "Appointment not found";
        }
        boolean done = appointment.completeAppointment(notes);
        return done ? "Completed" : "Patient must arrive first";
    }

    public double calculateConsultationFee(Appointment appointment, double discountPercent) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found");
        }
        if (!"Completed".equalsIgnoreCase(appointment.getStatus())) {
            throw new IllegalStateException("Appointment must be completed");
        }
        return appointment.calculateFinalFee(discountPercent);
    }

    public List<Appointment> viewPatientHistory(Patient patient) {
        if (patient == null) {
            return new ArrayList<>();
        }
        return patient.getPastVisits();
    }

    public List<Patient> getPatients() {
        return patients;
    }

    public List<Doctor> getDoctors() {
        return doctors;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }
}
