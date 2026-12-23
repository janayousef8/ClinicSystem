package test.clinic;

import clinic.Appointment;
import clinic.ClinicSystem;
import clinic.Doctor;
import clinic.Patient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClinicSystemTest {

    private ClinicSystem system;
    private Patient patient;
    private Doctor doctor;

    @BeforeEach
    void setUp() {
        system = new ClinicSystem();
        patient = new Patient("Sara Ali", "0791234567", 25);
        doctor = new Doctor("Dr. Rami", "Dermatology", 100.0);
        doctor.setWorkingHours(LocalTime.of(9, 0), LocalTime.of(17, 0));
    }

    // WB-40: Constructor & Auth (login, logout, isLoggedIn)
    @Test
    void wb40_constructorAndAuthLifecycle() {
        assertFalse(system.isLoggedIn());
       assertTrue(system.login("admin@clinic.com", "Admin@123"));
       assertTrue(system.isLoggedIn());
        system.logout();
        assertFalse(system.isLoggedIn());
    }

    // WB-41: registerPatient - invalid phone
    @Test
    void wb41_registerPatientInvalidPhone() {
        String res = system.registerPatient("Sara", "123", 25);
        assertEquals("Invalid phone number", res);
        assertTrue(system.getPatients().isEmpty());
    }

    // WB-42: registerPatient - invalid age
    @Test
    void wb42_registerPatientInvalidAge() {
        String res = system.registerPatient("Sara", "0791234567", 0);
        assertEquals("Age must be between 1 and 120", res);
        assertTrue(system.getPatients().isEmpty());
    }

    // WB-43: registerPatient - blank/invalid name
    @Test
    void wb43_registerPatientBlankName() {
        String res = system.registerPatient("   ", "0791234567", 25);
        assertEquals("Invalid patient name", res);
        assertTrue(system.getPatients().isEmpty());
    }

    // WB-44: registerPatient - valid inputs
    @Test
    void wb44_registerPatientValid() {
        String res = system.registerPatient("Sara Ali", "0791234567", 25);
        assertEquals("Patient registered successfully", res);
        assertEquals(1, system.getPatients().size());
    }

    // WB-45: searchPatient - null or blank query
    @Test
    void wb45_searchPatientNullOrBlank() {
        system.registerPatient("Sara Ali", "0791234567", 25);
        assertTrue(system.searchPatient(null).isEmpty());
        assertTrue(system.searchPatient("   ").isEmpty());
    }

    // WB-46: searchPatient - matching name or phone
    @Test
    void wb46_searchPatientMatch() {
        system.registerPatient("Sara Ali", "0791234567", 25);
        List<Patient> byName = system.searchPatient("sara");
        assertEquals(1, byName.size());
        List<Patient> byPhone = system.searchPatient("0791234567");
        assertEquals(1, byPhone.size());
    }

    // WB-47: searchPatient - no match
    @Test
    void wb47_searchPatientNoMatch() {
        system.registerPatient("Sara Ali", "0791234567", 25);
        assertTrue(system.searchPatient("xyz").isEmpty());
    }

    // WB-48: updatePatientProfile - null patient
    @Test
    void wb48_updatePatientProfileNullPatient() {
        String res = system.updatePatientProfile(null, "0791234567", 25);
        assertEquals("Patient not found", res);
    }

    // WB-49: updatePatientProfile - invalid phone
    @Test
    void wb49_updatePatientProfileInvalidPhone() {
        String res = system.updatePatientProfile(patient, "abc", 25);
        assertEquals("Invalid phone number", res);
    }

    // WB-50: updatePatientProfile - invalid age
    @Test
    void wb50_updatePatientProfileInvalidAge() {
        String res = system.updatePatientProfile(patient, "0791234567", 150);
        assertEquals("Age must be between 1 and 120", res);
    }

    // WB-51: updatePatientProfile - valid update
    @Test
    void wb51_updatePatientProfileValid() {
        String res = system.updatePatientProfile(patient, "0781112233", 30);
        assertEquals("Patient profile updated successfully", res);
        assertEquals("0781112233", patient.getPhoneNumber());
        assertEquals(30, patient.getAge());
    }

    // WB-52: addDoctor - invalid consultation fee
    @Test
    void wb52_addDoctorInvalidFee() {
        String res = system.addDoctor("Dr. Ali", "ENT", 0);
        assertEquals("Consultation fee must be greater than 0", res);
    }

    // WB-53: addDoctor - blank name or specialty
    @Test
    void wb53_addDoctorInvalidDetails() {
        String res = system.addDoctor("", "ENT", 30);
        assertEquals("Invalid doctor details", res);
    }

    // WB-54: addDoctor - valid doctor
    @Test
    void wb54_addDoctorValid() {
        String res = system.addDoctor("Dr. Rami", "Dermatology", 25);
        assertEquals("Doctor added successfully", res);
        assertEquals(1, system.getDoctors().size());
    }

    // WB-55: setDoctorWorkingHours - null doctor
    @Test
    void wb55_setDoctorWorkingHoursNullDoctor() {
        assertFalse(system.setDoctorWorkingHours(null, LocalTime.of(9, 0), LocalTime.of(17, 0)));
    }

    // WB-56: setDoctorWorkingHours - valid doctor
    @Test
    void wb56_setDoctorWorkingHoursValidDoctor() {
        assertTrue(system.setDoctorWorkingHours(doctor, LocalTime.of(9, 0), LocalTime.of(17, 0)));
    }

    // WB-57: bookAppointment - null parameter
    @Test
    void wb57_bookAppointmentNullParam() {
        String res = system.bookAppointment(null, doctor, LocalDate.now().plusDays(1), LocalTime.of(10, 0));
        assertEquals("Missing booking details", res);
    }

    // WB-58: bookAppointment - past date
    @Test
    void wb58_bookAppointmentPastDate() {
        String res = system.bookAppointment(patient, doctor, LocalDate.now().minusDays(1), LocalTime.of(10, 0));
        assertEquals("Cannot book an appointment in the past", res);
    }

    // WB-59: bookAppointment - outside working hours
    @Test
    void wb59_bookAppointmentOutsideWorkingHours() {
        String res = system.bookAppointment(patient, doctor, LocalDate.now().plusDays(1), LocalTime.of(20, 0));
        assertEquals("Outside doctor working hours", res);
    }

    // WB-60: bookAppointment & isSlotBooked - slot already booked
    @Test
    void wb60_bookAppointmentSlotAlreadyBooked() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalTime slot = LocalTime.of(10, 0);
        assertEquals("Confirmed", system.bookAppointment(patient, doctor, tomorrow, slot));
        String second = system.bookAppointment(patient, doctor, tomorrow, slot);
        assertEquals("This time slot is already booked", second);
    }

    // WB-61: bookAppointment & isSlotBooked - slot free or previous cancelled
    @Test
    void wb61_bookAppointmentValidAndAfterCancel() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalTime slot = LocalTime.of(10, 30);
        assertEquals("Confirmed", system.bookAppointment(patient, doctor, tomorrow, slot));
        Appointment first = system.getAppointments().get(0);
        system.cancelAppointment(first);

        String rebooked = system.bookAppointment(patient, doctor, tomorrow, slot);
       assertEquals("Confirmed", rebooked);
        assertEquals(2, system.getAppointments().size());
        assertEquals(1, patient.getPastVisits().size());
    }
    

    // WB-62: rescheduleAppointment - null or not Confirmed
    @Test
    void wb62_rescheduleAppointmentNullOrCancelled() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        assertEquals("Appointment cannot be rescheduled",
                system.rescheduleAppointment(null, tomorrow, LocalTime.of(11, 0)));

        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));
        Appointment cancelled = system.getAppointments().get(0);
        system.cancelAppointment(cancelled);
        assertEquals("Appointment cannot be rescheduled",
                system.rescheduleAppointment(cancelled, tomorrow, LocalTime.of(11, 0)));
    }

    // WB-63: rescheduleAppointment - past date
    @Test
    void wb63_rescheduleAppointmentPastDate() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));
        Appointment appt = system.getAppointments().get(0);

        String res = system.rescheduleAppointment(appt, LocalDate.now().minusDays(1), LocalTime.of(11, 0));
        assertEquals("Cannot book an appointment in the past", res);
    }

    // WB-64: rescheduleAppointment - slot already booked
    @Test
    void wb64_rescheduleAppointmentSlotAlreadyBooked() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(11, 0));
        Appointment appt1 = system.getAppointments().get(0);

        String res = system.rescheduleAppointment(appt1, tomorrow, LocalTime.of(11, 0));
        assertEquals("This time slot is already booked", res);
    }

    // WB-65: rescheduleAppointment - valid update
    @Test
    void wb65_rescheduleAppointmentValid() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));
        Appointment appt = system.getAppointments().get(0);

        String res = system.rescheduleAppointment(appt, tomorrow, LocalTime.of(14, 0));
        assertEquals("Appointment updated successfully", res);
        assertEquals(LocalTime.of(14, 0), appt.getTime());
    }

    // WB-66: cancelAppointment - null appointment
    @Test
    void wb66_cancelAppointmentNull() {
        assertEquals("Appointment not found", system.cancelAppointment(null));
    }

    // WB-67: cancelAppointment - valid appointment
    @Test
    void wb67_cancelAppointmentValid() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));
        Appointment appt = system.getAppointments().get(0);

        assertEquals("Cancelled", system.cancelAppointment(appt));
        assertEquals("Cancelled", appt.getStatus());
    }

    // WB-68: getDailySchedule - null doctor or date
    @Test
    void wb68_getDailyScheduleNullParams() {
        assertTrue(system.getDailySchedule(null, LocalDate.now()).isEmpty());
        assertTrue(system.getDailySchedule(doctor, null).isEmpty());
    }

    // WB-69: getDailySchedule - matching doctor & date (sorted by time)
    @Test
    void wb69_getDailyScheduleSortedMatches() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(14, 0));
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));

        List<Appointment> daily = system.getDailySchedule(doctor, tomorrow);
        assertEquals(2, daily.size());
        assertEquals(LocalTime.of(10, 0), daily.get(0).getTime());
        assertEquals(LocalTime.of(14, 0), daily.get(1).getTime());
    }

    // WB-70: getDailySchedule - no match
    @Test
    void wb70_getDailyScheduleNoMatch() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));

        List<Appointment> daily = system.getDailySchedule(doctor, tomorrow.plusDays(7));
        assertTrue(daily.isEmpty());
    }

    // WB-71: checkInPatient - null or not Confirmed
    @Test
    void wb71_checkInPatientNullOrCancelled() {
        assertEquals("Cannot check in", system.checkInPatient(null));

        LocalDate tomorrow = LocalDate.now().plusDays(1);
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));
        Appointment cancelled = system.getAppointments().get(0);
        system.cancelAppointment(cancelled);
        assertEquals("Cannot check in", system.checkInPatient(cancelled));
    }

    // WB-72: checkInPatient - valid Confirmed appointment
    @Test
    void wb72_checkInPatientValid() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));
        Appointment appt = system.getAppointments().get(0);

        assertEquals("Arrived", system.checkInPatient(appt));
        assertEquals("Arrived", appt.getStatus());
    }

    // WB-73: completeAppointmentAndAddNotes - null appointment
    @Test
    void wb73_completeAppointmentAndAddNotesNull() {
        assertEquals("Appointment not found", system.completeAppointmentAndAddNotes(null, "notes"));
    }

    // WB-74: completeAppointmentAndAddNotes - not arrived yet
    @Test
    void wb74_completeAppointmentAndAddNotesNotArrived() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));
        Appointment appt = system.getAppointments().get(0);

        assertEquals("Patient must arrive first", system.completeAppointmentAndAddNotes(appt, "notes"));
    }

    // WB-75: completeAppointmentAndAddNotes - arrived
    @Test
    void wb75_completeAppointmentAndAddNotesArrived() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));
        Appointment appt = system.getAppointments().get(0);
        system.checkInPatient(appt);

        assertEquals("Completed", system.completeAppointmentAndAddNotes(appt, "Good"));
        assertEquals("Completed", appt.getStatus());
    }

    // WB-76: calculateConsultationFee - null appointment
    @Test
    void wb76_calculateConsultationFeeNull() {
        assertThrows(IllegalArgumentException.class, () -> system.calculateConsultationFee(null, 10));
    }

    // WB-77: calculateConsultationFee - not Completed
    @Test
    void wb77_calculateConsultationFeeNotCompleted() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));
        Appointment appt = system.getAppointments().get(0);

        assertThrows(IllegalStateException.class, () -> system.calculateConsultationFee(appt, 10));
    }

    // WB-78: calculateConsultationFee - Completed appointment
    @Test
    void wb78_calculateConsultationFeeCompleted() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));
        Appointment appt = system.getAppointments().get(0);
        system.checkInPatient(appt);
        system.completeAppointmentAndAddNotes(appt, "Good");

        assertEquals(90.0, system.calculateConsultationFee(appt, 10), 0.001);
    }

    // WB-79: viewPatientHistory - null patient
    @Test
    void wb79_viewPatientHistoryNull() {
        assertTrue(system.viewPatientHistory(null).isEmpty());
    }

   // WB-80: viewPatientHistory - valid patient
    @Test
    void wb80_viewPatientHistoryValid() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        system.bookAppointment(patient, doctor, tomorrow, LocalTime.of(10, 0));
        Appointment appt = system.getAppointments().get(0);
        system.checkInPatient(appt);
        system.completeAppointmentAndAddNotes(appt, "Done");

        assertEquals(1, system.viewPatientHistory(patient).size());
    }


    // WB-81: Getters
    @Test
    void wb81_gettersReturnLists() {
        assertNotNull(system.getPatients());
        assertNotNull(system.getDoctors());
        assertNotNull(system.getAppointments());
    }
}
