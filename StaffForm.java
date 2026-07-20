package com.gamerental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StaffForm extends JFrame {
    JTextField firstNameField, lastNameField, emailField;
    JComboBox<String> roleBox;
    JTable table;
    DefaultTableModel model;
    int selectedStaffID = -1;

    public StaffForm() {
        setTitle("Staff Management");
        setSize(850, 500);
        AppTheme.styleWindowBackground(this);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        AppTheme.stylePanelBackground(formPanel);
        firstNameField = new JTextField();
        lastNameField = new JTextField();
        emailField = new JTextField();
        roleBox = new JComboBox<>(new String[]{"Cashier", "Manager", "Supervisor"});

        AppTheme.styleField(firstNameField);
        AppTheme.styleField(lastNameField);
        AppTheme.styleField(emailField);
        AppTheme.styleField(roleBox);

        formPanel.add(new JLabel("First Name:")); formPanel.add(firstNameField);
        formPanel.add(new JLabel("Last Name:")); formPanel.add(lastNameField);
        formPanel.add(new JLabel("Email:")); formPanel.add(emailField);
        formPanel.add(new JLabel("Role:")); formPanel.add(roleBox);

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

        model = new DefaultTableModel(new String[]{"ID","First Name","Last Name","Email","Role"}, 0);
        table = new JTable(model);
        AppTheme.styleTable(table);

        add(formPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        loadStaff();

        addBtn.addActionListener(e -> addStaff());
        updateBtn.addActionListener(e -> updateStaff());
        deleteBtn.addActionListener(e -> deleteStaff());
        clearBtn.addActionListener(e -> clearFields());
        searchBtn.addActionListener(e -> searchStaff(searchField.getText()));

        table.getSelectionModel().addListSelectionListener(e -> fillFieldsFromSelection());

        setVisible(true);
    }

    void loadStaff() {
        model.setRowCount(0);
        String sql = "SELECT StaffID, FirstName, LastName, Email, Role FROM Staff ORDER BY StaffID";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5)
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    void searchStaff(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT StaffID, FirstName, LastName, Email, Role FROM Staff WHERE FirstName ILIKE ? OR LastName ILIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5)
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    void addStaff() {
        String sql = "INSERT INTO Staff (FirstName, LastName, Email, Role) VALUES (?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstNameField.getText());
            ps.setString(2, lastNameField.getText());
            ps.setString(3, emailField.getText());
            ps.setString(4, (String) roleBox.getSelectedItem());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Staff Added!");
            loadStaff();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void updateStaff() {
        if (selectedStaffID == -1) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        String sql = "UPDATE Staff SET FirstName=?, LastName=?, Email=?, Role=? WHERE StaffID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstNameField.getText());
            ps.setString(2, lastNameField.getText());
            ps.setString(3, emailField.getText());
            ps.setString(4, (String) roleBox.getSelectedItem());
            ps.setInt(5, selectedStaffID);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Staff Updated!");
            loadStaff();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void deleteStaff() {
        if (selectedStaffID == -1) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM Staff WHERE StaffID=?")) {
            ps.setInt(1, selectedStaffID);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Staff Deleted!");
            loadStaff();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void fillFieldsFromSelection() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            selectedStaffID = (int) model.getValueAt(row, 0);
            firstNameField.setText(model.getValueAt(row, 1).toString());
            lastNameField.setText(model.getValueAt(row, 2).toString());
            emailField.setText(model.getValueAt(row, 3) == null ? "" : model.getValueAt(row, 3).toString());
            roleBox.setSelectedItem(model.getValueAt(row, 4).toString());
        }
    }

    void clearFields() {
        firstNameField.setText(""); lastNameField.setText(""); emailField.setText("");
        roleBox.setSelectedIndex(0);
        selectedStaffID = -1;
        table.clearSelection();
    }

    public static void main(String[] args) {
        AppTheme.init();
        new StaffForm();
    }
}