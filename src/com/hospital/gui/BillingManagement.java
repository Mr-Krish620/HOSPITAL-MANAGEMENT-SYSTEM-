
package com.hospital.gui;

import com.hospital.DBConnection;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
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
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel("Billing Management");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        mainPanel.add(heading, BorderLayout.NORTH);

        // BILL FORM
        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));

        patientBox = new JComboBox<>();
        descriptionField = new JTextField();
        amountField = new JTextField();
        amountField.setToolTipText("Enter amount, e.g. 1500.00");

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
        refreshButton.addActionListener(e -> refreshData());
        clearButton.addActionListener(e -> clearFields());

        // SELECT TABLE ROW
        billTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && billTable.getSelectedRow() != -1) {

                int row = billTable.getSelectedRow();

                selectPatient(
                    model.getValueAt(row, 1).toString()
                );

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

    // GET PATIENT ID
    private int getPatientId() {

        Object selected = patientBox.getSelectedItem();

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

    // SELECT PATIENT
    private void selectPatient(String name) {

        for (int i = 0; i < patientBox.getItemCount(); i++) {

            if (patientBox.getItemAt(i).endsWith(" - " + name)) {
                patientBox.setSelectedIndex(i);
                return;
            }
        }
    }

    // VALIDATE DESCRIPTION
    private boolean validateDescription() {

        String description = descriptionField.getText().trim();

        if (description.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Bill description cannot be empty."
            );

            return false;
        }

        return true;
    }

    // VALIDATE AND GET AMOUNT
    private BigDecimal getValidAmount() {

        try {

            String amountText = amountField.getText().trim();

            if (amountText.isEmpty()) {
                throw new NumberFormatException();
            }

            BigDecimal amount = new BigDecimal(amountText);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Amount must be greater than zero."
                );

                return null;
            }

            // Accept up to two decimal places
            amount = amount.setScale(2, RoundingMode.UNNECESSARY);

            return amount;

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid numeric amount."
            );

            return null;

        } catch (ArithmeticException e) {

            JOptionPane.showMessageDialog(
                this,
                "Amount cannot contain more than two decimal places."
            );

            return null;
        }
    }

    // VALIDATE PATIENT
    private boolean validatePatient() {

        if (patientBox.getSelectedItem() == null
                || getPatientId() == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please add or select a valid patient first."
            );

            return false;
        }

        return true;
    }

    // ADD BILL
    private void addBill() {

        if (!validatePatient() || !validateDescription()) {
            return;
        }

        BigDecimal amount = getValidAmount();

        if (amount == null) {
            return;
        }

        String sql = "INSERT INTO bills "
            + "(patient_id, description, amount, paid) "
            + "VALUES (?, ?, ?, ?)";

        Connection con = getDatabaseConnection();

        if (con == null) {
            return;
        }

        try (con;
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, getPatientId());
            pst.setString(2, descriptionField.getText().trim());
            pst.setBigDecimal(3, amount);
            pst.setBoolean(
                4,
                "Paid".equals(paidBox.getSelectedItem())
            );

            pst.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Bill added successfully!"
            );

            clearFields();
            loadBills();

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // UPDATE BILL
    private void updateBill() {

        int row = billTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a bill from the table."
            );

            return;
        }

        if (!validatePatient() || !validateDescription()) {
            return;
        }

        BigDecimal amount = getValidAmount();

        if (amount == null) {
            return;
        }

        int billId = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        String sql = "UPDATE bills SET patient_id=?, "
            + "description=?, amount=?, paid=? WHERE bill_id=?";

        Connection con = getDatabaseConnection();

        if (con == null) {
            return;
        }

        try (con;
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, getPatientId());
            pst.setString(2, descriptionField.getText().trim());
            pst.setBigDecimal(3, amount);
            pst.setBoolean(
                4,
                "Paid".equals(paidBox.getSelectedItem())
            );
            pst.setInt(5, billId);

            int rows = pst.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Bill updated successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Bill record not found."
                );
            }

            clearFields();
            loadBills();

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // DELETE BILL
    private void deleteBill() {

        int row = billTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a bill from the table."
            );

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

        Connection con = getDatabaseConnection();

        if (con == null) {
            return;
        }

        try (con;
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, billId);

            int rows = pst.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Bill deleted successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Bill record not found."
                );
            }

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

            JOptionPane.showMessageDialog(
                this,
                "Please enter a patient name to search."
            );

            return;
        }

        String sql = "SELECT b.bill_id, p.name AS patient_name, "
            + "b.description, b.amount, b.paid "
            + "FROM bills b "
            + "JOIN patients p ON b.patient_id = p.patient_id "
            + "WHERE p.name LIKE ? "
            + "ORDER BY b.bill_id DESC";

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
                        rs.getInt("bill_id"),
                        rs.getString("patient_name"),
                        rs.getString("description"),
                        rs.getBigDecimal("amount"),
                        rs.getBoolean("paid") ? "Paid" : "Unpaid"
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
                    "No bill found for this patient."
                );
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // LOAD ALL BILLS
    private void loadBills() {

        String sql = "SELECT b.bill_id, p.name AS patient_name, "
            + "b.description, b.amount, b.paid "
            + "FROM bills b "
            + "JOIN patients p ON b.patient_id = p.patient_id "
            + "ORDER BY b.bill_id DESC";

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
                    rs.getInt("bill_id"),
                    rs.getString("patient_name"),
                    rs.getString("description"),
                    rs.getBigDecimal("amount"),
                    rs.getBoolean("paid") ? "Paid" : "Unpaid"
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

    // REFRESH DATA
    private void refreshData() {

        loadPatients();
        loadBills();

        JOptionPane.showMessageDialog(
            this,
            "Billing data refreshed successfully!"
        );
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
            new BillingManagement().setVisible(true);
        });
    }
}
