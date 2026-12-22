package test.clinic;

import clinic.Appointment;
import clinic.Doctor;
import clinic.Patient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

class AppointmentTest {

    private Patient patient;
    private Doctor doctor;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        patient = new Patient("Sara Ali", "0791234567", 25);
        doctor = new Doctor("Dr. Rami", "Dermatology", 100.0);
        appointment = new Appointment(
                "APT-1",
                patient,
                doctor,
                LocalDate.now().plusDays(1),
                LocalTime.of(10, 0)
        );
    }

    // WB-30: Appointment Constructor
    @Test
    void wb30_constructorInitializesFields() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalTime tenAm = LocalTime.of(10, 0);
        Appointment appt = new Appointment("APT-1", patient, doctor, tomorrow, tenAm);

        assertEquals("APT-1", appt.getAppointmentId());
        assertEquals(patient, appt.getPatient());
        assertEquals(doctor, appt.getDoctor());
        assertEquals(tomorrow, appt.getDate());
        assertEquals(tenAm, appt.getTime());
        assertEquals("Confirmed", appt.getStatus());
        assertEquals("", appt.getNotes());
    }

    // WB-31: isValidDiscount -> True (ضمن 0..50)
    @Test
    void wb31_isValidDiscountTrue() {
        assertTrue(Appointment.isValidDiscount(20));
    }

    // WB-32: isValidDiscount -> False (أقل من 0 أو أكبر من 50)
    @Test
    void wb32_isValidDiscountFalse() {
        assertFalse(Appointment.isValidDiscount(-5));
        assertFalse(Appointment.isValidDiscount(60));
    }

    // WB-33: completeAppointment -> الحالة ليست "Arrived" (مثلاً "Confirmed")
    @Test
    void wb33_completeAppointmentWhenNotArrivedReturnsFalse() {
        appointment.setStatus("Confirmed");

        boolean result = appointment.completeAppointment("OK");

        assertFalse(result);
        assertEquals("Confirmed", appointment.getStatus());
        assertEquals("", appointment.getNotes());
    }

    // WB-34: completeAppointment -> "Arrived"، notes نصية، تُضاف إلى visitHistory
    @Test
    void wb34_completeAppointmentArrivedWithNotesAddsToHistory() {
        appointment.setStatus("Arrived");

        boolean result = appointment.completeAppointment("Rest");

        assertTrue(result);
        assertEquals("Completed", appointment.getStatus());
        assertEquals("Rest", appointment.getNotes());
        assertEquals(1, patient.getVisitHistory().size());
        assertTrue(patient.getVisitHistory().contains(appointment));
    }

    // WB-35: completeAppointment -> "Arrived"، notes = null، والموعد مضاف مسبقاً (بدون تكرار)
    @Test
    void wb35_completeAppointmentNullNotesNoDuplicateInHistory() {
        appointment.setStatus("Arrived");
        patient.addVisitRecord(appointment);

        boolean result = appointment.completeAppointment(null);

        assertTrue(result);
        assertEquals("Completed", appointment.getStatus());
        assertEquals("", appointment.getNotes());
        assertEquals(1, patient.getVisitHistory().size());
    }

    // WB-36: calculateFinalFee -> خصم غير صالح يرمي IllegalArgumentException
    @Test
    void wb36_calculateFinalFeeInvalidDiscountThrowsException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> appointment.calculateFinalFee(55)
        );
        assertEquals("Invalid discount percentage", ex.getMessage());
    }

    // WB-37: calculateFinalFee -> خصم صالح مع doctor موجود (fee = 100, discount = 20 -> 80.0)
    @Test
    void wb37_calculateFinalFeeValidDiscountWithDoctor() {
        double finalFee = appointment.calculateFinalFee(20);
        assertEquals(80.0, finalFee, 0.0001);
    }

    // WB-38: calculateFinalFee -> خصم صالح مع doctor = null (يرجع 0.0)
    @Test
    void wb38_calculateFinalFeeValidDiscountNullDoctor() {
        Appointment apptNoDoctor = new Appointment(
                "APT-2",
                patient,
                null,
                LocalDate.now().plusDays(1),
                LocalTime.of(11, 0)
        );

        double finalFee = apptNoDoctor.calculateFinalFee(10);
        assertEquals(0.0, finalFee, 0.0001);
    }

    // WB-39: Getters / Setters
    @Test
    void wb39_gettersAndSetters() {
        LocalDate newDate = LocalDate.of(2026, 12, 25);
        LocalTime newTime = LocalTime.of(14, 30);

        appointment.setDate(newDate);
        appointment.setTime(newTime);
        appointment.setStatus("Cancelled");

        assertEquals("APT-1", appointment.getAppointmentId());
        assertEquals(patient, appointment.getPatient());
        assertEquals(doctor, appointment.getDoctor());
        assertEquals(newDate, appointment.getDate());
        assertEquals(newTime, appointment.getTime());
        assertEquals("Cancelled", appointment.getStatus());
        assertEquals("", appointment.getNotes());
    }
}
