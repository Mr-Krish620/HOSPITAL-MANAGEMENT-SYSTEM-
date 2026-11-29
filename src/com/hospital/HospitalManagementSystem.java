package com.hospital;

import java.util.*;

/**
 * Hospital Management System - console application (Java 8+)
 * Features: patients, doctors, appointments, billing.
 * Compile: javac HospitalManagementSystem.java
 * Run:     java HospitalManagementSystem
 */
public class HospitalManagementSystem {

    // ---------- Models ----------
    static class Patient {
        int id; String name; int age; String gender; String disease; boolean admitted;
        Patient(int id, String name, int age, String gender, String disease) {
            this.id = id; this.name = name; this.age = age;
            this.gender = gender; this.disease = disease;
        }
        @Override public String toString() {
            return String.format("%-4d %-18s %-4d %-8s %-18s %s",
                    id, name, age, gender, disease, admitted ? "Admitted" : "Outpatient");
        }
    }

    static class Doctor {
        int id; String name; String specialization; double fee;
        Doctor(int id, String name, String specialization, double fee) {
            this.id = id; this.name = name; this.specialization = specialization; this.fee = fee;
        }
        @Override public String toString() {
            return String.format("%-4d %-18s %-18s $%.2f", id, name, specialization, fee);
        }
    }

    static class Appointment {
        int id; int patientId; int doctorId; String date; String time; String status = "Scheduled";
        Appointment(int id, int patientId, int doctorId, String date, String time) {
            this.id = id; this.patientId = patientId; this.doctorId = doctorId;
            this.date = date; this.time = time;
        }
        @Override public String toString() {
            return String.format("%-4d Patient:%-4d Doctor:%-4d %s %s  [%s]",
                    id, patientId, doctorId, date, time, status);
        }
    }

    static class Bill {
        int id; int patientId; String description; double amount; boolean paid;
        Bill(int id, int patientId, String description, double amount) {
            this.id = id; this.patientId = patientId; this.description = description; this.amount = amount;
        }
        @Override public String toString() {
            return String.format("%-4d Patient:%-4d %-22s $%-9.2f %s",
                    id, patientId, description, amount, paid ? "PAID" : "UNPAID");
        }
    }

    // ---------- Data stores ----------
    static final Map<Integer, Patient> patients = new LinkedHashMap<>();
    static final Map<Integer, Doctor> doctors = new LinkedHashMap<>();
    static final Map<Integer, Appointment> appointments = new LinkedHashMap<>();
    static final Map<Integer, Bill> bills = new LinkedHashMap<>();
    static int patientSeq = 1, doctorSeq = 1, apptSeq = 1, billSeq = 1;
    static final Scanner sc = new Scanner(System.in);

    // ---------- Input helpers ----------
    static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    static int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readLine(prompt)); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid number."); }
        }
    }

    static double readDouble(String prompt) {
        while (true) {
            try { return Double.parseDouble(readLine(prompt)); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid amount."); }
        }
    }

    // ---------- Patient operations ----------
    static void addPatient() {
        String name = readLine("Name: ");
        int age = readInt("Age: ");
        String gender = readLine("Gender: ");
        String disease = readLine("Disease/Complaint: ");
        Patient p = new Patient(patientSeq++, name, age, gender, disease);
        patients.put(p.id, p);
        System.out.println("Patient added with ID " + p.id);
    }

    static void viewPatients() {
        if (patients.isEmpty()) { System.out.println("No patients found."); return; }
        System.out.printf("%-4s %-18s %-4s %-8s %-18s %s%n", "ID", "Name", "Age", "Gender", "Disease", "Status");
        patients.values().forEach(System.out::println);
    }

    static void searchPatient() {
        String q = readLine("Enter name to search: ").toLowerCase();
        boolean found = false;
        for (Patient p : patients.values()) {
            if (p.name.toLowerCase().contains(q)) { System.out.println(p); found = true; }
        }
        if (!found) System.out.println("No match found.");
    }

    static void admitOrDischarge() {
        int id = readInt("Patient ID: ");
        Patient p = patients.get(id);
        if (p == null) { System.out.println("Patient not found."); return; }
        p.admitted = !p.admitted;
        System.out.println(p.name + (p.admitted ? " has been admitted." : " has been discharged."));
    }

    static void deletePatient() {
        int id = readInt("Patient ID to delete: ");
        if (patients.remove(id) != null) System.out.println("Patient deleted.");
        else System.out.println("Patient not found.");
    }

    // ---------- Doctor operations ----------
    static void addDoctor() {
        String name = readLine("Doctor name: ");
        String spec = readLine("Specialization: ");
        double fee = readDouble("Consultation fee: ");
        Doctor d = new Doctor(doctorSeq++, name, spec, fee);
        doctors.put(d.id, d);
        System.out.println("Doctor added with ID " + d.id);
    }

    static void viewDoctors() {
        if (doctors.isEmpty()) { System.out.println("No doctors found."); return; }
        System.out.printf("%-4s %-18s %-18s %s%n", "ID", "Name", "Specialization", "Fee");
        doctors.values().forEach(System.out::println);
    }

    // ---------- Appointment operations ----------
    static boolean slotTaken(int doctorId, String date, String time) {
        for (Appointment a : appointments.values()) {
            if (a.doctorId == doctorId && a.date.equals(date) && a.time.equals(time)
                    && a.status.equals("Scheduled")) return true;
        }
        return false;
    }

    static void bookAppointment() {
        int pid = readInt("Patient ID: ");
        if (!patients.containsKey(pid)) { System.out.println("Patient not found."); return; }
        int did = readInt("Doctor ID: ");
        Doctor d = doctors.get(did);
        if (d == null) { System.out.println("Doctor not found."); return; }
        String date = readLine("Date (YYYY-MM-DD): ");
        String time = readLine("Time (HH:MM): ");
        if (slotTaken(did, date, time)) {
            System.out.println("That slot is already booked. Choose another time.");
            return;
        }
        Appointment a = new Appointment(apptSeq++, pid, did, date, time);
        appointments.put(a.id, a);
        System.out.println("Appointment booked with ID " + a.id);
    }

    static void viewAppointments() {
        if (appointments.isEmpty()) { System.out.println("No appointments."); return; }
        appointments.values().forEach(System.out::println);
    }

    static void updateAppointment(String newStatus) {
        int id = readInt("Appointment ID: ");
        Appointment a = appointments.get(id);
        if (a == null) { System.out.println("Appointment not found."); return; }
        a.status = newStatus;
        System.out.println("Appointment marked as " + newStatus + ".");
        if (newStatus.equals("Completed")) {
            Doctor d = doctors.get(a.doctorId);
            if (d != null) {
                Bill b = new Bill(billSeq++, a.patientId, "Consultation - " + d.name, d.fee);
                bills.put(b.id, b);
                System.out.println("Consultation bill generated (Bill ID " + b.id + ").");
            }
        }
    }

    // ---------- Billing operations ----------
    static void addBill() {
        int pid = readInt("Patient ID: ");
        if (!patients.containsKey(pid)) { System.out.println("Patient not found."); return; }
        String desc = readLine("Description (e.g. Lab test, Room charge): ");
        double amt = readDouble("Amount: ");
        Bill b = new Bill(billSeq++, pid, desc, amt);
        bills.put(b.id, b);
        System.out.println("Bill created with ID " + b.id);
    }

    static void viewBills() {
        if (bills.isEmpty()) { System.out.println("No bills."); return; }
        bills.values().forEach(System.out::println);
    }

    static void payBill() {
        int id = readInt("Bill ID: ");
        Bill b = bills.get(id);
        if (b == null) { System.out.println("Bill not found."); return; }
        if (b.paid) { System.out.println("Bill already paid."); return; }
        b.paid = true;
        System.out.println("Payment received: $" + String.format("%.2f", b.amount));
    }

    static void patientBillSummary() {
        int pid = readInt("Patient ID: ");
        double total = 0, unpaid = 0;
        for (Bill b : bills.values()) {
            if (b.patientId == pid) {
                System.out.println(b);
                total += b.amount;
                if (!b.paid) unpaid += b.amount;
            }
        }
        System.out.printf("Total: $%.2f | Outstanding: $%.2f%n", total, unpaid);
    }

    // ---------- Menus ----------
    static void patientMenu() {
        while (true) {
            System.out.println("\n--- Patients ---\n1. Add\n2. View all\n3. Search\n4. Admit/Discharge\n5. Delete\n0. Back");
            switch (readInt("Choice: ")) {
                case 1: addPatient(); break;
                case 2: viewPatients(); break;
                case 3: searchPatient(); break;
                case 4: admitOrDischarge(); break;
                case 5: deletePatient(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    static void doctorMenu() {
        while (true) {
            System.out.println("\n--- Doctors ---\n1. Add\n2. View all\n0. Back");
            switch (readInt("Choice: ")) {
                case 1: addDoctor(); break;
                case 2: viewDoctors(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    static void appointmentMenu() {
        while (true) {
            System.out.println("\n--- Appointments ---\n1. Book\n2. View all\n3. Complete\n4. Cancel\n0. Back");
            switch (readInt("Choice: ")) {
                case 1: bookAppointment(); break;
                case 2: viewAppointments(); break;
                case 3: updateAppointment("Completed"); break;
                case 4: updateAppointment("Cancelled"); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    static void billingMenu() {
        while (true) {
            System.out.println("\n--- Billing ---\n1. Create bill\n2. View all\n3. Pay bill\n4. Patient summary\n0. Back");
            switch (readInt("Choice: ")) {
                case 1: addBill(); break;
                case 2: viewBills(); break;
                case 3: payBill(); break;
                case 4: patientBillSummary(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    static void seedSampleData() {
        doctors.put(doctorSeq, new Doctor(doctorSeq++, "Dr. Sharma", "Cardiology", 150));
        doctors.put(doctorSeq, new Doctor(doctorSeq++, "Dr. Lee", "Orthopedics", 120));
        patients.put(patientSeq, new Patient(patientSeq++, "John Smith", 45, "Male", "Chest pain"));
    }

   public static void main(String[] args) {

    // Test MySQL connection
    java.sql.Connection con = DBConnection.getConnection();

    if (con != null) {
        System.out.println("Database Connection Successful!");

        try {
            con.close();
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }

    } else {
        System.out.println("Database Connection Failed!");
        return;
    }

    seedSampleData();
        System.out.println("=== HOSPITAL MANAGEMENT SYSTEM ===");
        while (true) {
            System.out.println("\n1. Patients\n2. Doctors\n3. Appointments\n4. Billing\n0. Exit");
            switch (readInt("Choice: ")) {
                case 1: patientMenu(); break;
                case 2: doctorMenu(); break;
                case 3: appointmentMenu(); break;
                case 4: billingMenu(); break;
                case 0: System.out.println("Goodbye!"); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }
}