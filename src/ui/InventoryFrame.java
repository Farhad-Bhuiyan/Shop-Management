package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import db.DBConnection;

public class InventoryFrame extends JFrame {
    private JTextField nameField, categoryField, priceField, quantityField, searchField;
    private JTable table;
    private DefaultTableModel model;

    public InventoryFrame() {
        setTitle("Inventory Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        Color headerColor = new Color(0, 123, 255);
        Color panelBg = new Color(235, 245, 255);
        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(2, 5, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        inputPanel.setBackground(panelBg);

        nameField = new JTextField();
        categoryField = new JTextField();
        priceField = new JTextField();
        quantityField = new JTextField();
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(200, 30));

        inputPanel.add(createLabel("Name:", labelFont));
        inputPanel.add(nameField);
        inputPanel.add(createLabel("Category:", labelFont));
        inputPanel.add(categoryField);
        inputPanel.add(new JLabel(""));

        inputPanel.add(createLabel("Price:", labelFont));
        inputPanel.add(priceField);
        inputPanel.add(createLabel("Quantity:", labelFont));
        inputPanel.add(quantityField);
        JButton addBtn = createButton("Add Product", headerColor);
        inputPanel.add(addBtn);

        add(inputPanel, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(new String[]{"ID", "Name", "Category", "Price", "Quantity"}, 0);
        table = new JTable(model);
        table.setFont(new Font("Tahoma", Font.PLAIN, 14));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        table.getTableHeader().setBackground(headerColor);
        table.getTableHeader().setForeground(Color.WHITE);
        ((DefaultTableCellRenderer)table.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel
        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.setBackground(panelBg);
        JButton updateBtn = createButton("Update", headerColor);
        JButton deleteBtn = createButton("Delete", new Color(220, 53, 69)); // red
        JButton backBtn = createButton("Back", new Color(108, 117, 125)); // gray
        JButton searchBtn = createButton("Search", headerColor);

        bottomPanel.add(updateBtn);
        bottomPanel.add(deleteBtn);
        bottomPanel.add(createLabel("Search:", labelFont));
        bottomPanel.add(searchField);
        bottomPanel.add(searchBtn);
        bottomPanel.add(backBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        // Load data
        showData();

        // Button actions
        addBtn.addActionListener(e -> addProduct());
        updateBtn.addActionListener(e -> updateProduct());
        deleteBtn.addActionListener(e -> deleteProduct());
        searchBtn.addActionListener(e -> searchProducts());
        backBtn.addActionListener(e -> {
            dispose();
            new MainDashboard();
        });

        setVisible(true);
    }

    private JLabel createLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        return label;
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(120, 35));
        return button;
    }

    private void showData() {
        try (Connection conn = DBConnection.getConnection()) {
            model.setRowCount(0);
            String sql = "SELECT * FROM products";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    rs.getInt("quantity")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addProduct() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO products (name, category, price, quantity) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, nameField.getText());
            pst.setString(2, categoryField.getText());
            pst.setDouble(3, Double.parseDouble(priceField.getText()));
            pst.setInt(4, Integer.parseInt(quantityField.getText()));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product Added!");
            showData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateProduct() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        int id = (int) model.getValueAt(row, 0);
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE products SET name=?, category=?, price=?, quantity=? WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, nameField.getText());
            pst.setString(2, categoryField.getText());
            pst.setDouble(3, Double.parseDouble(priceField.getText()));
            pst.setInt(4, Integer.parseInt(quantityField.getText()));
            pst.setInt(5, id);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product Updated!");
            showData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        int id = (int) model.getValueAt(row, 0);
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "DELETE FROM products WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, id);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product Deleted!");
            showData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void searchProducts() {
        String keyword = searchField.getText();
        try (Connection conn = DBConnection.getConnection()) {
            model.setRowCount(0);
            String sql = "SELECT * FROM products WHERE name LIKE ? OR category LIKE ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, "%" + keyword + "%");
            pst.setString(2, "%" + keyword + "%");
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    rs.getInt("quantity")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
