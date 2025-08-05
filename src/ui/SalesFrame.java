package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import db.DBConnection;

public class SalesFrame extends JFrame {

    private JTextField customerNameField, quantityField;
    private JComboBox<String> productComboBox;
    private JTextArea receiptArea;
    private JButton addToCartBtn, completeSaleBtn, printBtn, backBtn;
    private JTable cartTable;
    private DefaultTableModel cartModel;

    public SalesFrame() {
        setTitle("Sales Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        // Custom Fonts
        Font font = new Font("Arial", Font.BOLD, 16);

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(3, 4, 10, 10));
        inputPanel.setBackground(new Color(230, 240, 255)); // Light Blue

        customerNameField = new JTextField();
        quantityField = new JTextField();
        productComboBox = new JComboBox<>();
        addToCartBtn = new JButton("Add to Cart");
        completeSaleBtn = new JButton("Complete Sale");
        printBtn = new JButton("Print Receipt");
        backBtn = new JButton("Back");

        // Style Components
        styleButton(addToCartBtn, new Color(34, 139, 34));       // Green
        styleButton(completeSaleBtn, new Color(0, 102, 204));    // Blue
        styleButton(printBtn, new Color(255, 140, 0));           // Orange
        styleButton(backBtn, new Color(220, 20, 60));            // Red

        customerNameField.setFont(font);
        quantityField.setFont(font);
        productComboBox.setFont(font);

        inputPanel.setBorder(BorderFactory.createTitledBorder("Sales Input"));

        inputPanel.add(new JLabel("Customer Name:"));
        inputPanel.add(customerNameField);
        inputPanel.add(backBtn);
        inputPanel.add(new JLabel()); // Empty cell

        inputPanel.add(new JLabel("Product:"));
        inputPanel.add(productComboBox);
        inputPanel.add(new JLabel("Quantity:"));
        inputPanel.add(quantityField);

        inputPanel.add(addToCartBtn);
        inputPanel.add(completeSaleBtn);
        inputPanel.add(printBtn);
        inputPanel.add(new JLabel());

        add(inputPanel, BorderLayout.NORTH);

        // Cart Table
        cartModel = new DefaultTableModel(new String[]{"Product", "Quantity", "Price", "Total"}, 0);
        cartTable = new JTable(cartModel);
        cartTable.setFont(new Font("Arial", Font.PLAIN, 14));
        cartTable.setRowHeight(25);
        cartTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 15));
        cartTable.getTableHeader().setBackground(new Color(0, 102, 204));
        cartTable.getTableHeader().setForeground(Color.white);
        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setBorder(BorderFactory.createTitledBorder("Cart"));
        add(cartScroll, BorderLayout.CENTER);

        // Receipt Area
        receiptArea = new JTextArea(10, 30);
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        receiptArea.setBackground(new Color(245, 245, 245)); // Light Gray
        JScrollPane receiptScroll = new JScrollPane(receiptArea);
        receiptScroll.setBorder(BorderFactory.createTitledBorder("Receipt"));
        add(receiptScroll, BorderLayout.SOUTH);

        // Load product names
        showProducts();

        // Add Action Listeners
        addToCartBtn.addActionListener(e -> addToCart());
        completeSaleBtn.addActionListener(e -> completeSale());
        printBtn.addActionListener(e -> printReceipt());
        backBtn.addActionListener(e -> {
            dispose();
            new MainDashboard();
        });

        setVisible(true);
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
    }

    private void showProducts() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT name FROM products";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                productComboBox.addItem(rs.getString("name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addToCart() {
        String productName = (String) productComboBox.getSelectedItem();
        int quantity = Integer.parseInt(quantityField.getText());

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT price, quantity FROM products WHERE name=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, productName);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                double price = rs.getDouble("price");
                int available = rs.getInt("quantity");

                if (quantity > available) {
                    JOptionPane.showMessageDialog(this, "Insufficient stock!");
                    return;
                }

                double total = price * quantity;
                cartModel.addRow(new Object[]{productName, quantity, price, total});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void completeSale() {
        String customerName = customerNameField.getText();
        if (cartModel.getRowCount() == 0 || customerName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty or customer name missing.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            double grandTotal = 0;

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                String productName = (String) cartModel.getValueAt(i, 0);
                int quantity = (int) cartModel.getValueAt(i, 1);
                double price = (double) cartModel.getValueAt(i, 2);
                double total = (double) cartModel.getValueAt(i, 3);

                // Get product ID and check quantity
                String productSql = "SELECT id, quantity FROM products WHERE name=?";
                PreparedStatement pst = conn.prepareStatement(productSql);
                pst.setString(1, productName);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    int productId = rs.getInt("id");
                    int available = rs.getInt("quantity");

                    if (quantity > available) {
                        JOptionPane.showMessageDialog(this, "Stock issue for " + productName);
                        return;
                    }

                    // Insert into sales
                    String salesSql = "INSERT INTO sales (customer_name, product_id, quantity, total_price) VALUES (?, ?, ?, ?)";
                    pst = conn.prepareStatement(salesSql);
                    pst.setString(1, customerName);
                    pst.setInt(2, productId);
                    pst.setInt(3, quantity);
                    pst.setDouble(4, total);
                    pst.executeUpdate();

                    // Update stock
                    String updateSql = "UPDATE products SET quantity = quantity - ? WHERE id = ?";
                    pst = conn.prepareStatement(updateSql);
                    pst.setInt(1, quantity);
                    pst.setInt(2, productId);
                    pst.executeUpdate();

                    grandTotal += total;
                }
            }

            // Classy Receipt Format
            StringBuilder receipt = new StringBuilder();
            receipt.append("*************************************\n");
            receipt.append("     GREEN UNIVERSITY CAFETERIA\n");
            receipt.append("      Sales Receipt & Summary\n");
            receipt.append("*************************************\n");
            receipt.append("Customer Name : ").append(customerName).append("\n");
            receipt.append("Date          : ").append(new java.util.Date()).append("\n");
            receipt.append("*************************************\n");
            receipt.append(String.format("%-20s %5s %8s\n", "Product", "Qty", "Total"));
            receipt.append("-------------------------------------\n");

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                String name = (String) cartModel.getValueAt(i, 0);
                int qty = (int) cartModel.getValueAt(i, 1);
                double total = (double) cartModel.getValueAt(i, 3);
                receipt.append(String.format("%-20s %5d %8.2f\n", name, qty, total));
            }

            receipt.append("-------------------------------------\n");
            receipt.append(String.format("%-26s %8.2f\n", "Grand Total:", grandTotal));
            receipt.append("*************************************\n");
            receipt.append("         THANK YOU FOR SHOPPING!\n");
            receipt.append("*************************************\n");

            receiptArea.setText(receipt.toString());

            JOptionPane.showMessageDialog(this, "Sale completed!");
            cartModel.setRowCount(0);  // Clear cart
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void printReceipt() {
        try {
            boolean done = receiptArea.print();
            if (done) {
                JOptionPane.showMessageDialog(this, "Receipt Printed Successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Printing Cancelled!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
