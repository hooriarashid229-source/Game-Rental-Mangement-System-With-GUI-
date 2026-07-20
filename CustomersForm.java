package com.gamerental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CustomersForm extends JFrame {
    JTextField nameField, emailField, phoneField;
    JTable table;
    DefaultTableModel model;
    int selectedCustomerID = -1;


    public CustomersForm() {
        setTitle("Customers Management");
        setSize(800, 500);
        AppTheme.styleWindowBackground(this);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        AppTheme.stylePanelBackground(formPanel);
        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        AppTheme.styleField(nameField);
        AppTheme.styleField(emailField);
        AppTheme.styleField(phoneField);

        formPanel.add(new JLabel("Full Name:")); formPanel.add(nameField);
        formPanel.add(new JLabel("Email:")); formPanel.add(emailField);
        formPanel.add(new JLabel("Phone:")); formPanel.add(phoneField);

        JPanel btnPanel = new JPanel();
        AppTheme.stylePanelBackground(btnPanel);
        JButton addBtn = AppTheme.gradientButton("Add");
        JButton updateBtn = AppTheme.gradientButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JTextField searchField = new JTextField(15);
        AppTheme.styleField(searchField);
        JButton searchBtn = new JButton("Search");
        AppTheme.colorDanger(deleteBtn);

        btnPanel.add(addBtn); btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn); btnPanel.add(clearBtn);
        btnPanel.add(new JLabel("  Search Name:"));
        btnPanel.add(searchField); btnPanel.add(searchBtn);

        model = new DefaultTableModel(new String[]{"ID","Full Name","Email","Phone","Join Date"}, 0);
        table = new JTable(model);
        AppTheme.styleTable(table);

        add(formPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        loadCustomers();

        addBtn.addActionListener(e -> addCustomer());
        updateBtn.addActionListener(e -> updateCustomer());
        deleteBtn.addActionListener(e -> deleteCustomer());
        clearBtn.addActionListener(e -> clearFields());
        searchBtn.addActionListener(e -> searchCustomers(searchField.getText()));

        table.getSelectionModel().addListSelectionListener(e -> fillFieldsFromSelection());

        setVisible(true);
    }

    void loadCustomers() {
        model.setRowCount(0);
        String sql = "SELECT CustomerID, FullName, Email, Phone, JoinDate FROM Customers ORDER BY CustomerID";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getDate(5)
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    void searchCustomers(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT CustomerID, FullName, Email, Phone, JoinDate FROM Customers WHERE FullName ILIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getDate(5)
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    void addCustomer() {
        String sql = "INSERT INTO Customers (FullName, Email, Phone) VALUES (?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nameField.getText());
            ps.setString(2, emailField.getText());
            ps.setString(3, phoneField.getText());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer Added!");
            loadCustomers();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void updateCustomer() {
        if (selectedCustomerID == -1) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        String sql = "UPDATE Customers SET FullName=?, Email=?, Phone=? WHERE CustomerID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nameField.getText());
            ps.setString(2, emailField.getText());
            ps.setString(3, phoneField.getText());
            ps.setInt(4, selectedCustomerID);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer Updated!");
            loadCustomers();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void deleteCustomer() {
        if (selectedCustomerID == -1) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM Customers WHERE CustomerID=?")) {
            ps.setInt(1, selectedCustomerID);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer Deleted!");
            loadCustomers();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void fillFieldsFromSelection() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            selectedCustomerID = (int) model.getValueAt(row, 0);
            nameField.setText(model.getValueAt(row, 1).toString());
            emailField.setText(model.getValueAt(row, 2) == null ? "" : model.getValueAt(row, 2).toString());
            phoneField.setText(model.getValueAt(row, 3) == null ? "" : model.getValueAt(row, 3).toString());
        }
    }

    void clearFields() {
        nameField.setText(""); emailField.setText(""); phoneField.setText("");
        selectedCustomerID = -1;
        table.clearSelection();
    }

    public static void main(String[] args) {
        new CustomersForm();
    }
}
