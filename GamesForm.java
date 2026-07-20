package com.gamerental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class GamesForm extends JFrame {
    JTextField titleField, rateField, stockField;
    JComboBox<String> genreBox, platformBox;
    JTable table;
    DefaultTableModel model;
    int selectedGameID = -1;



    public GamesForm() {
        setTitle("Games Management");
        setSize(900, 500);
        AppTheme.styleWindowBackground(this);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(2, 5, 5, 5));
        AppTheme.stylePanelBackground(formPanel);
        titleField = new JTextField();
        rateField = new JTextField();
        stockField = new JTextField();
        genreBox = new JComboBox<>();
        platformBox = new JComboBox<>();
        AppTheme.styleField(titleField);
        AppTheme.styleField(rateField);
        AppTheme.styleField(stockField);
        AppTheme.styleField(genreBox);
        AppTheme.styleField(platformBox);

        formPanel.add(new JLabel("Title:")); formPanel.add(titleField);
        formPanel.add(new JLabel("Genre:")); formPanel.add(genreBox);
        formPanel.add(new JLabel("Platform:")); formPanel.add(platformBox);
        formPanel.add(new JLabel("Rate:")); formPanel.add(rateField);
        formPanel.add(new JLabel("Stock:")); formPanel.add(stockField);

        JPanel btnPanel = new JPanel();
        AppTheme.stylePanelBackground(btnPanel);
        JButton addBtn = AppTheme.gradientButton("Add");
        JButton updateBtn = AppTheme.gradientButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JTextField searchField = new JTextField(15);
        JButton searchBtn = new JButton("Search");

        AppTheme.colorDanger(deleteBtn);

        btnPanel.add(addBtn); btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn); btnPanel.add(clearBtn);
        btnPanel.add(new JLabel("  Search Title:"));
        btnPanel.add(searchField); btnPanel.add(searchBtn);

        model = new DefaultTableModel(new String[]{"ID","Title","Genre","Platform","Rate","Stock"}, 0);
        table = new JTable(model);
        AppTheme.styleTable(table);

        add(formPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        loadGenres();
        loadPlatforms();
        loadGames();

        addBtn.addActionListener(e -> addGame());
        updateBtn.addActionListener(e -> updateGame());
        deleteBtn.addActionListener(e -> deleteGame());
        clearBtn.addActionListener(e -> clearFields());
        searchBtn.addActionListener(e -> searchGames(searchField.getText()));

        table.getSelectionModel().addListSelectionListener(e -> fillFieldsFromSelection());

        setVisible(true);
    }

    void loadGenres() {
        genreBox.removeAllItems();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT GenreID, GenreName FROM Genres ORDER BY GenreID")) {
            while (rs.next()) {
                genreBox.addItem(rs.getInt(1) + " - " + rs.getString(2));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    void loadPlatforms() {
        platformBox.removeAllItems();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT PlatformID, PlatformName FROM Platforms ORDER BY PlatformID")) {
            while (rs.next()) {
                platformBox.addItem(rs.getInt(1) + " - " + rs.getString(2));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    void loadGames() {
        model.setRowCount(0);
        String sql = "SELECT g.GameID, g.Title, gn.GenreName, p.PlatformName, g.RentalRate, g.StockQuantity " +
                "FROM Games g LEFT JOIN Genres gn ON g.GenreID=gn.GenreID " +
                "LEFT JOIN Platforms p ON g.PlatformID=p.PlatformID ORDER BY g.GameID";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getDouble(5), rs.getInt(6)
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    void searchGames(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT g.GameID, g.Title, gn.GenreName, p.PlatformName, g.RentalRate, g.StockQuantity " +
                "FROM Games g LEFT JOIN Genres gn ON g.GenreID=gn.GenreID " +
                "LEFT JOIN Platforms p ON g.PlatformID=p.PlatformID WHERE g.Title ILIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getDouble(5), rs.getInt(6)
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    int extractID(JComboBox<String> box) {
        String val = (String) box.getSelectedItem();
        return val == null ? 0 : Integer.parseInt(val.split(" - ")[0]);
    }

    void addGame() {
        String sql = "INSERT INTO Games (Title, GenreID, PlatformID, RentalRate, StockQuantity) VALUES (?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, titleField.getText());
            ps.setInt(2, extractID(genreBox));
            ps.setInt(3, extractID(platformBox));
            ps.setDouble(4, Double.parseDouble(rateField.getText()));
            ps.setInt(5, Integer.parseInt(stockField.getText()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Game Added!");
            loadGames();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void updateGame() {
        if (selectedGameID == -1) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        String sql = "UPDATE Games SET Title=?, GenreID=?, PlatformID=?, RentalRate=?, StockQuantity=? WHERE GameID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, titleField.getText());
            ps.setInt(2, extractID(genreBox));
            ps.setInt(3, extractID(platformBox));
            ps.setDouble(4, Double.parseDouble(rateField.getText()));
            ps.setInt(5, Integer.parseInt(stockField.getText()));
            ps.setInt(6, selectedGameID);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Game Updated!");
            loadGames();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void deleteGame() {
        if (selectedGameID == -1) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM Games WHERE GameID=?")) {
            ps.setInt(1, selectedGameID);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Game Deleted!");
            loadGames();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void fillFieldsFromSelection() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            selectedGameID = (int) model.getValueAt(row, 0);
            titleField.setText(model.getValueAt(row, 1).toString());
            rateField.setText(model.getValueAt(row, 4).toString());
            stockField.setText(model.getValueAt(row, 5).toString());
        }
    }

    void clearFields() {
        titleField.setText(""); rateField.setText(""); stockField.setText("");
        selectedGameID = -1;
        table.clearSelection();
    }

    public static void main(String[] args) {
        new GamesForm();
    }
}