package test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import src.clinic.ClinicSystem;

public class ClinicSystemTest {
    private ClinicSystem clinic;

    @BeforeEach
    void setUp() {
        clinic = new ClinicSystem();
    }

    @Test
    void testLoginSuccessAndFailure() {
        assertFalse(clinic.login("admin", "wrong"));
        assertTrue(clinic.login("admin", "1234"));
        assertTrue(clinic.isLoggedIn());
    }

    @Test
    void testRegisterPatient() {
        assertFalse(clinic.registerPatient("Sara", "0599000111", 25));
        clinic.login("admin", "1234");
        assertTrue(clinic.registerPatient("Sara", "0599000111", 25));
        assertFalse(clinic.registerPatient("Sara", "0599000111", 25)); // مكرر
    }

    @Test
    void testBookAppointmentSuccess() {
        clinic.login("admin", "1234");
        clinic.registerPatient("Sara", "0599000111", 25);
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        assertTrue(clinic.bookAppointment("0599000111", "Dr. Ahmad", tomorrow, LocalTime.of(10, 0)));
    }

    @Test
    void testRejectPastDate() {
        clinic.login("admin", "1234");
        clinic.registerPatient("Sara", "0599000111", 25);
        LocalDate yesterday = LocalDate.now().minusDays(1);
        assertFalse(clinic.bookAppointment("0599000111", "Dr. Ahmad", yesterday, LocalTime.of(10, 0)));
    }

    @Test
    void testPreventDoubleBooking() {
        clinic.login("admin", "1234");
        clinic.registerPatient("Sara", "0599000111", 25);
        clinic.registerPatient("Lina", "0599000222", 30);
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalTime slot = LocalTime.of(11, 0);

        assertTrue(clinic.bookAppointment("0599000111", "Dr. Ahmad", tomorrow, slot));
        assertFalse(clinic.bookAppointment("0599000222", "Dr. Ahmad", tomorrow, slot));
    }
}