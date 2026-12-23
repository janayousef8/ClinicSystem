package clinic;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:clinic.db";

    // فتح الاتصال بقاعدة البيانات
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // إنشاء الجداول تلقائياً عند تشغيل البرنامج لأول مرة
    public static void initializeDatabase() {
        String createPatientsTable = """
            CREATE TABLE IF NOT EXISTS patients (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                phone TEXT
            );
            """;

        String createDoctorsTable = """
            CREATE TABLE IF NOT EXISTS doctors (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                specialty TEXT
            );
            """;

        String createSessionsTable = """
            CREATE TABLE IF NOT EXISTS sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                doctor_id INTEGER NOT NULL,
                session_date TEXT NOT NULL,
                time_slot TEXT NOT NULL,
                FOREIGN KEY (doctor_id) REFERENCES doctors(id)
            );
            """;

        String createAppointmentsTable = """
            CREATE TABLE IF NOT EXISTS appointments (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                patient_id INTEGER NOT NULL,
                doctor_id INTEGER NOT NULL,
                session_id INTEGER,
                status TEXT DEFAULT 'Scheduled',
                FOREIGN KEY (patient_id) REFERENCES patients(id),
                FOREIGN KEY (doctor_id) REFERENCES doctors(id),
                FOREIGN KEY (session_id) REFERENCES sessions(id)
            );
            """;

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createPatientsTable);
            stmt.execute(createDoctorsTable);
            stmt.execute(createSessionsTable);
            stmt.execute(createAppointmentsTable);
            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.out.println("Database initialization error: " + e.getMessage());
        }
    }

    // إضافة مريض جديد
    public static void addPatient(String name, String phone) {
        String sql = "INSERT INTO patients(name, phone) VALUES(?, ?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, phone);
            pstmt.executeUpdate();
            System.out.println("Patient added: " + name);
        } catch (SQLException e) {
            System.out.println("Error adding patient: " + e.getMessage());
        }
    }

    // إضافة طبيب جديد
    public static void addDoctor(String name, String specialty) {
        String sql = "INSERT INTO doctors(name, specialty) VALUES(?, ?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, specialty);
            pstmt.executeUpdate();
            System.out.println("Doctor added: " + name);
        } catch (SQLException e) {
            System.out.println("Error adding doctor: " + e.getMessage());
        }
    }

    // إضافة جلسة لطبيب
    public static void addSession(int doctorId, String date, String timeSlot) {
        String sql = "INSERT INTO sessions(doctor_id, session_date, time_slot) VALUES(?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, doctorId);
            pstmt.setString(2, date);
            pstmt.setString(3, timeSlot);
            pstmt.executeUpdate();
            System.out.println("Session added for doctor ID: " + doctorId);
        } catch (SQLException e) {
            System.out.println("Error adding session: " + e.getMessage());
        }
    }

    // حجز موعد
    public static void addAppointment(int patientId, int doctorId, int sessionId, String status) {
        String sql = "INSERT INTO appointments(patient_id, doctor_id, session_id, status) VALUES(?, ?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            pstmt.setInt(2, doctorId);
            pstmt.setInt(3, sessionId);
            pstmt.setString(4, status);
            pstmt.executeUpdate();
            System.out.println("Appointment booked.");
        } catch (SQLException e) {
            System.out.println("Error booking appointment: " + e.getMessage());
        }
    }

    // عرض جميع المرضى (مثال للاسترجاع)
    public static void printAllPatients() {
        String sql = "SELECT id, name, phone FROM patients";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " +
                                   rs.getString("name") + " | " +
                                   rs.getString("phone"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching patients: " + e.getMessage());
        }
    }

   public static void main(String[] args) {
        initializeDatabase();
    }
}

