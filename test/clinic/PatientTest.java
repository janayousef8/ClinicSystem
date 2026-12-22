package test.clinic;

import clinic.Appointment;
import clinic.Patient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PatientTest {

    private Patient patient;

    @BeforeEach
    void setUp() {
        patient = new Patient("Sara Ali", "0791234567", 25);
    }

    private Appointment createAppointment(String id, String status) {
        Appointment appt = new Appointment(
                id,
                null,
                null,
                LocalDate.of(2026, 12, 22),
                LocalTime.of(10, 0)
        );
        appt.setStatus(status);
        return appt;
    }

    // WB-08: Patient Constructor
    @Test
    void wb08_constructorInitializesFields() {
        Patient p = new Patient("Sara Ali", "0791234567", 25);

        assertEquals("Sara Ali", p.getFullName());
        assertEquals("0791234567", p.getPhoneNumber());
        assertEquals(25, p.getAge());
        assertNotNull(p.getVisitHistory());
        assertTrue(p.getVisitHistory().isEmpty());
    }

    // WB-09: isValidPhone -> True (10 أرقام)
    @Test
    void wb09_isValidPhoneTrue() {
        assertTrue(Patient.isValidPhone("0791234567"));
    }

    // WB-10: isValidPhone -> False (null أو حروف أو أقل من 10 أرقام)
    @Test
    void wb10_isValidPhoneFalse() {
        assertFalse(Patient.isValidPhone(null));
        assertFalse(Patient.isValidPhone("07912abc"));
        assertFalse(Patient.isValidPhone("07912"));
    }

    // WB-11: isValidAge -> True (ضمن 1..120)
    @Test
    void wb11_isValidAgeTrue() {
        assertTrue(Patient.isValidAge(25));
    }

    // WB-12: isValidAge -> False (أقل من 1 أو أكبر من 120)
    @Test
    void wb12_isValidAgeFalse() {
        assertFalse(Patient.isValidAge(0));
        assertFalse(Patient.isValidAge(121));
    }

    // WB-13: updateProfile -> فشل (إدخال غير صالح، يبقى البروفايل كما هو)
    @Test
    void wb13_updateProfileInvalidReturnsFalse() {
        boolean updated = patient.updateProfile("123", 25);

        assertFalse(updated);
        assertEquals("0791234567", patient.getPhoneNumber());
        assertEquals(25, patient.getAge());
    }

    // WB-14: updateProfile -> نجاح (تحديث الهاتف والعمر)
    @Test
    void wb14_updateProfileValidReturnsTrue() {
        boolean updated = patient.updateProfile("0781112233", 30);

        assertTrue(updated);
        assertEquals("0781112233", patient.getPhoneNumber());
        assertEquals(30, patient.getAge());
    }

    // WB-15: addVisitRecord -> appointment != null (تُضاف إلى visitHistory)
    @Test
    void wb15_addVisitRecordValid() {
        Appointment appt = createAppointment("A1", "Confirmed");
        patient.addVisitRecord(appt);

        assertEquals(1, patient.getVisitHistory().size());
        assertTrue(patient.getVisitHistory().contains(appt));
    }

    // WB-16: addVisitRecord -> appointment == null (لا تُضاف)
    @Test
    void wb16_addVisitRecordNull() {
        patient.addVisitRecord(null);

        assertTrue(patient.getVisitHistory().isEmpty());
    }

    // WB-17: getPastVisits -> حالة Completed و Cancelled تُرجع
    @Test
    void wb17_getPastVisitsCompletedAndCancelled() {
        Appointment completedAppt = createAppointment("A1", "Completed");
        Appointment cancelledAppt = createAppointment("A2", "Cancelled");

        patient.addVisitRecord(completedAppt);
        patient.addVisitRecord(cancelledAppt);

        List<Appointment> past = patient.getPastVisits();
        assertEquals(2, past.size());
    }

    // WB-18: getPastVisits -> حالة Confirmed لا تُعتبر زيارة سابقة
    @Test
    void wb18_getPastVisitsConfirmedReturnsEmpty() {
        Appointment confirmedAppt = createAppointment("A3", "Confirmed");
        patient.addVisitRecord(confirmedAppt);

        List<Appointment> past = patient.getPastVisits();
        assertTrue(past.isEmpty());
    }

    // WB-19: getPastVisits -> visitHistory فارغة تُرجع قائمة فارغة
    @Test
    void wb19_getPastVisitsEmptyHistory() {
        List<Appointment> past = patient.getPastVisits();

        assertTrue(past.isEmpty());
    }

    // WB-20: setFullName و Getters
    @Test
    void wb20_setFullNameAndGetters() {
        patient.setFullName("Mona");

        assertEquals("Mona", patient.getFullName());
        assertEquals("0791234567", patient.getPhoneNumber());
        assertEquals(25, patient.getAge());
        assertNotNull(patient.getVisitHistory());
    }
}
