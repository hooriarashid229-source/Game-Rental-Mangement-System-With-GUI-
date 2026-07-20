package com.gamerental;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PaymentsForm extends JFrame {
    JComboBox<String> rentalBox;
    JTextField amountField;
    JComboBox<String> methodBox;
    JTable table;
    DefaultTableModel model;
    int selectedPaymentID = -1;

    public PaymentsForm() {
        setTitle("Payments Management");
        setSize(900, 500);
        AppTheme.styleWindowBackground(this);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        AppTheme.stylePanelBackground(formPanel);
        rentalBox = new JComboBox<>();
        amountField = new JTextField();
        methodBox = new JComboBox<>(new String[]{"Cash", "Card", "Online"});

        AppTheme.styleField(rentalBox);
        AppTheme.styleField(amountField);
        AppTheme.styleField(methodBox);

        formPanel.add(new JLabel("Rental:")); formPanel.add(rentalBox);
        formPanel.add(new JLabel("Amount Paid:")); formPanel.add(amountField);
        formPanel.add(new JLabel("Payment Method:")); formPanel.add(methodBox);
        formPanel.add(new JLabel(""));

        JPanel btnPanel = new JPanel();
        AppTheme.stylePanelBackground(btnPanel);
        JButton addBtn = AppTheme.gradientButton("Add");
        JButton updateBtn = AppTheme.gradientButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JTextField searchField = new JTextField(10);
        AppTheme.styleField(searchField);
        JButton searchBtn = new JButton("Search by RentalID");

        AppTheme.colorDanger(deleteBtn);

        btnPanel.add(addBtn); btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn); btnPanel.add(clearBtn);
        btnPanel.add(new JLabel("  RentalID:"));
        btnPanel.add(searchField); btnPanel.add(searchBtn);

        model = new DefaultTableModel(new String[]{"PaymentID","RentalID","PaymentDate","AmountPaid","Method"}, 0);
        table = new JTable(model);
        AppTheme.styleTable(table);

        add(formPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        loadRentals();
        loadPayments();

        addBtn.addActionListener(e -> addPayment());
        updateBtn.addActionListener(e -> updatePayment());
        deleteBtn.addActionListener(e -> deletePayment());
        clearBtn.addActionListener(e -> clearFields());
        searchBtn.addActionListener(e -> searchPayments(searchField.getText()));

        table.getSelectionModel().addListSelectionListener(e -> fillFieldsFromSelection());

        setVisible(true);
    }

    void loadRentals() {
        rentalBox.removeAllItems();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT RentalID, TotalAmount FROM Rentals ORDER BY RentalID")) {
            while (rs.next()) {
                rentalBox.addItem(rs.getInt(1) + " - Total: " + rs.getDouble(2));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    void loadPayments() {
        model.setRowCount(0);
        String sql = "SELECT PaymentID, RentalID, PaymentDate, AmountPaid, PaymentMethod FROM Payments ORDER BY PaymentID";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1), rs.getInt(2), rs.getDate(3), rs.getDouble(4), rs.getString(5)
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    void searchPayments(String rentalIdStr) {
        model.setRowCount(0);
        String sql = "SELECT PaymentID, RentalID, PaymentDate, AmountPaid, PaymentMethod FROM Payments WHERE RentalID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(rentalIdStr.trim()));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1), rs.getInt(2), rs.getDate(3), rs.getDouble(4), rs.getString(5)
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enter a valid RentalID");
        }
    }

    int extractRentalID() {
        String val = (String) rentalBox.getSelectedItem();
        return val == null ? 0 : Integer.parseInt(val.split(" - ")[0]);
    }

    void addPayment() {
        String sql = "INSERT INTO Payments (RentalID, AmountPaid, PaymentMethod) VALUES (?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, extractRentalID());
            ps.setDouble(2, Double.parseDouble(amountField.getText()));
            ps.setString(3, (String) methodBox.getSelectedItem());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Payment Added!");
            loadPayments();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void updatePayment() {
        if (selectedPaymentID == -1) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        String sql = "UPDATE Payments SET RentalID=?, AmountPaid=?, PaymentMethod=? WHERE PaymentID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, extractRentalID());
            ps.setDouble(2, Double.parseDouble(amountField.getText()));
            ps.setString(3, (String) methodBox.getSelectedItem());
            ps.setInt(4, selectedPaymentID);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Payment Updated!");
            loadPayments();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void deletePayment() {
        if (selectedPaymentID == -1) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM Payments WHERE PaymentID=?")) {
            ps.setInt(1, selectedPaymentID);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Payment Deleted!");
            loadPayments();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void fillFieldsFromSelection() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            selectedPaymentID = (int) model.getValueAt(row, 0);
            amountField.setText(model.getValueAt(row, 3).toString());
            methodBox.setSelectedItem(model.getValueAt(row, 4).toString());
        }
    }

    void clearFields() {
        amountField.setText("");
        methodBox.setSelectedIndex(0);
        selectedPaymentID = -1;
        table.clearSelection();
    }

    public static void main(String[] args) {
        AppTheme.init();
        new PaymentsForm();
    }
}