
package com.medivault.models;

import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.medivault.database.DBConnection;

public class MedicalRecord {

    private int recordId;
    private int patientId;
    private int doctorId;
    private Date visitDate;
    private String diagnosisNote;
    private String prescription;

    public MedicalRecord() {
    }

    public MedicalRecord(int patientId, int doctorId,
                         Date visitDate, String diagnosisNote,
                         String prescription) {

        this.patientId = patientId;
        this.doctorId = doctorId;
        this.visitDate = visitDate;
        this.diagnosisNote = diagnosisNote;
        this.prescription = prescription;
    }

    // Add a medical record
    public boolean addRecord() throws SQLException {

        if (patientId <= 0 || doctorId <= 0 || visitDate == null) {
            System.out.println("Invalid medical record details.");
            return false;
        }

        if (diagnosisNote == null || diagnosisNote.trim().isEmpty()) {
            System.out.println("Diagnosis note is required.");
            return false;
        }

        if (visitDate.toLocalDate().isAfter(
                java.time.LocalDate.now())) {
            System.out.println("Visit date cannot be in the future.");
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

        String sql = "INSERT INTO medical_records "
                   + "(patient_id, doctor_id, visit_date, "
                   + "diagnosis_note, prescription) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setDate(3, visitDate);
            ps.setString(4, diagnosisNote);
            ps.setString(5, prescription);

            if (ps.executeUpdate() > 0) {
                System.out.println("Medical record added successfully!");
                return true;
            }
        }

        return false;
    }

    // View all medical records of a patient
    public static void viewRecordsByPatient(int patientId)
            throws SQLException {

        String sql = "SELECT m.*, p.name AS patient_name, "
                   + "d.name AS doctor_name "
                   + "FROM medical_records m "
                   + "JOIN patients p ON m.patient_id = p.patient_id "
                   + "JOIN doctors d ON m.doctor_id = d.doctor_id "
                   + "WHERE m.patient_id = ? "
                   + "ORDER BY m.visit_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patientId);

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println("\nRecord ID: "
                            + rs.getInt("record_id"));

                    System.out.println("Patient: "
                            + rs.getString("patient_name"));

                    System.out.println("Doctor: "
                            + rs.getString("doctor_name"));

                    System.out.println("Visit Date: "
                            + rs.getDate("visit_date"));

                    System.out.println("Diagnosis: "
                            + rs.getString("diagnosis_note"));

                    System.out.println("Prescription: "
                            + rs.getString("prescription"));

                    System.out.println("----------------------------");
                }

                if (!found) {
                    System.out.println("No medical records found.");
                }
            }
        }
    }

    // Search medical record by record ID
    public static void searchRecord(int id) throws SQLException {

        String sql = "SELECT m.*, p.name AS patient_name, "
                   + "d.name AS doctor_name "
                   + "FROM medical_records m "
                   + "JOIN patients p ON m.patient_id = p.patient_id "
                   + "JOIN doctors d ON m.doctor_id = d.doctor_id "
                   + "WHERE m.record_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println("\nRecord ID: "
                            + rs.getInt("record_id"));

                    System.out.println("Patient: "
                            + rs.getString("patient_name"));

                    System.out.println("Doctor: "
                            + rs.getString("doctor_name"));

                    System.out.println("Visit Date: "
                            + rs.getDate("visit_date"));

                    System.out.println("Diagnosis: "
                            + rs.getString("diagnosis_note"));

                    System.out.println("Prescription: "
                            + rs.getString("prescription"));

                } else {
                    System.out.println("Medical record not found.");
                }
            }
        }
    }

    // Getters and Setters

    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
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

    public Date getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(Date visitDate) {
        this.visitDate = visitDate;
    }

    public String getDiagnosisNote() {
        return diagnosisNote;
    }

    public void setDiagnosisNote(String diagnosisNote) {
        this.diagnosisNote = diagnosisNote;
    }

    public String getPrescription() {
        return prescription;
    }

    public void setPrescription(String prescription) {
        this.prescription = prescription;
    }
}
