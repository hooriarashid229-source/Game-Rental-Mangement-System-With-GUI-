package com.gamerental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class JoinViewForm extends JFrame {
    JComboBox<String> comboBox;
    JTable table;
    DefaultTableModel model;

    public JoinViewForm() {
        setTitle("Combined Table View (JOIN)");
        setSize(900, 500);
        AppTheme.styleWindowBackground(this);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        AppTheme.stylePanelBackground(topPanel);

        comboBox = new JComboBox<>(new String[]{
                "Games + Genres",
                "Games + Platforms",
                "Customers + Rentals",
                "Staff + Rentals"
        });
        AppTheme.styleField(comboBox);

        JButton viewBtn = AppTheme.gradientButton("View Combined Data");

        topPanel.add(new JLabel("Select Combination: "));
        topPanel.add(comboBox);
        topPanel.add(viewBtn);

        model = new DefaultTableModel();
        table = new JTable(model);
        AppTheme.styleTable(table);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        viewBtn.addActionListener(e -> loadJoinData());

        setVisible(true);
    }

    void loadJoinData() {
        String choice = (String) comboBox.getSelectedItem();
        String sql;
        String[] columnNames;

        if (choice.equals("Games + Genres")) {
            sql = "SELECT g.GameID, g.Title, gn.GenreName " +
                    "FROM Games g JOIN Genres gn ON g.GenreID = gn.GenreID";
            columnNames = new String[]{"GameID", "Title", "Genre"};

        } else if (choice.equals("Games + Platforms")) {
            sql = "SELECT g.GameID, g.Title, p.PlatformName " +
                    "FROM Games g JOIN Platforms p ON g.PlatformID = p.PlatformID";
            columnNames = new String[]{"GameID", "Title", "Platform"};

        } else if (choice.equals("Customers + Rentals")) {
            sql = "SELECT c.CustomerID, c.FullName, r.RentalID, r.RentalDate, r.TotalAmount " +
                    "FROM Customers c JOIN Rentals r ON c.CustomerID = r.CustomerID";
            columnNames = new String[]{"CustomerID", "FullName", "RentalID", "RentalDate", "TotalAmount"};

        } else {
            sql = "SELECT s.StaffID, s.FirstName, s.LastName, r.RentalID, r.TotalAmount " +
                    "FROM Staff s JOIN Rentals r ON s.StaffID = r.StaffID";
            columnNames = new String[]{"StaffID", "FirstName", "LastName", "RentalID", "TotalAmount"};
        }

        model.setRowCount(0);
        model.setColumnIdentifiers(columnNames);

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            int colCount = columnNames.length;
            while (rs.next()) {
                Object[] row = new Object[colCount];
                for (int i = 0; i < colCount; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        AppTheme.init();
        new JoinViewForm();
    }
}