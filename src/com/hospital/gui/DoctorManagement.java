
package com.hospital.gui;

import com.hospital.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DoctorManagement extends JFrame {

    private JTextField idField, nameField, specializationField;
    private JTextField feeField, searchField;

    private JTable doctorTable;
    private DefaultTableModel model;

    public DoctorManagement() {

        setTitle("Hospital Management - Doctor Management");
        setSize(1050, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Doctor Management");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        mainPanel.add(heading, BorderLayout.NORTH);

        // Doctor Form
        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));

        idField = new JTextField();
        idField.setEditable(false);

        nameField = new JTextField();
        specializationField = new JTextField();
        feeField = new JTextField();
        searchField = new JTextField();

        form.add(new JLabel("Doctor ID:"));
        form.add(idField);

        form.add(new JLabel("Doctor Name:"));
        form.add(nameField);

        form.add(new JLabel("Specialization:"));
        form.add(specializationField);

        form.add(new JLabel("Consultation Fee:"));
        form.add(feeField);

        form.add(new JLabel("Search Doctor:"));
        form.add(searchField);

        // Buttons
        JButton addButton = new JButton("Add Doctor");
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

        // Doctor Table
        model = new DefaultTableModel(
            new String[]{"ID", "Name", "Specialization", "Fee"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        doctorTable = new JTable(model);
        doctorTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        mainPanel.add(
            new JScrollPane(doctorTable),
            BorderLayout.SOUTH
        );

        add(mainPanel);

        // Button Actions
        addButton.addActionListener(e -> addDoctor());
        updateButton.addActionListener(e -> updateDoctor());
        deleteButton.addActionListener(e -> deleteDoctor());
        searchButton.addActionListener(e -> searchDoctor());
        refreshButton.addActionListener(e -> loadDoctors());
        clearButton.addActionListener(e -> clearFields());

        // Select Doctor
        doctorTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && doctorTable.getSelectedRow() != -1) {

                int row = doctorTable.getSelectedRow();

                idField.setText(model.getValueAt(row, 0).toString());
                nameField.setText(model.getValueAt(row, 1).toString());
                specializationField.setText(
                    model.getValueAt(row, 2).toString()
                );
                feeField.setText(model.getValueAt(row, 3).toString());
            }
        });

        loadDoctors();
    }

    // ADD DOCTOR
    private void addDoctor() {

        String name = nameField.getText().trim();
        String specialization = specializationField.getText().trim();
        String feeText = feeField.getText().trim();

        if (name.isEmpty() || feeText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter doctor name and consultation fee.");
            return;
        }

        try {

            double fee = Double.parseDouble(feeText);

            if (!Double.isFinite(fee) || fee < 0) {
                JOptionPane.showMessageDialog(this,
                    "Enter a valid non-negative fee.");
                return;
            }

            String sql = "INSERT INTO doctors "
                + "(name, specialization, fee) VALUES (?, ?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, name);
                pst.setString(2, specialization);
                pst.setDouble(3, fee);

                pst.executeUpdate();

                JOptionPane.showMessageDialog(this,
                    "Doctor added successfully!");

                clearFields();
                loadDoctors();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid fee.");
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // UPDATE DOCTOR
    private void updateDoctor() {

        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please select a doctor from the table.");
            return;
        }

        String sql = "UPDATE doctors SET name=?, "
                   + "specialization=?, fee=? WHERE doctor_id=?";

        try {

            String name = nameField.getText().trim();
            double fee = Double.parseDouble(feeField.getText().trim());

            if (name.isEmpty() || !Double.isFinite(fee) || fee < 0) {
                JOptionPane.showMessageDialog(this,
                    "Enter a valid name and fee.");
                return;
            }

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, name);
                pst.setString(2, specializationField.getText().trim());
                pst.setDouble(3, fee);
                pst.setInt(4, Integer.parseInt(idField.getText()));

                int rows = pst.executeUpdate();

                JOptionPane.showMessageDialog(this,
                    rows > 0 ? "Doctor updated successfully!"
                             : "Doctor record not found.");

                clearFields();
                loadDoctors();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid fee.");
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // DELETE DOCTOR
    private void deleteDoctor() {

        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please select a doctor from the table.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this doctor?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM doctors WHERE doctor_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, Integer.parseInt(idField.getText()));

            int rows = pst.executeUpdate();

            JOptionPane.showMessageDialog(this,
                rows > 0 ? "Doctor deleted successfully!"
                         : "Doctor record not found.");

            clearFields();
            loadDoctors();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Cannot delete this doctor if appointments are linked.\n"
                + e.getMessage());
        }
    }

    // SEARCH DOCTOR
    private void searchDoctor() {

        String search = searchField.getText().trim();

        if (search.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a doctor name to search.");
            return;
        }

        model.setRowCount(0);

        String sql = "SELECT * FROM doctors WHERE name LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, "%" + search + "%");

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("doctor_id"),
                        rs.getString("name"),
                        rs.getString("specialization"),
                        rs.getBigDecimal("fee")
                    });
                }
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                    "No doctor found.");
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // LOAD ALL DOCTORS
    private void loadDoctors() {

        model.setRowCount(0);

        String sql = "SELECT * FROM doctors ORDER BY doctor_id DESC";

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("doctor_id"),
                    rs.getString("name"),
                    rs.getString("specialization"),
                    rs.getBigDecimal("fee")
                });
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        idField.setText("");
        nameField.setText("");
        specializationField.setText("");
        feeField.setText("");
        searchField.setText("");

        doctorTable.clearSelection();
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
            new DoctorManagement().setVisible(true)
        );
    }
}
