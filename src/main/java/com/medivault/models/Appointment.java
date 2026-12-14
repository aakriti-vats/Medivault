
package com.medivault.models;

import java.sql.Date;
import java.sql.Time;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

import com.medivault.database.DBConnection;

public class Appointment {

    private int appointmentId;
    private int patientId;
    private int doctorId;
    private Date appointmentDate;
    private Time appointmentTime;
    private String status;

    public Appointment() {
    }

    public Appointment(int patientId, int doctorId,
                       Date appointmentDate, Time appointmentTime) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = "BOOKED";
    }

    // Check doctor availability
    public boolean isDoctorAvailable() throws SQLException {

        String sql = "SELECT COUNT(*) FROM appointments "
                   + "WHERE doctor_id = ? "
                   + "AND appointment_date = ? "
                   + "AND appointment_time = ? "
                   + "AND status = 'BOOKED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctorId);
            ps.setDate(2, appointmentDate);
            ps.setTime(3, appointmentTime);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }
        }

        return false;
    }

    // Book appointment
    public boolean bookAppointment() throws SQLException {

        if (patientId <= 0 || doctorId <= 0
                || appointmentDate == null || appointmentTime == null) {
            System.out.println("Invalid appointment details.");
            return false;
        }

        if (appointmentDate.toLocalDate().isBefore(LocalDate.now())
                || (appointmentDate.toLocalDate().equals(LocalDate.now())
                && appointmentTime.toLocalTime().isBefore(LocalTime.now()))) {
            System.out.println("Cannot book an appointment in the past.");
            return false;
        }

        try (Connection con = DBConnection.getConnection()) {

            String patientSql =
                    "SELECT patient_id FROM patients WHERE patient_id = ?";

            try (PreparedStatement ps = con.prepareStatement(patientSql)) {
                ps.setInt(1, patientId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Patient does not exist.");
                        return false;
                    }
                }
            }

            String doctorSql =
                    "SELECT doctor_id FROM doctors WHERE doctor_id = ?";

            try (PreparedStatement ps = con.prepareStatement(doctorSql)) {
                ps.setInt(1, doctorId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Doctor does not exist.");
                        return false;
                    }
                }
            }
        }

        if (!isDoctorAvailable()) {
            System.out.println("Doctor is not available.");
            return false;
        }

        String sql = "INSERT INTO appointments "
                   + "(patient_id, doctor_id, appointment_date, "
                   + "appointment_time, status) "
                   + "VALUES (?, ?, ?, ?, 'BOOKED')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setDate(3, appointmentDate);
            ps.setTime(4, appointmentTime);

            if (ps.executeUpdate() > 0) {
                System.out.println("Appointment booked successfully!");
                return true;
            }
        }

        return false;
    }

    // View all appointments
    public static void viewAppointments() throws SQLException {

        String sql = "SELECT a.appointment_id, p.name AS patient_name, "
                   + "d.name AS doctor_name, a.appointment_date, "
                   + "a.appointment_time, a.status "
                   + "FROM appointments a "
                   + "JOIN patients p ON a.patient_id = p.patient_id "
                   + "JOIN doctors d ON a.doctor_id = d.doctor_id "
                   + "ORDER BY a.appointment_date, a.appointment_time";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            System.out.println("\n========== APPOINTMENTS ==========");

            while (rs.next()) {
                found = true;

                System.out.println("Appointment ID: "
                        + rs.getInt("appointment_id"));
                System.out.println("Patient: "
                        + rs.getString("patient_name"));
                System.out.println("Doctor: "
                        + rs.getString("doctor_name"));
                System.out.println("Date: "
                        + rs.getDate("appointment_date"));
                System.out.println("Time: "
                        + rs.getTime("appointment_time"));
                System.out.println("Status: "
                        + rs.getString("status"));
                System.out.println("----------------------------------");
            }

            if (!found) {
                System.out.println("No appointments found.");
            }
        }
    }

    // Search appointment by ID
    public static void searchAppointment(int id) throws SQLException {

        String sql = "SELECT a.*, p.name AS patient_name, "
                   + "d.name AS doctor_name "
                   + "FROM appointments a "
                   + "JOIN patients p ON a.patient_id = p.patient_id "
                   + "JOIN doctors d ON a.doctor_id = d.doctor_id "
                   + "WHERE a.appointment_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("Appointment ID: "
                            + rs.getInt("appointment_id"));
                    System.out.println("Patient: "
                            + rs.getString("patient_name"));
                    System.out.println("Doctor: "
                            + rs.getString("doctor_name"));
                    System.out.println("Date: "
                            + rs.getDate("appointment_date"));
                    System.out.println("Time: "
                            + rs.getTime("appointment_time"));
                    System.out.println("Status: "
                            + rs.getString("status"));
                } else {
                    System.out.println("Appointment not found.");
                }
            }
        }
    }

    // Cancel appointment
    public static boolean cancelAppointment(int id) throws SQLException {

        String sql = "UPDATE appointments SET status = 'CANCELLED' "
                   + "WHERE appointment_id = ? AND status = 'BOOKED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() > 0) {
                System.out.println("Appointment cancelled successfully.");
                return true;
            }
        }

        System.out.println("Appointment not found or already cancelled.");
        return false;
    }

    // Reschedule appointment
    public static boolean rescheduleAppointment(
            int id, Date newDate, Time newTime) throws SQLException {

        if (newDate == null || newTime == null
                || newDate.toLocalDate().isBefore(LocalDate.now())
                || (newDate.toLocalDate().equals(LocalDate.now())
                && newTime.toLocalTime().isBefore(LocalTime.now()))) {
            System.out.println("Invalid appointment date or time.");
            return false;
        }

        int doctorId;

        String checkSql = "SELECT doctor_id FROM appointments "
                        + "WHERE appointment_id = ? AND status = 'BOOKED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(checkSql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Active appointment not found.");
                    return false;
                }

                doctorId = rs.getInt("doctor_id");
            }
        }

        Appointment temp = new Appointment();
        temp.setDoctorId(doctorId);
        temp.setAppointmentDate(newDate);
        temp.setAppointmentTime(newTime);

        // Ignore the appointment being rescheduled
        String availabilitySql =
                "SELECT COUNT(*) FROM appointments "
              + "WHERE doctor_id = ? AND appointment_date = ? "
              + "AND appointment_time = ? AND status = 'BOOKED' "
              + "AND appointment_id <> ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(availabilitySql)) {

            ps.setInt(1, doctorId);
            ps.setDate(2, newDate);
            ps.setTime(3, newTime);
            ps.setInt(4, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("Doctor is not available.");
                    return false;
                }
            }
        }

        String updateSql = "UPDATE appointments "
                         + "SET appointment_date = ?, appointment_time = ? "
                         + "WHERE appointment_id = ? AND status = 'BOOKED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(updateSql)) {

            ps.setDate(1, newDate);
            ps.setTime(2, newTime);
            ps.setInt(3, id);

            if (ps.executeUpdate() > 0) {
                System.out.println("Appointment rescheduled successfully.");
                return true;
            }
        }

        return false;
    }

    // Getters and Setters

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public Date getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(Date appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public Time getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(Time appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
