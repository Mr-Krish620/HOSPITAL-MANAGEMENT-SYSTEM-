# Hospital Management System

## Team Healthviva — Galgotias University

- **Mohammad Ayan Ahmad (Admin)** — mohammad.26scse1010745@galgotiasuniversity.ac.in
- **Aditya Kumar** — aditya.26scse1010736@galgotiasuniversity.ac.in
- **Akshit Bhardwaj** — akshit.26scse1010022@galgotiasuniversity.ac.in
- **Krish Kumar** — krish.26scse1010423@galgotiasuniversity.ac.in

## Project Overview

The Hospital Management System is a Java Swing-based desktop application developed for Review 2 evaluation. It provides an integrated platform for managing hospital operations, including patient records, doctor information, appointments, and billing.

The application uses MySQL as its database and JDBC for database connectivity.

## Features

- **Dashboard:** Displays hospital statistics and provides navigation to different modules.
- **Patient Management:** Add, update, search, view, and delete patient records.
- **Doctor Management:** Manage doctor details and specializations.
- **Appointment Management:** Schedule, update, search, and manage appointments with patient and doctor selection.
- **Appointment Conflict Prevention:** Prevents conflicting appointments for doctors at the same date and time.
- **Billing Management:** Create, update, search, and manage patient bills with payment status.

## Technology Stack

- **Programming Language:** Java
- **GUI:** Java Swing
- **Database:** MySQL 8.0
- **Database Connectivity:** JDBC
- **IDE:** Apache NetBeans
- **Build System:** Apache Ant

## Database Schema

The application uses the following database tables:

- `patients` — Stores patient information.
- `doctors` — Stores doctor information and specializations.
- `appointments` — Stores appointment details and scheduling information.
- `bills` — Stores billing details, amounts, and payment status.

The database creation script is available in `schema.sql`.

## Project Structure

```text
HospitalManagementSystem/
├── nbproject/
├── src/
│   ├── Dashboard/
│   │   └── Dashboard.java
│   └── com/hospital/
│       ├── DBConnection.java
│       ├── HospitalManagementSystem.java
│       └── gui/
│           ├── PatientManagement.java
│           ├── DoctorManagement.java
│           ├── AppointmentManagement.java
│           └── BillingManagement.java
├── schema.sql
├── build.xml
├── manifest.mf
└── README.md
```

## How to Run

1. Install JDK 17 or a compatible JDK.
2. Install MySQL Server 8.0.
3. Open MySQL and execute the `schema.sql` script to create the database and tables.
4. Open the project in Apache NetBeans.
5. Add MySQL Connector/J to the project's Libraries if it is not already configured.
6. Set the Windows environment variable `HOSPITAL_DB_PASSWORD` to your MySQL application user's password.
7. Restart NetBeans after setting the environment variable.
8. Set `Dashboard.Dashboard` as the main class.
9. Run the project using **F6** in NetBeans.

## Security

Database credentials are read from an environment variable instead of being hardcoded in the Java source code.

## Repository

GitHub: https://github.com/Mr-Krish620/HOSPITAL-MANAGEMENT-SYSTEM-

## Team

**Team Healthviva — Galgotias University**
