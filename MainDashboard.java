package com.gamerental;

import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {
    public MainDashboard() {
        setTitle("Game Rental Management System");
        setSize(400, 450);
        setLayout(new GridLayout(9, 1, 10, 10));
        AppTheme.styleWindowBackground(this);


        JButton gamesBtn = AppTheme.gradientButton("Games Management");
        JButton customersBtn = AppTheme.gradientButton("Customers Management");
        JButton staffBtn = AppTheme.gradientButton("Staff Management");
        JButton rentalBtn = AppTheme.gradientButton("Rental Transactions");
        JButton paymentsBtn = AppTheme.gradientButton("Payments Management");
        JButton exitBtn = new JButton("Exit");
        JButton joinViewBtn = AppTheme.gradientButton("Combined Table View");
        AppTheme.colorDanger(exitBtn);

        add(gamesBtn);
        add(customersBtn);
        add(staffBtn);
        add(rentalBtn);
        add(paymentsBtn);
        add(joinViewBtn);
        add(exitBtn);

        gamesBtn.addActionListener(e -> new GamesForm());
        customersBtn.addActionListener(e -> new CustomersForm());
        staffBtn.addActionListener(e -> new StaffForm());
        rentalBtn.addActionListener(e -> new RentalForm());
        paymentsBtn.addActionListener(e -> new ReportsForm());
        joinViewBtn.addActionListener(e -> new JoinViewForm());
        exitBtn.addActionListener(e -> System.exit(0));

        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        AppTheme.init();
        new MainDashboard();
    }
}
