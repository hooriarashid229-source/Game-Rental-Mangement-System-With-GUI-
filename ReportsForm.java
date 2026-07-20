package com.gamerental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReportsForm extends JFrame {
    JTable invoiceTable, summaryTable;
    DefaultTableModel invoiceModel, summaryModel;

    public ReportsForm() {
        setTitle("Reports");
        setSize(1100, 600);
        AppTheme.styleWindowBackground(this);
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(AppTheme.BG_PANEL);
        tabs.setForeground(Color.WHITE);

        // Tab 1: Invoice Dataset
        invoiceModel = new DefaultTableModel(new String[]{
                "RentalID","Customer","Staff","Game","Genre","Platform","RentalDate","Days","Total","Status"
        }, 0);
        invoiceTable = new JTable(invoiceModel);
        AppTheme.styleTable(invoiceTable);
        tabs.addTab("Rental Invoices", new JScrollPane(invoiceTable));

        // Tab 2: Financial Summary
        summaryModel = new DefaultTableModel(new String[]{
                "Total Orders","Total Earnings","Fines Collected","Avg Bill","Highest Bill"
        }, 0);
        summaryTable = new JTable(summaryModel);
        AppTheme.styleTable(summaryTable);
        tabs.addTab("Financial Dashboard", new JScrollPane(summaryTable));

        add(tabs, BorderLayout.CENTER);

        JButton refreshBtn = AppTheme.gradientButton("Refresh Reports");

        refreshBtn.addActionListener(e -> { loadInvoiceReport(); loadFinancialSummary(); });
        add(refreshBtn, BorderLayout.SOUTH);

        loadInvoiceReport();
        loadFinancialSummary();

        setVisible(true);
    }

    void loadInvoiceReport() {
        invoiceModel.setRowCount(0);
        String sql = "SELECT r.RentalID, c.FullName, s.FirstName || ' ' || s.LastName, g.Title, " +
                "gn.GenreName, p.PlatformName, r.RentalDate, rd.RentalDays, r.TotalAmount, r.Status " +
                "FROM Rentals r " +
                "JOIN Customers c ON r.CustomerID = c.CustomerID " +
                "JOIN Staff s ON r.StaffID = s.StaffID " +
                "JOIN RentalDetails rd ON r.RentalID = rd.RentalID " +
                "JOIN Games g ON rd.GameID = g.GameID " +
                "JOIN Genres gn ON g.GenreID = gn.GenreID " +
                "JOIN Platforms p ON g.PlatformID = p.PlatformID " +
                "ORDER BY r.RentalID";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                invoiceModel.addRow(new Object[]{
                        rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getString(5), rs.getString(6), rs.getDate(7), rs.getInt(8),
                        rs.getDouble(9), rs.getString(10)
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    void loadFinancialSummary() {
        summaryModel.setRowCount(0);
        String sql = "SELECT COUNT(RentalID) AS Total_Orders, SUM(TotalAmount) AS Total_Earning, " +
                "(SELECT COALESCE(SUM(FineAmount),0) FROM Fines WHERE FineStatus='Paid') AS Fines_Collected, " +
                "ROUND(AVG(TotalAmount),2) AS Avg_Bill, MAX(TotalAmount) AS Highest_Bill FROM Rentals";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                summaryModel.addRow(new Object[]{
                        rs.getInt(1), rs.getDouble(2), rs.getDouble(3), rs.getDouble(4), rs.getDouble(5)
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void main(String[] args) {
        AppTheme.init();
        new ReportsForm();
    }
}