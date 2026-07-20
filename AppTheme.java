package com.gamerental;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.*;

public class AppTheme {

    public static final Color PRIMARY      = new Color(0x6C47C9);
    public static final Color PRIMARY_DARK = new Color(0x4E2FA0);
    public static final Color DANGER       = new Color(0xC9304D);
    public static final Color BG_DARK      = new Color(0x2B2B36);
    public static final Color BG_PANEL     = new Color(0x383846);

    public static void init() {
        try {
            FlatLightLaf.setup();
            UIManager.put("Button.arc", 14);
            UIManager.put("Label.foreground", new Color(0xD8CCF5));
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("Table.rowHeight", 28);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static JButton gradientButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY, 0, getHeight(), PRIMARY_DARK);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void colorDanger(JButton btn) {
        btn.setBackground(DANGER);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
    }

    public static void styleWindowBackground(JFrame frame) {
        frame.getContentPane().setBackground(BG_DARK);
    }

    public static void stylePanelBackground(JPanel panel) {
        panel.setBackground(BG_PANEL);
    }
    public static void styleTable(JTable table) {
        table.setBackground(BG_PANEL);
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(0x4A4A5A));
        table.setSelectionBackground(PRIMARY);
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setBackground(BG_DARK);
        table.getTableHeader().setForeground(Color.WHITE);
    }

    public static void styleField(JComponent field) {
        field.setBackground(new Color(0x4A4A5A));
        field.setForeground(Color.WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        if (field instanceof JTextField) {
            ((JTextField) field).setCaretColor(Color.WHITE);
        }
        if (field instanceof JComboBox) {
            JComboBox<?> combo = (JComboBox<?>) field;
            combo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    c.setBackground(isSelected ? PRIMARY : new Color(0x4A4A5A));
                    c.setForeground(Color.WHITE);
                    return c;
                }
            });
        }
    }
}