
package com.hospital.gui;

import com.hospital.DBConnection;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AppointmentManagement extends JFrame {

    private JComboBox<String> patientBox, doctorBox, statusBox;
    private JTextField dateField, timeField, searchField;
    private JTable appointmentTable;
    private DefaultTableModel model;

    public AppointmentManagement() {

        setTitle("Hospital Management - Appointment Management");
        setSize(1150, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel("Appointment Management");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        mainPanel.add(heading, BorderLayout.NORTH);

        // Appointment Form
        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));

        patientBox = new JComboBox<>();
        doctorBox = new JComboBox<>();

        dateField = new JTextField();
        timeField = new JTextField();

        dateField.setToolTipText("Format: YYYY-MM-DD");
        timeField.setToolTipText("Format: HH:MM:SS");

        statusBox = new JComboBox<>(
            new String[]{"Scheduled", "Completed", "Cancelled"}
        );

        searchField = new JTextField();

        form.add(new JLabel("Select Patient:"));
        form.add(patientBox);

        form.add(new JLabel("Select Doctor:"));
        form.add(doctorBox);

        form.add(new JLabel("Appointment Date (YYYY-MM-DD):"));
        form.add(dateField);

        form.add(new JLabel("Appointment Time (HH:MM:SS):"));
        form.add(timeField);

        form.add(new JLabel("Appointment Status:"));
        form.add(statusBox);

        form.add(new JLabel("Search by Patient Name:"));
        form.add(searchField);

        // Buttons
        JButton addButton = new JButton("Book Appointment");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");
        JButton clearButton = new JButton("Clear");

        JPanel buttons = new JPanel(new FlowLayout());

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(searchButton);
        buttons.add(refreshButton);
        buttons.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(buttons, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.CENTER);

        // Appointment Table
        model = new DefaultTableModel(
            new String[]{
                "ID", "Patient", "Doctor",
                "Date", "Time", "Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        appointmentTable = new JTable(model);
        appointmentTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        mainPanel.add(
            new JScrollPane(appointmentTable),
            BorderLayout.SOUTH
        );

        add(mainPanel);

        // Button Actions
        addButton.addActionListener(e -> addAppointment());
        updateButton.addActionListener(e -> updateAppointment());
        deleteButton.addActionListener(e -> deleteAppointment());
        searchButton.addActionListener(e -> searchAppointment());
        refreshButton.addActionListener(e -> refreshData());
        clearButton.addActionListener(e -> clearFields());

        // Select Appointment From Table
        appointmentTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && appointmentTable.getSelectedRow() != -1) {

                int row = appointmentTable.getSelectedRow();

                String patientName =
                    model.getValueAt(row, 1).toString();

                String doctorName =
                    model.getValueAt(row, 2).toString();

                selectComboItem(patientBox, patientName);
                selectComboItem(doctorBox, doctorName);

                dateField.setText(
                    model.getValueAt(row, 3).toString()
                );

                timeField.setText(
                    model.getValueAt(row, 4).toString()
                );

                statusBox.setSelectedItem(
                    model.getValueAt(row, 5).toString()
                );
            }
        });

        loadPatients();
        loadDoctors();
        loadAppointments();
    }

    // DATABASE CONNECTION CHECK
    private Connection getDatabaseConnection() {

        Connection con = DBConnection.getConnection();

        if (con == null) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to connect to the database. "
                + "Please check MySQL.",
                "Database Connection Error",
                JOptionPane.ERROR_MESSAGE
            );
        }

        return con;
    }

    // LOAD PATIENTS
    private void loadPatients() {

        patientBox.removeAllItems();

        String sql =
            "SELECT patient_id, name FROM patients ORDER BY name";

        Connection con = getDatabaseConnection();

        if (con == null) {
            return;
        }

        try (con;
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                patientBox.addItem(
                    rs.getInt("patient_id")
                    + " - " + rs.getString("name")
                );
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // LOAD DOCTORS
    private void loadDoctors() {

        doctorBox.removeAllItems();

        String sql =
            "SELECT doctor_id, name FROM doctors ORDER BY name";

        Connection con = getDatabaseConnection();

        if (con == null) {
            return;
        }

        try (con;
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                doctorBox.addItem(
                    rs.getInt("doctor_id")
                    + " - " + rs.getString("name")
                );
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // GET SELECTED ID
    private int getSelectedId(JComboBox<String> box) {

        Object selected = box.getSelectedItem();

        if (selected == null) {
            return -1;
        }

        try {
            return Integer.parseInt(
                selected.toString().split(" - ", 2)[0]
            );
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // SELECT COMBO ITEM
    private void selectComboItem(
            JComboBox<String> box, String name) {

        for (int i = 0; i < box.getItemCount(); i++) {

            String item = box.getItemAt(i);

            if (item.endsWith(" - " + name)) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    // VALIDATE APPOINTMENT FORM
    private boolean validateAppointmentForm() {

        if (patientBox.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(
                this,
                "Please add or select a patient first."
            );

            return false;
        }

        if (doctorBox.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(
                this,
                "Please add or select a doctor first."
            );

            return false;
        }

        if (getSelectedId(patientBox) == -1
                || getSelectedId(doctorBox) == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Invalid patient or doctor selection."
            );

            return false;
        }

        if (dateField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter the appointment date."
            );

            return false;
        }

        if (timeField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter the appointment time."
            );

            return false;
        }

        return true;
    }

    // VALIDATE AND GET DATE
    private Date getAppointmentDate() {

        try {

            return Date.valueOf(dateField.getText().trim());

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                "Enter a valid date in YYYY-MM-DD format."
            );
        }
    }

    // VALIDATE AND GET TIME
    private Time getAppointmentTime() {

        try {

            return Time.valueOf(timeField.getText().trim());

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                "Enter a valid time in HH:MM:SS format."
            );
        }
    }

    // ADD APPOINTMENT
    private void addAppointment() {

        if (!validateAppointmentForm()) {
            return;
        }

        Date date;
        Time time;

        try {

            date = getAppointmentDate();
            time = getAppointmentTime();

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Invalid Date or Time",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String sql = "INSERT INTO appointments "
            + "(patient_id, doctor_id, appointment_date, "
            + "appointment_time, status) VALUES (?, ?, ?, ?, ?)";

        Connection con = getDatabaseConnection();

        if (con == null) {
            return;
        }

        try (con;
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, getSelectedId(patientBox));
            pst.setInt(2, getSelectedId(doctorBox));
            pst.setDate(3, date);
            pst.setTime(4, time);
            pst.setString(5, statusBox.getSelectedItem().toString());

            pst.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Appointment booked successfully!"
            );

            clearFields();
            loadAppointments();

        } catch (SQLException e) {
            showAppointmentError(e);
        }
    }

    // UPDATE APPOINTMENT
    private void updateAppointment() {

        int row = appointmentTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select an appointment from the table."
            );

            return;
        }

        if (!validateAppointmentForm()) {
            return;
        }

        Date date;
        Time time;

        try {

            date = getAppointmentDate();
            time = getAppointmentTime();

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Invalid Date or Time",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int appointmentId =
            Integer.parseInt(model.getValueAt(row, 0).toString());

        String sql = "UPDATE appointments SET patient_id=?, "
            + "doctor_id=?, appointment_date=?, "
            + "appointment_time=?, status=? WHERE appointment_id=?";

        Connection con = getDatabaseConnection();

        if (con == null) {
            return;
        }

        try (con;
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, getSelectedId(patientBox));
            pst.setInt(2, getSelectedId(doctorBox));
            pst.setDate(3, date);
            pst.setTime(4, time);
            pst.setString(5, statusBox.getSelectedItem().toString());
            pst.setInt(6, appointmentId);

            int rows = pst.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Appointment updated successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Appointment record not found."
                );
            }

            clearFields();
            loadAppointments();

        } catch (SQLException e) {
            showAppointmentError(e);
        }
    }

    // DELETE APPOINTMENT
    private void deleteAppointment() {

        int row = appointmentTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select an appointment from the table."
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this appointment?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        String sql =
            "DELETE FROM appointments WHERE appointment_id=?";

        Connection con = getDatabaseConnection();

        if (con == null) {
            return;
        }

        try (con;
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);

            int rows = pst.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Appointment deleted successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Appointment record not found."
                );
            }

            clearFields();
            loadAppointments();

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // SEARCH APPOINTMENT
    private void searchAppointment() {

        String search = searchField.getText().trim();

        if (search.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a patient name to search."
            );

            return;
        }

        String sql = "SELECT a.appointment_id, p.name AS patient_name, "
            + "d.name AS doctor_name, a.appointment_date, "
            + "a.appointment_time, a.status "
            + "FROM appointments a "
            + "JOIN patients p ON a.patient_id = p.patient_id "
            + "JOIN doctors d ON a.doctor_id = d.doctor_id "
            + "WHERE p.name LIKE ? "
            + "ORDER BY a.appointment_id DESC";

        Connection con = getDatabaseConnection();

        if (con == null) {
            return;
        }

        List<Object[]> results = new ArrayList<>();

        try (con;
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, "%" + search + "%");

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    results.add(new Object[]{
                        rs.getInt("appointment_id"),
                        rs.getString("patient_name"),
                        rs.getString("doctor_name"),
                        rs.getDate("appointment_date"),
                        rs.getTime("appointment_time"),
                        rs.getString("status")
                    });
                }
            }

            model.setRowCount(0);

            for (Object[] result : results) {
                model.addRow(result);
            }

            if (results.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "No appointment found for this patient."
                );
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // LOAD ALL APPOINTMENTS
    private void loadAppointments() {

        String sql = "SELECT a.appointment_id, p.name AS patient_name, "
            + "d.name AS doctor_name, a.appointment_date, "
            + "a.appointment_time, a.status "
            + "FROM appointments a "
            + "JOIN patients p ON a.patient_id = p.patient_id "
            + "JOIN doctors d ON a.doctor_id = d.doctor_id "
            + "ORDER BY a.appointment_id DESC";

        Connection con = getDatabaseConnection();

        if (con == null) {
            return;
        }

        List<Object[]> results = new ArrayList<>();

        try (con;
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                results.add(new Object[]{
                    rs.getInt("appointment_id"),
                    rs.getString("patient_name"),
                    rs.getString("doctor_name"),
                    rs.getDate("appointment_date"),
                    rs.getTime("appointment_time"),
                    rs.getString("status")
                });
            }

            model.setRowCount(0);

            for (Object[] result : results) {
                model.addRow(result);
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // APPOINTMENT DATABASE ERROR
    private void showAppointmentError(SQLException e) {

        String message = e.getMessage();

        if (message != null
                && (message.contains("Duplicate entry")
                || message.contains("1062"))) {

            JOptionPane.showMessageDialog(
                this,
                "This doctor already has an appointment "
                + "at the selected date and time.",
                "Appointment Conflict",
                JOptionPane.WARNING_MESSAGE
            );

        } else {
            showDatabaseError(e);
        }
    }

    // REFRESH DATA
    private void refreshData() {

        loadPatients();
        loadDoctors();
        loadAppointments();

        JOptionPane.showMessageDialog(
            this,
            "Appointment data refreshed successfully!"
        );
    }

    // CLEAR FIELDS
    private void clearFields() {

        if (patientBox.getItemCount() > 0) {
            patientBox.setSelectedIndex(0);
        }

        if (doctorBox.getItemCount() > 0) {
            doctorBox.setSelectedIndex(0);
        }

        dateField.setText("");
        timeField.setText("");

        statusBox.setSelectedIndex(0);
        searchField.setText("");

        appointmentTable.clearSelection();
    }

    // DATABASE ERROR
    private void showDatabaseError(SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Database Error: " + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );

        e.printStackTrace();
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new AppointmentManagement().setVisible(true);
        });
    }
}
