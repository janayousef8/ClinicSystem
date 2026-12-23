package test.clinic;

import clinic.Doctor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

class DoctorTest {

    private Doctor doctor;

    @BeforeEach
    void setUp() {
        doctor = new Doctor("Dr. Rami", "Dermatology", 25.0);
    }

    // WB-21: Doctor Constructor
    @Test
    void wb21_constructorInitializesFieldsAndDefaultHours() {
        Doctor d = new Doctor("Dr. Rami", "Dermatology", 25.0);

        assertEquals("Dr. Rami", d.getName());
        assertEquals("Dermatology", d.getSpecialty());
        assertEquals(25.0, d.getConsultationFee());
        assertEquals(LocalTime.of(9, 0), d.getWorkStartTime());
        assertEquals(LocalTime.of(17, 0), d.getWorkEndTime());
    }

    // WB-22: isValidFee -> True (fee > 0)
    @Test
    void wb22_isValidFeeTrue() {
        assertTrue(Doctor.isValidFee(25.0));
    }

    // WB-23: isValidFee -> False (fee = 0 or -10.0)
    @Test
    void wb23_isValidFeeFalse() {
        assertFalse(Doctor.isValidFee(0));
        assertFalse(Doctor.isValidFee(-10.0));
    }

    // WB-24: setWorkingHours -> فشل (null أو startTime >= endTime، تبقى الساعات كما هي)
    @Test
    void wb24_setWorkingHoursInvalidReturnsFalse() {
        assertFalse(doctor.setWorkingHours(null, LocalTime.of(17, 0)));
        assertFalse(doctor.setWorkingHours(LocalTime.of(17, 0), LocalTime.of(9, 0)));
        assertFalse(doctor.setWorkingHours(LocalTime.of(10, 0), LocalTime.of(10, 0)));

        assertEquals(LocalTime.of(9, 0), doctor.getWorkStartTime());
        assertEquals(LocalTime.of(17, 0), doctor.getWorkEndTime());
    }

    // WB-25: setWorkingHours -> نجاح (تحديث الساعات وإرجاع true)
    @Test
    void wb25_setWorkingHoursValidReturnsTrue() {
        boolean updated = doctor.setWorkingHours(LocalTime.of(8, 0), LocalTime.of(16, 0));

        assertTrue(updated);
        assertEquals(LocalTime.of(8, 0), doctor.getWorkStartTime());
        assertEquals(LocalTime.of(16, 0), doctor.getWorkEndTime());
    }

    // WB-26: isWithinWorkingHours -> time == null
    @Test
    void wb26_isWithinWorkingHoursNullTime() {
        assertFalse(doctor.isWithinWorkingHours(null));
    }

    // WB-27: isWithinWorkingHours -> ضمن الدوام (09:00 - 17:00)
    @Test
    void wb27_isWithinWorkingHoursTrue() {
        assertTrue(doctor.isWithinWorkingHours(LocalTime.of(10, 30)));
        assertTrue(doctor.isWithinWorkingHours(LocalTime.of(9, 0)));
        assertTrue(doctor.isWithinWorkingHours(LocalTime.of(17, 0)));
    }

    // WB-28: isWithinWorkingHours -> خارج الدوام (قبل 09:00 أو بعد 17:00)
    @Test
    void wb28_isWithinWorkingHoursFalse() {
        assertFalse(doctor.isWithinWorkingHours(LocalTime.of(8, 59)));
        assertFalse(doctor.isWithinWorkingHours(LocalTime.of(17, 1)));
    }

    // WB-29: Getters
    @Test
    void wb29_gettersReturnExpectedValues() {
        assertEquals("Dr. Rami", doctor.getName());
        assertEquals("Dermatology", doctor.getSpecialty());
        assertEquals(25.0, doctor.getConsultationFee());
        assertEquals(LocalTime.of(9, 0), doctor.getWorkStartTime());
        assertEquals(LocalTime.of(17, 0), doctor.getWorkEndTime());
    }
}
