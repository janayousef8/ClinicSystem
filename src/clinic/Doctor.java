package clinic;

import java.time.LocalTime;

public class Doctor {
    private String name;
    private String specialty;
    private double consultationFee;
    private LocalTime workStartTime;
    private LocalTime workEndTime;

    public Doctor(String name, String specialty, double consultationFee) {
        this.name = name;
        this.specialty = specialty;
        this.consultationFee = consultationFee;
        this.workStartTime = LocalTime.of(9, 0);
        this.workEndTime = LocalTime.of(17, 0);
    }

    public static boolean isValidFee(double fee) {
        return fee > 0;
    }

    public boolean setWorkingHours(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
            return false;
        }
        this.workStartTime = startTime;
        this.workEndTime = endTime;
        return true;
    }

    public boolean isWithinWorkingHours(LocalTime time) {
        if (time == null) {
            return false;
        }
        return !time.isBefore(workStartTime) && !time.isAfter(workEndTime);
    }

    public void saveToDatabase() {
        DatabaseManager.addDoctor(this.name, this.specialty);
    }

    public String getName() {
        return name;
    }

    public String getSpecialty() {
        return specialty;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public LocalTime getWorkStartTime() {
        return workStartTime;
    }

    public LocalTime getWorkEndTime() {
        return workEndTime;
    }
}
