
package com.hospital.gui;

import com.hospital.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BillingManagement extends JFrame {

    private JComboBox<String> patientBox, paidBox;
    private JTextField descriptionField, amountField, searchField;
    private JTable billTable;
    private DefaultTableModel model;

    public BillingManagement() {

        setTitle("Hospital Management - Billing Management");
        setSize(1100, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Billing Management");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        mainPanel.add(heading, BorderLayout.NORTH);

        // BILL FORM
        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));

        patientBox = new JComboBox<>();
        descriptionField = new JTextField();
        amountField = new JTextField();

        paidBox = new JComboBox<>(
            new String[]{"Unpaid", "Paid"}
        );

        searchField = new JTextField();

        form.add(new JLabel("Select Patient:"));
        form.add(patientBox);

        form.add(new JLabel("Bill Description:"));
        form.add(descriptionField);

        form.add(new JLabel("Amount:"));
        form.add(amountField);

        form.add(new JLabel("Payment Status:"));
        form.add(paidBox);

        form.add(new JLabel("Search Patient Name:"));
        form.add(searchField);

        // BUTTONS
        JButton addButton = new JButton("Add Bill");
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

        // BILL TABLE
        model = new DefaultTableModel(
            new String[]{
                "Bill ID", "Patient", "Description",
                "Amount", "Payment Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        billTable = new JTable(model);
        billTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        mainPanel.add(
            new JScrollPane(billTable),
            BorderLayout.SOUTH
        );

        add(mainPanel);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addBill());
        updateButton.addActionListener(e -> updateBill());
        deleteButton.addActionListener(e -> deleteBill());
        searchButton.addActionListener(e -> searchBill());
        refreshButton.addActionListener(e -> loadBills());
        clearButton.addActionListener(e -> clearFields());

        // SELECT TABLE ROW
        billTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && billTable.getSelectedRow() != -1) {

                int row = billTable.getSelectedRow();

                selectPatient(model.getValueAt(row, 1).toString());

                descriptionField.setText(
                    model.getValueAt(row, 2).toString()
                );

                amountField.setText(
                    model.getValueAt(row, 3).toString()
                );

                paidBox.setSelectedItem(
                    model.getValueAt(row, 4).toString()
                );
            }
        });

        loadPatients();
        loadBills();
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

    // GET PATIENT ID
    private int getPatientId() {

        Object selected = patientBox.getSelectedItem();

        if (selected == null) {
            return -1;
        }

        return Integer.parseInt(selected.toString().split(" - ")[0]);
    }

    // SELECT PATIENT
    private void selectPatient(String name) {

        for (int i = 0; i < patientBox.getItemCount(); i++) {

            if (patientBox.getItemAt(i).endsWith(" - " + name)) {
                patientBox.setSelectedIndex(i);
                return;
            }
        }
    }

    // ADD BILL
    private void addBill() {

        if (patientBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                "Please add a patient first.");
            return;
        }

        try {

            int patientId = getPatientId();
            String description = descriptionField.getText().trim();
            double amount = Double.parseDouble(amountField.getText().trim());

            if (description.isEmpty() || amount <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Enter a description and an amount greater than zero.");
                return;
            }

            String sql = "INSERT INTO bills "
                + "(patient_id, description, amount, paid) "
                + "VALUES (?, ?, ?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, patientId);
                pst.setString(2, description);
                pst.setDouble(3, amount);
                pst.setBoolean(4,
                    paidBox.getSelectedItem().equals("Paid"));

                pst.executeUpdate();

                JOptionPane.showMessageDialog(this,
                    "Bill added successfully!");

                clearFields();
                loadBills();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid amount.");
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // UPDATE BILL
    private void updateBill() {

        int row = billTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a bill from the table.");
            return;
        }

        if (patientBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a patient.");
            return;
        }

        try {

            int billId = Integer.parseInt(
                model.getValueAt(row, 0).toString()
            );

            String description = descriptionField.getText().trim();
            double amount = Double.parseDouble(amountField.getText().trim());

            if (description.isEmpty() || amount <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Enter a description and an amount greater than zero.");
                return;
            }

            String sql = "UPDATE bills SET patient_id=?, description=?, "
                + "amount=?, paid=? WHERE bill_id=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, getPatientId());
                pst.setString(2, description);
                pst.setDouble(3, amount);
                pst.setBoolean(4,
                    paidBox.getSelectedItem().equals("Paid"));
                pst.setInt(5, billId);

                pst.executeUpdate();

                JOptionPane.showMessageDialog(this,
                    "Bill updated successfully!");

                clearFields();
                loadBills();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid amount.");
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // DELETE BILL
    private void deleteBill() {

        int row = billTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a bill.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this bill?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int billId = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        String sql = "DELETE FROM bills WHERE bill_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, billId);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Bill deleted successfully!");

            clearFields();
            loadBills();

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // SEARCH BILL
    private void searchBill() {

        String search = searchField.getText().trim();

        if (search.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a patient name.");
            return;
        }

        model.setRowCount(0);

        String sql = "SELECT b.bill_id, p.name AS patient_name, "
            + "b.description, b.amount, b.paid "
            + "FROM bills b "
            + "JOIN patients p ON b.patient_id=p.patient_id "
            + "WHERE p.name LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, "%" + search + "%");

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    addBillRow(rs);
                }
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this,
                    "No bill found.");
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // LOAD ALL BILLS
    private void loadBills() {

        model.setRowCount(0);

        String sql = "SELECT b.bill_id, p.name AS patient_name, "
            + "b.description, b.amount, b.paid "
            + "FROM bills b "
            + "JOIN patients p ON b.patient_id=p.patient_id "
            + "ORDER BY b.bill_id DESC";

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                addBillRow(rs);
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // ADD TABLE ROW
    private void addBillRow(ResultSet rs) throws SQLException {

        model.addRow(new Object[]{
            rs.getInt("bill_id"),
            rs.getString("patient_name"),
            rs.getString("description"),
            rs.getDouble("amount"),
            rs.getBoolean("paid") ? "Paid" : "Unpaid"
        });
    }

    // CLEAR FIELDS
    private void clearFields() {

        if (patientBox.getItemCount() > 0) {
            patientBox.setSelectedIndex(0);
        }

        descriptionField.setText("");
        amountField.setText("");
        paidBox.setSelectedIndex(0);
        searchField.setText("");

        billTable.clearSelection();
    }

    // DATABASE ERROR
    private void showDatabaseError(SQLException e) {

        JOptionPane.showMessageDialog(this,
            "Database Error: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
        );

        e.printStackTrace();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new BillingManagement().setVisible(true)
        );
    }
}
