
package com.hospital.gui;

import com.hospital.DBConnection;
import java.awt.*;
import java.sql.*;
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
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Appointment Management");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        mainPanel.add(heading, BorderLayout.NORTH);

        // Appointment Form
        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));

        patientBox = new JComboBox<>();
        doctorBox = new JComboBox<>();

        dateField = new JTextField("YYYY-MM-DD");
        timeField = new JTextField("HH:MM:SS");

        statusBox = new JComboBox<>(
            new String[]{"Scheduled", "Completed", "Cancelled"}
        );

        searchField = new JTextField();

        form.add(new JLabel("Select Patient:"));
        form.add(patientBox);

        form.add(new JLabel("Select Doctor:"));
        form.add(doctorBox);

        form.add(new JLabel("Appointment Date:"));
        form.add(dateField);

        form.add(new JLabel("Appointment Time:"));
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
        refreshButton.addActionListener(e -> loadAppointments());
        clearButton.addActionListener(e -> clearFields());

        // Select Appointment
        appointmentTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && appointmentTable.getSelectedRow() != -1) {

                int row = appointmentTable.getSelectedRow();

                String patientName = model.getValueAt(row, 1).toString();
                String doctorName = model.getValueAt(row, 2).toString();

                selectComboItem(patientBox, patientName);
                selectComboItem(doctorBox, doctorName);

                dateField.setText(model.getValueAt(row, 3).toString());
                timeField.setText(model.getValueAt(row, 4).toString());
                statusBox.setSelectedItem(model.getValueAt(row, 5).toString());
            }
        });

        loadPatients();
        loadDoctors();
        loadAppointments();
    }

    // LOAD PATIENTS
    private void loadPatients() {

        patientBox.removeAllItems();

        String sql = "SELECT patient_id, name FROM patients ORDER BY name";

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                patientBox.addItem(
                    rs.getInt("patient_id") + " - " + rs.getString("name")
                );
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // LOAD DOCTORS
    private void loadDoctors() {

        doctorBox.removeAllItems();

        String sql = "SELECT doctor_id, name FROM doctors ORDER BY name";

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                doctorBox.addItem(
                    rs.getInt("doctor_id") + " - " + rs.getString("name")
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

        return Integer.parseInt(selected.toString().split(" - ")[0]);
    }

    // SELECT COMBO ITEM
    private void selectComboItem(JComboBox<String> box, String name) {

        for (int i = 0; i < box.getItemCount(); i++) {

            if (box.getItemAt(i).endsWith(" - " + name)) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    // ADD APPOINTMENT
    private void addAppointment() {

        if (patientBox.getSelectedItem() == null
                || doctorBox.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(this,
                "Please add patients and doctors first.");
            return;
        }

        try {

            int patientId = getSelectedId(patientBox);
            int doctorId = getSelectedId(doctorBox);

            Date date = Date.valueOf(dateField.getText().trim());
            Time time = Time.valueOf(timeField.getText().trim());

            String sql = "INSERT INTO appointments "
                + "(patient_id, doctor_id, appointment_date, "
                + "appointment_time, status) VALUES (?, ?, ?, ?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, patientId);
                pst.setInt(2, doctorId);
                pst.setDate(3, date);
                pst.setTime(4, time);
                pst.setString(5, statusBox.getSelectedItem().toString());

                pst.executeUpdate();

                JOptionPane.showMessageDialog(this,
                    "Appointment booked successfully!");

                clearFields();
                loadAppointments();
            }

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                "Enter date as YYYY-MM-DD and time as HH:MM:SS.");
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // UPDATE APPOINTMENT
    private void updateAppointment() {

        int row = appointmentTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select an appointment from the table.");
            return;
        }

        if (patientBox.getSelectedItem() == null
                || doctorBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a patient and doctor.");
            return;
        }

        try {

            int appointmentId =
                Integer.parseInt(model.getValueAt(row, 0).toString());

            String sql = "UPDATE appointments SET patient_id=?, "
                + "doctor_id=?, appointment_date=?, "
                + "appointment_time=?, status=? WHERE appointment_id=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, getSelectedId(patientBox));
                pst.setInt(2, getSelectedId(doctorBox));
                pst.setDate(3, Date.valueOf(dateField.getText().trim()));
                pst.setTime(4, Time.valueOf(timeField.getText().trim()));
                pst.setString(5, statusBox.getSelectedItem().toString());
                pst.setInt(6, appointmentId);

                pst.executeUpdate();

                JOptionPane.showMessageDialog(this,
                    "Appointment updated successfully!");

                clearFields();
                loadAppointments();
            }

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                "Enter a valid date and time.");
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // DELETE APPOINTMENT
    private void deleteAppointment() {

        int row = appointmentTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select an appointment.");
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

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        String sql = "DELETE FROM appointments WHERE appointment_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Appointment deleted successfully!");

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
            JOptionPane.showMessageDialog(this,
                "Please enter a patient name.");
            return;
        }

        model.setRowCount(0);

        String sql = "SELECT a.appointment_id, p.name AS patient_name, "
            + "d.name AS doctor_name, a.appointment_date, "
            + "a.appointment_time, a.status "
            + "FROM appointments a "
            + "JOIN patients p ON a.patient_id=p.patient_id "
            + "JOIN doctors d ON a.doctor_id=d.doctor_id "
            + "WHERE p.name LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, "%" + search + "%");

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    addAppointmentRow(rs);
                }
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                    "No appointment found.");
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // LOAD ALL APPOINTMENTS
    private void loadAppointments() {

        model.setRowCount(0);

        String sql = "SELECT a.appointment_id, p.name AS patient_name, "
            + "d.name AS doctor_name, a.appointment_date, "
            + "a.appointment_time, a.status "
            + "FROM appointments a "
            + "JOIN patients p ON a.patient_id=p.patient_id "
            + "JOIN doctors d ON a.doctor_id=d.doctor_id "
            + "ORDER BY a.appointment_id DESC";

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                addAppointmentRow(rs);
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // ADD TABLE ROW
    private void addAppointmentRow(ResultSet rs) throws SQLException {

        model.addRow(new Object[]{
            rs.getInt("appointment_id"),
            rs.getString("patient_name"),
            rs.getString("doctor_name"),
            rs.getDate("appointment_date"),
            rs.getTime("appointment_time"),
            rs.getString("status")
        });
    }

    // CLEAR FIELDS
    private void clearFields() {

        if (patientBox.getItemCount() > 0) {
            patientBox.setSelectedIndex(0);
        }

        if (doctorBox.getItemCount() > 0) {
            doctorBox.setSelectedIndex(0);
        }

        dateField.setText("YYYY-MM-DD");
        timeField.setText("HH:MM:SS");
        statusBox.setSelectedIndex(0);
        searchField.setText("");

        appointmentTable.clearSelection();
    }

    // DATABASE ERROR
    private void showDatabaseError(SQLException e) {

        JOptionPane.showMessageDialog(this,
            "Database Error: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);

        e.printStackTrace();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new AppointmentManagement().setVisible(true)
        );
    }
}
