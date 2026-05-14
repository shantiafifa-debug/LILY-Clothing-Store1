package clothingstoreapp;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrdersForm extends JFrame {

    private JPanel ordersPanel;

    private final java.awt.Color BG_COLOR = new java.awt.Color(255, 240, 245);
    private final java.awt.Color CARD_COLOR = java.awt.Color.WHITE;
    private final java.awt.Color MAIN_PINK = new java.awt.Color(214, 105, 135);
    private final java.awt.Color LIGHT_PINK = new java.awt.Color(255, 220, 230);
    private final java.awt.Color BORDER_PINK = new java.awt.Color(245, 190, 205);
    private final java.awt.Color TEXT_DARK = new java.awt.Color(70, 55, 62);
    private final java.awt.Color TEXT_GRAY = new java.awt.Color(115, 100, 108);

    public OrdersForm() {
        setTitle("LILY - My Orders");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BG_COLOR);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 35, 18, 35));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("My Orders");
        title.setFont(new Font("Serif", Font.BOLD, 38));
        title.setForeground(MAIN_PINK);

        JLabel subtitle = new JLabel("Track your lovely LILY purchases");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(TEXT_GRAY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);

        JButton backBtn = new JButton("Back");
        styleButton(backBtn);

        topPanel.add(titlePanel, BorderLayout.WEST);
        topPanel.add(backBtn, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        ordersPanel = new JPanel();
        ordersPanel.setLayout(new BoxLayout(ordersPanel, BoxLayout.Y_AXIS));
        ordersPanel.setBackground(BG_COLOR);
        ordersPanel.setBorder(BorderFactory.createEmptyBorder(10, 55, 30, 55));

        JScrollPane scrollPane = new JScrollPane(ordersPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        add(scrollPane, BorderLayout.CENTER);

        backBtn.addActionListener(e -> {
            new WelcomeForm().setVisible(true);
            this.dispose();
        });

        loadOrders();
    }

    private void loadOrders() {
        ordersPanel.removeAll();

        String sql =
                "SELECT o.order_id, o.order_date, o.total_amount, o.order_status, " +
                "p.product_name, oi.quantity, oi.unit_price, s.size_name, co.color_name " +
                "FROM orders o " +
                "JOIN order_item oi ON o.order_id = oi.order_id " +
                "JOIN product_variant pv ON oi.product_variant_id = pv.variant_id " +
                "JOIN product p ON pv.product_id = p.product_id " +
                "LEFT JOIN size s ON pv.size_id = s.size_id " +
                "LEFT JOIN color co ON pv.color_id = co.color_id " +
                "WHERE o.customer_id = ? " +
                "ORDER BY o.order_date DESC, o.order_id DESC";

        Map<Integer, OrderView> ordersMap = new LinkedHashMap<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Session.customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int orderId = rs.getInt("order_id");

                OrderView order = ordersMap.get(orderId);

                if (order == null) {
                    order = new OrderView(
                            orderId,
                            rs.getTimestamp("order_date"),
                            rs.getDouble("total_amount"),
                            rs.getString("order_status")
                    );
                    ordersMap.put(orderId, order);
                }

                OrderProductView product = new OrderProductView(
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price"),
                        rs.getString("size_name"),
                        rs.getString("color_name")
                );

                order.products.add(product);
            }

            if (ordersMap.isEmpty()) {
                showEmptyMessage();
            } else {
                for (OrderView order : ordersMap.values()) {
                    addOrderCard(order);
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        ordersPanel.revalidate();
        ordersPanel.repaint();
    }

    private void addOrderCard(OrderView order) {
        int cardHeight = 180 + (order.products.size() * 72);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_COLOR);
        card.setMaximumSize(new Dimension(880, cardHeight));
        card.setPreferredSize(new Dimension(880, cardHeight));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK, 1),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));

        JPanel mainContent = new JPanel(new BorderLayout(25, 0));
        mainContent.setOpaque(false);

        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel orderTitle = new JLabel("Order #" + order.orderId);
        orderTitle.setFont(new Font("Serif", Font.BOLD, 28));
        orderTitle.setForeground(MAIN_PINK);

        JLabel dateLabel = new JLabel(formatDate(order.date));
        dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        dateLabel.setForeground(TEXT_GRAY);

        JPanel headerLeft = new JPanel();
        headerLeft.setOpaque(false);
        headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.Y_AXIS));
        headerLeft.add(orderTitle);
        headerLeft.add(Box.createVerticalStrut(4));
        headerLeft.add(dateLabel);

        JLabel statusBadge = new JLabel(order.status == null ? "Unknown" : order.status);
        statusBadge.setOpaque(true);
        statusBadge.setHorizontalAlignment(SwingConstants.CENTER);
        statusBadge.setFont(new Font("SansSerif", Font.BOLD, 13));
        statusBadge.setForeground(MAIN_PINK);
        statusBadge.setBackground(LIGHT_PINK);
        statusBadge.setBorder(BorderFactory.createEmptyBorder(7, 18, 7, 18));

        headerPanel.add(headerLeft, BorderLayout.WEST);
        headerPanel.add(statusBadge, BorderLayout.EAST);

        leftPanel.add(headerPanel);
        leftPanel.add(Box.createVerticalStrut(16));

        JLabel productsTitle = new JLabel("Items");
        productsTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        productsTitle.setForeground(TEXT_DARK);
        leftPanel.add(productsTitle);
        leftPanel.add(Box.createVerticalStrut(8));

        for (OrderProductView product : order.products) {
            leftPanel.add(createProductRow(product));
            leftPanel.add(Box.createVerticalStrut(8));
        }

        JPanel rightPanel = new JPanel();
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(220, cardHeight - 40));
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, BORDER_PINK),
                BorderFactory.createEmptyBorder(15, 25, 15, 5)
        ));

        JLabel totalText = new JLabel("Order Total");
        totalText.setFont(new Font("SansSerif", Font.PLAIN, 15));
        totalText.setForeground(TEXT_GRAY);
        totalText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel totalValue = new JLabel(formatMoney(order.total));
        totalValue.setFont(new Font("Serif", Font.BOLD, 30));
        totalValue.setForeground(MAIN_PINK);
        totalValue.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel itemsCount = new JLabel(order.products.size() + " item(s)");
        itemsCount.setFont(new Font("SansSerif", Font.PLAIN, 13));
        itemsCount.setForeground(TEXT_GRAY);
        itemsCount.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel note = new JLabel("Thank you for shopping");
        note.setFont(new Font("SansSerif", Font.ITALIC, 12));
        note.setForeground(TEXT_GRAY);
        note.setAlignmentX(Component.CENTER_ALIGNMENT);

        rightPanel.add(Box.createVerticalGlue());
        rightPanel.add(totalText);
        rightPanel.add(Box.createVerticalStrut(6));
        rightPanel.add(totalValue);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(itemsCount);
        rightPanel.add(Box.createVerticalStrut(14));
        rightPanel.add(note);
        rightPanel.add(Box.createVerticalGlue());

        mainContent.add(leftPanel, BorderLayout.CENTER);
        mainContent.add(rightPanel, BorderLayout.EAST);

        card.add(mainContent, BorderLayout.CENTER);

        ordersPanel.add(card);
        ordersPanel.add(Box.createVerticalStrut(18));
    }

    private JPanel createProductRow(OrderProductView product) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new java.awt.Color(255, 248, 250));
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(250, 215, 225)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        row.setMaximumSize(new Dimension(610, 72));

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel nameLabel = new JLabel(product.productName);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        nameLabel.setForeground(TEXT_DARK);

        String details = "Qty: " + product.quantity +
                "   |   Size: " + safeText(product.size) +
                "   |   Color: " + safeText(product.color);

        JLabel detailsLabel = new JLabel(details);
        detailsLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        detailsLabel.setForeground(TEXT_GRAY);

        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(4));
        infoPanel.add(detailsLabel);

        JLabel priceLabel = new JLabel(formatMoney(product.unitPrice));
        priceLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        priceLabel.setForeground(MAIN_PINK);

        row.add(infoPanel, BorderLayout.CENTER);
        row.add(priceLabel, BorderLayout.EAST);

        return row;
    }

    private String safeText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "N/A";
        }
        return value;
    }

    private String formatDate(Timestamp date) {
        if (date == null) {
            return "Unknown date";
        }

        SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy - hh:mm a");
        return formatter.format(date);
    }

    private String formatMoney(double amount) {
        return String.format("%.2f JD", amount);
    }

    private void showEmptyMessage() {
        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);
        emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
        emptyPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel icon = new JLabel("♡");
        icon.setFont(new Font("Serif", Font.BOLD, 70));
        icon.setForeground(MAIN_PINK);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel empty = new JLabel("No orders yet");
        empty.setFont(new Font("Serif", Font.BOLD, 30));
        empty.setForeground(MAIN_PINK);
        empty.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hint = new JLabel("Your future outfits will appear here");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 15));
        hint.setForeground(TEXT_GRAY);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        emptyPanel.add(Box.createVerticalStrut(90));
        emptyPanel.add(icon);
        emptyPanel.add(Box.createVerticalStrut(8));
        emptyPanel.add(empty);
        emptyPanel.add(Box.createVerticalStrut(6));
        emptyPanel.add(hint);

        ordersPanel.add(emptyPanel);
    }

    private void styleButton(JButton btn) {
        btn.setPreferredSize(new Dimension(110, 40));
        btn.setBackground(LIGHT_PINK);
        btn.setForeground(MAIN_PINK);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createLineBorder(BORDER_PINK));
    }

    private static class OrderView {
        int orderId;
        Timestamp date;
        double total;
        String status;
        List<OrderProductView> products;

        OrderView(int orderId, Timestamp date, double total, String status) {
            this.orderId = orderId;
            this.date = date;
            this.total = total;
            this.status = status;
            this.products = new ArrayList<>();
        }
    }

    private static class OrderProductView {
        String productName;
        int quantity;
        double unitPrice;
        String size;
        String color;

        OrderProductView(String productName, int quantity, double unitPrice, String size, String color) {
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.size = size;
            this.color = color;
        }
    }
}