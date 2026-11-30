
package com.hospital.gui;

import com.hospital.DBConnection;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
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
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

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

        // Select Doctor From Table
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

    // DATABASE CONNECTION
    private Connection getDatabaseConnection() {

        Connection con = DBConnection.getConnection();

        if (con == null) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to connect to the database. Please check MySQL.",
                "Database Connection Error",
                JOptionPane.ERROR_MESSAGE
            );
        }

        return con;
    }

    // VALIDATE DOCTOR NAME
    private boolean isValidName(String name) {

        if (name == null || name.trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Doctor name cannot be empty."
            );

            return false;
        }

        return true;
    }

    // VALIDATE CONSULTATION FEE
    private BigDecimal getValidFee(String feeText) {

        try {

            BigDecimal fee = new BigDecimal(feeText.trim());

            if (fee.compareTo(BigDecimal.ZERO) < 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Consultation fee cannot be negative."
                );

                return null;
            }

            if (fee.scale() > 2 || fee.precision() > 10) {

                JOptionPane.showMessageDialog(
                    this,
                    "Enter a fee with up to 2 decimal places."
                );

                return null;
            }

            return fee;

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid numeric consultation fee."
            );

            return null;
        }
    }

    // ADD DOCTOR
    private void addDoctor() {

        String name = nameField.getText().trim();
        String specialization = specializationField.getText().trim();

        if (!isValidName(name)) {
            return;
        }

        BigDecimal fee = getValidFee(feeField.getText());

        if (fee == null) {
            return;
        }

        String sql = "INSERT INTO doctors "
                + "(name, specialization, fee) VALUES (?, ?, ?)";

        Connection con = getDatabaseConnection();

        if (con == null) {
            return;
        }

        try (con;
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, name);
            pst.setString(2, specialization);
            pst.setBigDecimal(3, fee);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Doctor added successfully!"
            );

            clearFields();
            loadDoctors();

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // UPDATE DOCTOR
    private void updateDoctor() {

        if (idField.getText().isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a doctor from the table."
            );

            return;
        }

        String name = nameField.getText().trim();
        String specialization = specializationField.getText().trim();

        if (!isValidName(name)) {
            return;
        }

        BigDecimal fee = getValidFee(feeField.getText());

        if (fee == null) {
            return;
        }

        String sql = "UPDATE doctors SET name=?, "
                + "specialization=?, fee=? WHERE doctor_id=?";

        Connection con = getDatabaseConnection();

        if (con == null) {
            return;
        }

        try (con;
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, name);
            pst.setString(2, specialization);
            pst.setBigDecimal(3, fee);
            pst.setInt(4, Integer.parseInt(idField.getText()));

            int rows = pst.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Doctor updated successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Doctor record not found."
                );
            }

            clearFields();
            loadDoctors();

        } catch (SQLException | NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to update doctor: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // DELETE DOCTOR
    private void deleteDoctor() {

        if (idField.getText().isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a doctor from the table."
            );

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

        Connection con = getDatabaseConnection();

        if (con == null) {
            return;
        }

        try (con;
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, Integer.parseInt(idField.getText()));

            int rows = pst.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Doctor deleted successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Doctor record not found."
                );
            }

            clearFields();
            loadDoctors();

        } catch (SQLException | NumberFormatException e) {

            if (e instanceof SQLException
                    && "23000".equals(((SQLException) e).getSQLState())) {

                JOptionPane.showMessageDialog(
                    this,
                    "This doctor cannot be deleted because appointments "
                    + "are linked to this doctor.",
                    "Delete Restricted",
                    JOptionPane.WARNING_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Unable to delete doctor: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // SEARCH DOCTOR
    private void searchDoctor() {

        String search = searchField.getText().trim();

        if (search.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a doctor name to search."
            );

            return;
        }

        String sql = "SELECT doctor_id, name, specialization, fee "
                + "FROM doctors WHERE name LIKE ? ORDER BY doctor_id DESC";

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
                        rs.getInt("doctor_id"),
                        rs.getString("name"),
                        rs.getString("specialization"),
                        rs.getBigDecimal("fee")
                    });
                }
            }

            model.setRowCount(0);

            for (Object[] row : results) {
                model.addRow(row);
            }

            if (results.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "No doctor found."
                );
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // LOAD ALL DOCTORS
    private void loadDoctors() {

        String sql = "SELECT doctor_id, name, specialization, fee "
                + "FROM doctors ORDER BY doctor_id DESC";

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
                    rs.getInt("doctor_id"),
                    rs.getString("name"),
                    rs.getString("specialization"),
                    rs.getBigDecimal("fee")
                });
            }

            model.setRowCount(0);

            for (Object[] row : results) {
                model.addRow(row);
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
            new DoctorManagement().setVisible(true);
        });
    }
}
