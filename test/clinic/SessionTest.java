package test.clinic;

import clinic.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SessionTest {

    private Session session;

    @BeforeEach
    void setUp() {
        session = new Session();
    }

    @Test
    void wb01_loginSuccess() {
        boolean result = session.login("user@clinic.com", "pass1234");

        assertTrue(result);
        assertTrue(session.isLoggedIn());
        assertEquals("user@clinic.com", session.getUserEmail());
    }

    @Test
    void wb02_loginNullEmail() {
        boolean result = session.login(null, "pass1234");

        assertFalse(result);
        assertFalse(session.isLoggedIn());
        assertNull(session.getUserEmail());
    }

    @Test
    void wb03_loginInvalidEmail() {
        boolean result = session.login("userclinic", "pass1234");

        assertFalse(result);
        assertFalse(session.isLoggedIn());
        assertNull(session.getUserEmail());
    }

    @Test
    void wb04_loginShortPassword() {
        boolean result = session.login("user@clinic.com", "12345");

        assertFalse(result);
        assertFalse(session.isLoggedIn());
        assertNull(session.getUserEmail());
    }

    @Test
    void wb05_logoutAfterLogin() {
        session.login("user@clinic.com", "pass1234");
        session.logout();

        assertFalse(session.isLoggedIn());
        assertNull(session.getUserEmail());
    }

    @Test
    void wb06_isLoggedInAfterLogin() {
        session.login("user@clinic.com", "pass1234");

        assertTrue(session.isLoggedIn());
    }

    @Test
    void wb07_getUserEmailAfterLogin() {
        session.login("user@clinic.com", "pass1234");

        assertEquals("user@clinic.com", session.getUserEmail());
    }
}
