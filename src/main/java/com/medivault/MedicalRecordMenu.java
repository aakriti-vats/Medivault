
package com.medivault;

import java.sql.Date;
import java.sql.SQLException;
import java.util.Scanner;

import com.medivault.models.MedicalRecord;

public class MedicalRecordMenu {

    private static final Scanner sc = new Scanner(System.in);

    public static void showMenu() {

        while (true) {

            System.out.println("\n===== MEDICAL RECORD MANAGEMENT =====");
            System.out.println("1. Add Medical Record");
            System.out.println("2. View Records by Patient ID");
            System.out.println("3. Search Medical Record");
            System.out.println("4. Back to Main Menu");
            System.out.print("Enter your choice: ");

            try {
                int choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {

                    case 1:
                        addRecord();
                        break;

                    case 2:
                        System.out.print("Enter Patient ID: ");
                        int patientId = sc.nextInt();
                        sc.nextLine();

                        MedicalRecord.viewRecordsByPatient(patientId);
                        break;

                    case 3:
                        System.out.print("Enter Record ID: ");
                        int recordId = sc.nextInt();
                        sc.nextLine();

                        MedicalRecord.searchRecord(recordId);
                        break;

                    case 4:
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());

            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());

            } catch (java.util.InputMismatchException e) {
                System.out.println("Please enter a valid number.");
                sc.nextLine();
            }
        }
    }

    // Add medical record
    private static void addRecord() throws SQLException {

        System.out.print("Enter Patient ID: ");
        int patientId = sc.nextInt();

        System.out.print("Enter Doctor ID: ");
        int doctorId = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Visit Date (YYYY-MM-DD): ");
        Date visitDate = Date.valueOf(sc.nextLine());

        System.out.print("Enter Diagnosis Notes: ");
        String diagnosis = sc.nextLine();

        System.out.print("Enter Prescription: ");
        String prescription = sc.nextLine();

        MedicalRecord record = new MedicalRecord(
                patientId,
                doctorId,
                visitDate,
                diagnosis,
                prescription
        );

        record.addRecord();
    }
}
