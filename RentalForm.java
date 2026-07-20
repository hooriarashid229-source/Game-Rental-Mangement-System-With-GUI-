package com.gamerental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RentalForm extends JFrame {
    JComboBox<String> customerBox, staffBox, gameBox;
    JTextField daysField;
    JTable table;
    DefaultTableModel model;
    int selectedRentalID = -1;

    public RentalForm() {
        setTitle("Rental Transactions");
        setSize(950, 550);
        AppTheme.styleWindowBackground(this);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        AppTheme.stylePanelBackground(formPanel);
        customerBox = new JComboBox<>();
        staffBox = new JComboBox<>();
        gameBox = new JComboBox<>();
        daysField = new JTextField();

        AppTheme.styleField(customerBox);
        AppTheme.styleField(staffBox);
        AppTheme.styleField(gameBox);
        AppTheme.styleField(daysField);

        formPanel.add(new JLabel("Customer:")); formPanel.add(customerBox);
        formPanel.add(new JLabel("Staff:")); formPanel.add(staffBox);
        formPanel.add(new JLabel("Game:")); formPanel.add(gameBox);
        formPanel.add(new JLabel("Rental Days:")); formPanel.add(daysField);

        JPanel btnPanel = new JPanel();
        AppTheme.stylePanelBackground(btnPanel);
        JButton rentBtn = AppTheme.gradientButton("Rent Game");
        JButton returnBtn = AppTheme.gradientButton("Mark as Returned");
        JButton refreshBtn = new JButton("Refresh List");
        btnPanel.add(rentBtn); btnPanel.add(returnBtn); btnPanel.add(refreshBtn);

        model = new DefaultTableModel(new String[]{"RentalID","Customer","Staff","RentalDate","TotalAmount","Status"}, 0);
        table = new JTable(model);
        AppTheme.styleTable(table);

        add(formPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        loadCustomers();
        loadStaff();
        loadGames();
        loadRentals();

        rentBtn.addActionListener(e -> rentGame());
        returnBtn.addActionListener(e -> markReturned());
        refreshBtn.addActionListener(e -> loadRentals());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) selectedRentalID = (int) model.getValueAt(row, 0);
        });

        setVisible(true);
    }

    void loadCustomers() {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT CustomerID, FullName FROM Customers ORDER BY CustomerID")) {
            while (rs.next()) customerBox.addItem(rs.getInt(1) + " - " + rs.getString(2));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    void loadStaff() {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT StaffID, FirstName, LastName FROM Staff ORDER BY StaffID")) {
            while (rs.next()) staffBox.addItem(rs.getInt(1) + " - " + rs.getString(2) + " " + rs.getString(3));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    void loadGames() {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT GameID, Title, StockQuantity FROM Games ORDER BY GameID")) {
            while (rs.next()) gameBox.addItem(rs.getInt(1) + " - " + rs.getString(2) + " (Stock: " + rs.getInt(3) + ")");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    void loadRentals() {
        model.setRowCount(0);
        String sql = "SELECT r.RentalID, c.FullName, s.FirstName || ' ' || s.LastName, r.RentalDate, r.TotalAmount, r.Status " +
                "FROM Rentals r JOIN Customers c ON r.CustomerID=c.CustomerID " +
                "JOIN Staff s ON r.StaffID=s.StaffID ORDER BY r.RentalID";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getDate(4), rs.getDouble(5), rs.getString(6)
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    int extractID(JComboBox<String> box) {
        String val = (String) box.getSelectedItem();
        return val == null ? 0 : Integer.parseInt(val.split(" - ")[0]);
    }

    void rentGame() {
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall("CALL RentGame(?,?,?,?)")) {
            cs.setInt(1, extractID(customerBox));
            cs.setInt(2, extractID(staffBox));
            cs.setInt(3, extractID(gameBox));
            cs.setInt(4, Integer.parseInt(daysField.getText()));
            cs.execute();
            JOptionPane.showMessageDialog(this, "Game Rented Successfully!");
            loadRentals();
            gameBox.removeAllItems();
            loadGames();
            daysField.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void markReturned() {
        if (selectedRentalID == -1) { JOptionPane.showMessageDialog(this, "Select a rental first"); return; }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE Rentals SET Status='Returned', ReturnDate=CURRENT_DATE WHERE RentalID=?")) {
            ps.setInt(1, selectedRentalID);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Marked as Returned! Stock Restored.");
            loadRentals();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        AppTheme.init();
        new RentalForm();
    }
}