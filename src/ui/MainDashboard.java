package ui;

import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {

    public MainDashboard() {
        setTitle("Main Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        // Main background panel
        JPanel backgroundPanel = new JPanel(new GridBagLayout());
        backgroundPanel.setBackground(new Color(220, 235, 247)); // Light blue background

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.gridx = 0;

        // Title label
        JLabel titleLabel = new JLabel("Inventory Management System Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(0, 70, 140));
        gbc.gridy = 0;
        backgroundPanel.add(titleLabel, gbc);

        // Buttons
        JButton inventoryBtn = createStyledButton("Inventory Management");
        JButton salesBtn = createStyledButton("Sales Management");
        JButton employeeBtn = createStyledButton("Employee Management");
        JButton exitBtn = createStyledButton("Exit");

        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 1;
        backgroundPanel.add(inventoryBtn, gbc);

        gbc.gridy = 2;
        backgroundPanel.add(salesBtn, gbc);

        gbc.gridy = 3;
        backgroundPanel.add(employeeBtn, gbc);

        gbc.gridy = 4;
        backgroundPanel.add(exitBtn, gbc);

        // Add background panel to frame
        add(backgroundPanel, BorderLayout.CENTER);

        // Button Actions
        inventoryBtn.addActionListener(e -> {
            dispose();
            new InventoryFrame();
        });

        salesBtn.addActionListener(e -> {
            dispose();
            new SalesFrame();
        });

        employeeBtn.addActionListener(e -> {
            dispose();
            new EmployeeFrame();
        });

        exitBtn.addActionListener(e -> System.exit(0));

        // Show frame
        setVisible(true);
    }

    // Helper method to create styled buttons
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Tahoma", Font.BOLD, 16));
        button.setBackground(new Color(0, 123, 255));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(300, 40));
        return button;
    }
}
