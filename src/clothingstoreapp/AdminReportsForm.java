package clothingstoreapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class AdminReportsForm extends JFrame {

    private JLabel totalSalesLabel;
    private JLabel totalOrdersLabel;
    private JLabel totalCustomersLabel;
    private JLabel soldOutLabel;
    private JLabel cashSalesLabel;
    private JLabel cardSalesLabel;

    private JTable topProductsTable;
    private JTable ordersStatusTable;
    private JTable paymentTable;

    private DefaultTableModel topProductsModel;
    private DefaultTableModel ordersStatusModel;
    private DefaultTableModel paymentModel;

    private final java.awt.Color BG_COLOR = new java.awt.Color(255, 240, 245);
    private final java.awt.Color CARD_COLOR = java.awt.Color.WHITE;
    private final java.awt.Color MAIN_PINK = new java.awt.Color(214, 105, 135);
    private final java.awt.Color LIGHT_PINK = new java.awt.Color(255, 220, 230);
    private final java.awt.Color BORDER_PINK = new java.awt.Color(245, 190, 205);
    private final java.awt.Color TEXT_DARK = new java.awt.Color(70, 55, 62);
    private final java.awt.Color TEXT_GRAY = new java.awt.Color(115, 100, 108);

    public AdminReportsForm() {
        setTitle("LILY - Admin Reports");
        setSize(1250, 820);
        setMinimumSize(new Dimension(1050, 720));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);

        add(createTopPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        loadReports();
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BG_COLOR);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 35, 16, 35));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Admin Reports");
        title.setFont(new Font("Serif", Font.BOLD, 40));
        title.setForeground(MAIN_PINK);

        JLabel subtitle = new JLabel("Sales, orders, payments, customers, and inventory insights");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(TEXT_GRAY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonsPanel.setOpaque(false);

        JButton refreshBtn = new JButton("Refresh");
        styleMainButton(refreshBtn);
        refreshBtn.setPreferredSize(new Dimension(115, 40));

        JButton backBtn = new JButton("Back");
        styleButton(backBtn);
        backBtn.setPreferredSize(new Dimension(110, 40));

        refreshBtn.addActionListener(e -> loadReports());

        backBtn.addActionListener(e -> {
            new WelcomeForm().setVisible(true);
            this.dispose();
        });

        buttonsPanel.add(refreshBtn);
        buttonsPanel.add(backBtn);

        topPanel.add(titlePanel, BorderLayout.WEST);
        topPanel.add(buttonsPanel, BorderLayout.EAST);

        return topPanel;
    }

    private JScrollPane createMainPanel() {
        JPanel content = new JPanel();
        content.setBackground(BG_COLOR);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(5, 35, 35, 35));

        JPanel statsPanel = createStatsPanel();
        JPanel tablesPanel = createTablesPanel();

        statsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        tablesPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(statsPanel);
        content.add(Box.createVerticalStrut(24));
        content.add(tablesPanel);
        content.add(Box.createVerticalStrut(25));

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(22);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        return scrollPane;
    }

    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 18, 18));
        statsPanel.setOpaque(false);
        statsPanel.setMaximumSize(new Dimension(1130, 330));
        statsPanel.setPreferredSize(new Dimension(1130, 330));

        totalSalesLabel = createValueLabel("0.00 JD");
        totalOrdersLabel = createValueLabel("0");
        totalCustomersLabel = createValueLabel("0");
        soldOutLabel = createValueLabel("0");
        cashSalesLabel = createValueLabel("0.00 JD");
        cardSalesLabel = createValueLabel("0.00 JD");

        statsPanel.add(createStatCard("Total Sales", totalSalesLabel, "All paid order amounts"));
        statsPanel.add(createStatCard("Total Orders", totalOrdersLabel, "Number of customer orders"));
        statsPanel.add(createStatCard("Customers", totalCustomersLabel, "Registered customer accounts"));
        statsPanel.add(createStatCard("Sold Out Variants", soldOutLabel, "Size/color items with zero stock"));
        statsPanel.add(createStatCard("Cash Sales", cashSalesLabel, "Paid using cash"));
        statsPanel.add(createStatCard("Card Sales", cardSalesLabel, "Paid using card"));

        return statsPanel;
    }

    private JPanel createStatCard(String titleText, JLabel valueLabel, String hintText) {
        JPanel card = new JPanel();
        card.setBackground(CARD_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(20, 18, 20, 18)
        ));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Serif", Font.BOLD, 23));
        title.setForeground(MAIN_PINK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hint = new JLabel(hintText);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 13));
        hint.setForeground(TEXT_GRAY);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        hint.setHorizontalAlignment(SwingConstants.CENTER);

        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createVerticalStrut(12));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(hint);
        card.add(Box.createVerticalGlue());

        return card;
    }

    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Serif", Font.BOLD, 28));
        label.setForeground(TEXT_DARK);
        return label;
    }

    private JPanel createTablesPanel() {
        JPanel wrapper = new JPanel(new GridLayout(1, 3, 18, 0));
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(1130, 430));
        wrapper.setPreferredSize(new Dimension(1130, 430));

        topProductsModel = new DefaultTableModel(
                new Object[]{"Product", "Sold Qty", "Revenue"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ordersStatusModel = new DefaultTableModel(
                new Object[]{"Status", "Orders", "Total"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        paymentModel = new DefaultTableModel(
                new Object[]{"Payment", "Count", "Total"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        topProductsTable = createStyledTable(topProductsModel);
        ordersStatusTable = createStyledTable(ordersStatusModel);
        paymentTable = createStyledTable(paymentModel);

        wrapper.add(createTableCard("Top Selling Products", topProductsTable));
        wrapper.add(createTableCard("Orders By Status", ordersStatusTable));
        wrapper.add(createTableCard("Payments Summary", paymentTable));

        return wrapper;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT_DARK);
        table.setSelectionBackground(LIGHT_PINK);
        table.setSelectionForeground(TEXT_DARK);
        table.setGridColor(new java.awt.Color(245, 220, 228));
        table.setShowGrid(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(LIGHT_PINK);
        header.setForeground(MAIN_PINK);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 36));

        return table;
    }

    private JPanel createTableCard(String titleText, JTable table) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Serif", Font.BOLD, 23));
        title.setForeground(MAIN_PINK);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(CARD_COLOR);

        card.add(title, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private void loadReports() {
        loadMainStats();
        loadTopProducts();
        loadOrdersByStatus();
        loadPaymentsSummary();
    }

    private void loadMainStats() {
        totalSalesLabel.setText(formatMoney(getDoubleValue(
                "SELECT COALESCE(SUM(amount_paid), 0) FROM payment WHERE payment_status = 'Paid'"
        )));

        totalOrdersLabel.setText(String.valueOf(getIntValue(
                "SELECT COUNT(*) FROM orders"
        )));

        totalCustomersLabel.setText(String.valueOf(getIntValue(
                "SELECT COUNT(*) FROM customer"
        )));

        soldOutLabel.setText(String.valueOf(getIntValue(
                "SELECT COUNT(*) FROM product_variant WHERE stock_quantity <= 0"
        )));

        cashSalesLabel.setText(formatMoney(getDoubleValue(
                "SELECT COALESCE(SUM(amount_paid), 0) FROM payment WHERE payment_status = 'Paid' AND payment_method = 'Cash'"
        )));

        cardSalesLabel.setText(formatMoney(getDoubleValue(
                "SELECT COALESCE(SUM(amount_paid), 0) FROM payment WHERE payment_status = 'Paid' AND payment_method = 'Card'"
        )));
    }

    private int getIntValue(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        return 0;
    }

    private double getDoubleValue(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        return 0;
    }

    private void loadTopProducts() {
        topProductsModel.setRowCount(0);

        String sql =
                "SELECT p.product_name, SUM(oi.quantity) AS sold_qty, " +
                "SUM(oi.quantity * oi.unit_price) AS revenue " +
                "FROM order_item oi " +
                "JOIN product_variant pv ON oi.product_variant_id = pv.variant_id " +
                "JOIN product p ON pv.product_id = p.product_id " +
                "GROUP BY p.product_id, p.product_name " +
                "ORDER BY sold_qty DESC, revenue DESC " +
                "LIMIT 10";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                topProductsModel.addRow(new Object[]{
                        safeText(rs.getString("product_name")),
                        rs.getInt("sold_qty"),
                        formatMoney(rs.getDouble("revenue"))
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        if (topProductsModel.getRowCount() == 0) {
            topProductsModel.addRow(new Object[]{"No sales yet", 0, formatMoney(0)});
        }
    }

    private void loadOrdersByStatus() {
        ordersStatusModel.setRowCount(0);

        String sql =
                "SELECT order_status, COUNT(*) AS orders_count, COALESCE(SUM(total_amount), 0) AS total_amount " +
                "FROM orders " +
                "GROUP BY order_status " +
                "ORDER BY orders_count DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                ordersStatusModel.addRow(new Object[]{
                        safeText(rs.getString("order_status")),
                        rs.getInt("orders_count"),
                        formatMoney(rs.getDouble("total_amount"))
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        if (ordersStatusModel.getRowCount() == 0) {
            ordersStatusModel.addRow(new Object[]{"No orders yet", 0, formatMoney(0)});
        }
    }

    private void loadPaymentsSummary() {
        paymentModel.setRowCount(0);

        String sql =
                "SELECT payment_method, COUNT(*) AS payments_count, COALESCE(SUM(amount_paid), 0) AS total_paid " +
                "FROM payment " +
                "GROUP BY payment_method " +
                "ORDER BY total_paid DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                paymentModel.addRow(new Object[]{
                        safeText(rs.getString("payment_method")),
                        rs.getInt("payments_count"),
                        formatMoney(rs.getDouble("total_paid"))
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        if (paymentModel.getRowCount() == 0) {
            paymentModel.addRow(new Object[]{"No payments yet", 0, formatMoney(0)});
        }
    }

    private String safeText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "N/A";
        }
        return value.trim();
    }

    private String formatMoney(double amount) {
        return String.format("%.2f JD", amount);
    }

    private void styleButton(JButton btn) {
        btn.setBackground(LIGHT_PINK);
        btn.setForeground(MAIN_PINK);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createLineBorder(BORDER_PINK));
    }

    private void styleMainButton(JButton btn) {
        btn.setBackground(MAIN_PINK);
        btn.setForeground(java.awt.Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createLineBorder(MAIN_PINK));
    }
}