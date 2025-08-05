package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.border.*;
import db.DBConnection;

public class EmployeeFrame extends JFrame {
    private JTextField nameField, idField, positionField, salaryField, attendanceField;
    private JTextArea employeeListArea;
    private JButton addEmployeeBtn, updateBtn, deleteBtn, searchBtn, calculateSalaryBtn, backBtn;

    public EmployeeFrame() {
        setTitle("Employee Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        // Theme Colors and Fonts
        Color bgColor = new Color(245, 255, 250);
        Color panelColor = new Color(240, 255, 255);
        Color buttonColor = new Color(72, 209, 204);
        Color buttonHoverColor = new Color(32, 178, 170);
        Color fontColor = Color.DARK_GRAY;
        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 14);

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(8, 2, 15, 15));
        inputPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        inputPanel.setBackground(panelColor);

        nameField = createStyledField(inputFont);
        idField = createStyledField(inputFont);
        positionField = createStyledField(inputFont);
        salaryField = createStyledField(inputFont);
        attendanceField = createStyledField(inputFont);

        addEmployeeBtn = createStyledButton("Add Employee", buttonColor, buttonHoverColor, fontColor);
        updateBtn = createStyledButton("Update", buttonColor, buttonHoverColor, fontColor);
        deleteBtn = createStyledButton("Delete", buttonColor, buttonHoverColor, fontColor);
        searchBtn = createStyledButton("Search", buttonColor, buttonHoverColor, fontColor);
        calculateSalaryBtn = createStyledButton("Calculate Salary", buttonColor, buttonHoverColor, fontColor);
        backBtn = createStyledButton("Back", buttonColor, buttonHoverColor, fontColor);

        inputPanel.add(createStyledLabel("Employee Name:", labelFont));
        inputPanel.add(nameField);
        inputPanel.add(createStyledLabel("Employee ID:", labelFont));
        inputPanel.add(idField);
        inputPanel.add(createStyledLabel("Position:", labelFont));
        inputPanel.add(positionField);
        inputPanel.add(createStyledLabel("Salary:", labelFont));
        inputPanel.add(salaryField);
        inputPanel.add(createStyledLabel("Attendance Days:", labelFont));
        inputPanel.add(attendanceField);
        inputPanel.add(addEmployeeBtn);
        inputPanel.add(updateBtn);
        inputPanel.add(deleteBtn);
        inputPanel.add(searchBtn);
        inputPanel.add(calculateSalaryBtn);
        inputPanel.add(backBtn);

        add(inputPanel, BorderLayout.NORTH);

        // Employee List Display Area
        employeeListArea = new JTextArea(10, 30);
        employeeListArea.setEditable(false);
        employeeListArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        employeeListArea.setBackground(Color.WHITE);
        employeeListArea.setForeground(new Color(25, 25, 112));
        employeeListArea.setBorder(BorderFactory.createTitledBorder("Employee List"));
        JScrollPane scrollPane = new JScrollPane(employeeListArea);
        add(scrollPane, BorderLayout.CENTER);

        // Button Action Listeners
        addEmployeeBtn.addActionListener(e -> addEmployee());
        updateBtn.addActionListener(e -> updateEmployee());
        deleteBtn.addActionListener(e -> deleteEmployee());
        searchBtn.addActionListener(e -> searchEmployee());
        calculateSalaryBtn.addActionListener(e -> calculateSalary());
        backBtn.addActionListener(e -> {
            dispose();
            new MainDashboard();
        });

        getContentPane().setBackground(bgColor);
        showEmployees(); // Load on start
        setVisible(true);
    }

    private JTextField createStyledField(Font font) {
        JTextField field = new JTextField();
        field.setFont(font);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        return field;
    }

    private JLabel createStyledLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        return label;
    }

    private JButton createStyledButton(String text, Color bg, Color hover, Color fg) {
        JButton button = new JButton(text);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(new LineBorder(Color.DARK_GRAY));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hover);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bg);
            }
        });

        return button;
    }

    private void addEmployee() {
        String name = nameField.getText();
        String id = idField.getText();
        String position = positionField.getText();
        double salary = Double.parseDouble(salaryField.getText());

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO employees (id, name, position, salary) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, id);
            pst.setString(2, name);
            pst.setString(3, position);
            pst.setDouble(4, salary);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Employee added successfully!");
            clearFields();
            showEmployees();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding employee.");
        }
    }

    private void updateEmployee() {
        String name = nameField.getText();
        String id = idField.getText();
        String position = positionField.getText();
        double salary = Double.parseDouble(salaryField.getText());

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE employees SET name=?, position=?, salary=? WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, name);
            pst.setString(2, position);
            pst.setDouble(3, salary);
            pst.setString(4, id);
            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Employee updated successfully!");
                showEmployees();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Employee not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating employee.");
        }
    }

    private void deleteEmployee() {
        String id = idField.getText();

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "DELETE FROM employees WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, id);
            int rowsAffected = pst.executeUpdate();

            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Employee deleted successfully!");
                showEmployees();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Employee not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting employee.");
        }
    }

    private void searchEmployee() {
        String id = idField.getText();

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM employees WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, id);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                nameField.setText(rs.getString("name"));
                positionField.setText(rs.getString("position"));
                salaryField.setText(String.valueOf(rs.getDouble("salary")));
                JOptionPane.showMessageDialog(this, "Employee found!");
            } else {
                JOptionPane.showMessageDialog(this, "Employee not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error searching employee.");
        }
    }

    private void calculateSalary() {
        String id = idField.getText();
        int attendanceDays = Integer.parseInt(attendanceField.getText());

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT salary FROM employees WHERE id = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                double salary = rs.getDouble("salary");
                double dailyRate = salary / 30;
                double totalSalary = dailyRate * attendanceDays;
                JOptionPane.showMessageDialog(this, "Salary for " + id + ": " + totalSalary);
            } else {
                JOptionPane.showMessageDialog(this, "Employee not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error calculating salary.");
        }
    }

    private void showEmployees() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT id, name, position, salary FROM employees";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            StringBuilder employeeList = new StringBuilder();
            while (rs.next()) {
                employeeList.append("ID: ").append(rs.getString("id"))
                        .append(" | Name: ").append(rs.getString("name"))
                        .append(" | Position: ").append(rs.getString("position"))
                        .append(" | Salary: ").append(rs.getDouble("salary"))
                        .append("\n");
            }
            employeeListArea.setText(employeeList.toString());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void clearFields() {
        nameField.setText("");
        idField.setText("");
        positionField.setText("");
        salaryField.setText("");
        attendanceField.setText("");
    }
}
