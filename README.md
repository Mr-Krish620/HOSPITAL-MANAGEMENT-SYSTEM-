# 🏥 Hospital Management System

## Team Healthviva — Galgotias University

A Java Swing-based desktop application developed for Review 2 evaluation. The system helps manage essential hospital operations through a centralized dashboard and four management modules.

### 👥 Team Members

- **Mohammad Ayan Ahmad (Admin)** — mohammad.26scse1010745@galgotiasuniversity.ac.in
- **Aditya Kumar** — aditya.26scse1010736@galgotiasuniversity.ac.in
- **Akshit Bhardwaj** — akshit.26scse1010022@galgotiasuniversity.ac.in
- **Krish Kumar** — krish.26scse1010423@galgotiasuniversity.ac.in

---

## 📌 Project Overview

The Hospital Management System is designed to simplify and organize hospital administration. It provides a user-friendly graphical interface for managing patient records, doctor information, appointments, and billing.

The application is developed using Java Swing and connects to a MySQL database through JDBC.

## ✨ Key Features

### 1. Dashboard
- Displays an overview of hospital operations.
- Provides navigation to all management modules.
- Shows hospital statistics.

### 2. Patient Management
- Add new patient records.
- Update existing patient information.
- Search and view patient details.
- Delete patient records.

### 3. Doctor Management
- Register new doctors.
- Manage doctor information and specializations.
- Search, update, and delete doctor records.

### 4. Appointment Management
- Schedule appointments.
- Select patients and doctors.
- Search and update appointment records.
- Prevent conflicting appointments for doctors at the same date and time.

### 5. Billing Management
- Create patient bills.
- Manage billing descriptions and amounts.
- Update payment status.
- Search and view billing records.

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java | Application development |
| Java Swing | Graphical user interface |
| MySQL 8.0 | Database management |
| JDBC | Database connectivity |
| Apache NetBeans | Development environment |
| Apache Ant | Project build system |
| MySQL Connector/J | Java-MySQL connectivity |

## 🗄️ Database Structure

The application uses a MySQL database named `hospital_management`.

The database contains four main tables:

- **patients** — Stores patient information.
- **doctors** — Stores doctor details and specializations.
- **appointments** — Stores appointment and scheduling information.
- **bills** — Stores billing details, amounts, and payment status.

The database creation script is provided in `schema.sql`.

## 📂 Project Structure

```text
HospitalManagementSystem/
│
├── nbproject/
│
├── src/
│   ├── Dashboard/
│   │   ├── Dashboard.java
│   │   └── Dashboard.form
│   │
│   └── com/hospital/
│       ├── DBConnection.java
│       ├── HospitalManagementSystem.java
│       │
│       └── gui/
│           ├── PatientManagement.java
│           ├── DoctorManagement.java
│           ├── AppointmentManagement.java
│           └── BillingManagement.java
│
├── schema.sql
├── build.xml
├── manifest.mf
└── README.md
```

## ⚙️ Installation and Setup

### Prerequisites

Before running the application, install:

1. Java Development Kit (JDK 17 or compatible).
2. MySQL Server 8.0.
3. Apache NetBeans IDE.
4. MySQL Connector/J.

### Step 1: Clone the Repository

```bash
git clone https://github.com/Mr-Krish620/HOSPITAL-MANAGEMENT-SYSTEM-.git
```

Navigate to the project directory:

```bash
cd HOSPITAL-MANAGEMENT-SYSTEM-
```

### Step 2: Set Up the Database

1. Start your MySQL Server.
2. Open MySQL Workbench or your preferred MySQL client.
3. Execute the
