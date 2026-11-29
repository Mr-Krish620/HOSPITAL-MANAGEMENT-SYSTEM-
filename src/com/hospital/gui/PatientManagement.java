
package com.hospital.gui;

import com.hospital.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PatientManagement extends JFrame {

    private JTextField idField, nameField, ageField;
    private JTextField genderField, diseaseField, searchField;

    private JTable patientTable;
    private DefaultTableModel model;

    public PatientManagement() {

        setTitle("Hospital Management - Patient Management");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Patient Management");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        mainPanel.add(heading, BorderLayout.NORTH);

        // Patient Form
        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));

        idField = new JTextField();
        idField.setEditable(false);

        nameField = new JTextField();
        ageField = new JTextField();
        genderField = new JTextField();
        diseaseField = new JTextField();
        searchField = new JTextField();

        form.add(new JLabel("Patient ID:"));
        form.add(idField);

        form.add(new JLabel("Patient Name:"));
        form.add(nameField);

        form.add(new JLabel("Age:"));
        form.add(ageField);

        form.add(new JLabel("Gender:"));
        form.add(genderField);

        form.add(new JLabel("Disease:"));
        form.add(diseaseField);

        form.add(new JLabel("Search by Name:"));
        form.add(searchField);

        // Buttons
        JButton addButton = new JButton("Add Patient");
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

        // Table
        model = new DefaultTableModel(
            new String[]{"ID", "Name", "Age", "Gender", "Disease"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        patientTable = new JTable(model);
        patientTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        mainPanel.add(
            new JScrollPane(patientTable),
            BorderLayout.SOUTH
        );

        add(mainPanel);

        // Button Actions
        addButton.addActionListener(e -> addPatient());
        updateButton.addActionListener(e -> updatePatient());
        deleteButton.addActionListener(e -> deletePatient());
        searchButton.addActionListener(e -> searchPatient());
        refreshButton.addActionListener(e -> loadPatients());
        clearButton.addActionListener(e -> clearFields());

        // Select table row
        patientTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && patientTable.getSelectedRow() != -1) {

                int row = patientTable.getSelectedRow();

                idField.setText(model.getValueAt(row, 0).toString());
                nameField.setText(model.getValueAt(row, 1).toString());
                ageField.setText(model.getValueAt(row, 2).toString());
                genderField.setText(model.getValueAt(row, 3).toString());
                diseaseField.setText(model.getValueAt(row, 4).toString());
            }
        });

        loadPatients();
    }

    // ADD PATIENT
    private void addPatient() {

        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();

        if (name.isEmpty() || ageText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter patient name and age.");
            return;
        }

        try {

            int age = Integer.parseInt(ageText);

            if (age <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Age must be greater than zero.");
                return;
            }

            String sql = "INSERT INTO patients "
                + "(name, age, gender, disease) VALUES (?, ?, ?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, name);
                pst.setInt(2, age);
                pst.setString(3, genderField.getText().trim());
                pst.setString(4, diseaseField.getText().trim());

                pst.executeUpdate();

                JOptionPane.showMessageDialog(this,
                    "Patient added successfully!");

                clearFields();
                loadPatients();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid age.");
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // UPDATE PATIENT
    private void updatePatient() {

        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please select a patient from the table.");
            return;
        }

        String sql = "UPDATE patients SET name=?, age=?, "
                   + "gender=?, disease=? WHERE patient_id=?";

        try {

            int age = Integer.parseInt(ageField.getText().trim());

            if (age <= 0 || nameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Enter a valid name and age.");
                return;
            }

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, nameField.getText().trim());
                pst.setInt(2, age);
                pst.setString(3, genderField.getText().trim());
                pst.setString(4, diseaseField.getText().trim());
                pst.setInt(5, Integer.parseInt(idField.getText()));

                int rows = pst.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(this,
                        "Patient updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Patient record not found.");
                }

                clearFields();
                loadPatients();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid age.");
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // DELETE PATIENT
    private void deletePatient() {

        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please select a patient from the table.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this patient?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM patients WHERE patient_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, Integer.parseInt(idField.getText()));

            int rows = pst.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                    "Patient deleted successfully!");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Patient record not found.");
            }

            clearFields();
            loadPatients();

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // SEARCH PATIENT
    private void searchPatient() {

        String search = searchField.getText().trim();

        if (search.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a patient name to search.");
            return;
        }

        model.setRowCount(0);

        String sql = "SELECT * FROM patients WHERE name LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, "%" + search + "%");

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("patient_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("disease")
                    });
                }
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                    "No patient found.");
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // LOAD ALL PATIENTS
    private void loadPatients() {

        model.setRowCount(0);

        String sql = "SELECT * FROM patients ORDER BY patient_id DESC";

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("patient_id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getString("disease")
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
        ageField.setText("");
        genderField.setText("");
        diseaseField.setText("");
        searchField.setText("");

        patientTable.clearSelection();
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
            new PatientManagement().setVisible(true)
        );
    }
}
