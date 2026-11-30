
-- Hospital Management System Database Schema
-- Review 2 Submission - Team Healthviva

CREATE DATABASE IF NOT EXISTS hospital_management;
USE hospital_management;

-- 1. Patients Table
CREATE TABLE IF NOT EXISTS patients (
    patient_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(20) DEFAULT NULL,
    disease VARCHAR(255) DEFAULT NULL,
    admitted BOOLEAN DEFAULT FALSE,
    PRIMARY KEY (patient_id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

-- 2. Doctors Table
CREATE TABLE IF NOT EXISTS doctors (
    doctor_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    specialization VARCHAR(100) DEFAULT NULL,
    fee DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (doctor_id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

-- 3. Appointments Table
CREATE TABLE IF NOT EXISTS appointments (
    appointment_id INT NOT NULL AUTO_INCREMENT,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    status VARCHAR(30) DEFAULT 'Scheduled',

    PRIMARY KEY (appointment_id),

    UNIQUE KEY uq_doctor_appointment_slot (
        doctor_id,
        appointment_date,
        appointment_time
    ),

    KEY idx_appointment_patient (patient_id),

    CONSTRAINT fk_appointment_patient
        FOREIGN KEY (patient_id)
        REFERENCES patients(patient_id),

    CONSTRAINT fk_appointment_doctor
        FOREIGN KEY (doctor_id)
        REFERENCES doctors(doctor_id)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

-- 4. Bills Table
CREATE TABLE IF NOT EXISTS bills (
    bill_id INT NOT NULL AUTO_INCREMENT,
    patient_id INT NOT NULL,
    description VARCHAR(255) DEFAULT NULL,
    amount DECIMAL(10,2) NOT NULL,
    paid BOOLEAN DEFAULT FALSE,

    PRIMARY KEY (bill_id),

    KEY idx_bill_patient (patient_id),

    CONSTRAINT fk_bill_patient
        FOREIGN KEY (patient_id)
        REFERENCES patients(patient_id)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;
