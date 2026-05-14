package clothingstoreapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class AdminOrdersForm extends JFrame {

    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusBox;
    private JTextField searchField;
    private JLabel totalOrdersLabel;
    private JLabel selectedOrderLabel;

    private int selectedOrderId = -1;

    private final java.awt.Color BG_COLOR = new java.awt.Color(255, 240, 245);
    private final java.awt.Color CARD_COLOR = java.awt.Color.WHITE;
    private final java.awt.Color MAIN_PINK = new java.awt.Color(214, 105, 135);
    private final java.awt.Color LIGHT_PINK = new java.awt.Color(255, 220, 230);
    private final java.awt.Color SOFT_PINK = new java.awt.Color(255, 248, 250);
    private final java.awt.Color BORDER_PINK = new java.awt.Color(245, 190, 205);
    private final java.awt.Color TEXT_DARK = new java.awt.Color(70, 55, 62);
    private final java.awt.Color TEXT_GRAY = new java.awt.Color(115, 100, 108);

    public AdminOrdersForm() {
        setTitle("LILY - Admin Orders");
        setSize(1200, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);

        add(createTopPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        loadOrders("");
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BG_COLOR);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 35, 18, 35));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Admin Orders");
        title.setFont(new Font("Serif", Font.BOLD, 40));
        title.setForeground(MAIN_PINK);

        JLabel subtitle = new JLabel("Manage customer orders, statuses, and order details");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(TEXT_GRAY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);

        JButton backBtn = new JButton("Back");
        styleButton(backBtn);
        backBtn.setPreferredSize(new Dimension(110, 40));

        backBtn.addActionListener(e -> {
            new WelcomeForm().setVisible(true);
            this.dispose();
        });

        topPanel.add(titlePanel, BorderLayout.WEST);
        topPanel.add(backBtn, BorderLayout.EAST);

        return topPanel;
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(22, 0));
        mainPanel.setBackground(BG_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(5, 35, 35, 35));

        JPanel leftPanel = new JPanel(new BorderLayout(0, 15));
        leftPanel.setOpaque(false);

        JPanel filterPanel = createFilterPanel();
        JPanel tablePanel = createTablePanel();

        leftPanel.add(filterPanel, BorderLayout.NORTH);
        leftPanel.add(tablePanel, BorderLayout.CENTER);

        JPanel actionPanel = createActionPanel();

        mainPanel.add(leftPanel, BorderLayout.CENTER);
        mainPanel.add(actionPanel, BorderLayout.EAST);

        return mainPanel;
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        searchLabel.setForeground(TEXT_GRAY);

        searchField = new JTextField(22);
        styleTextField(searchField);

        JButton searchBtn = new JButton("Search");
        styleMainButton(searchBtn);
        searchBtn.setPreferredSize(new Dimension(105, 38));

        JButton clearBtn = new JButton("Clear");
        styleButton(clearBtn);
        clearBtn.setPreferredSize(new Dimension(90, 38));

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(clearBtn);

        totalOrdersLabel = new JLabel("0 order(s)");
        totalOrdersLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        totalOrdersLabel.setForeground(MAIN_PINK);

        searchBtn.addActionListener(e -> loadOrders(searchField.getText().trim()));
        searchField.addActionListener(e -> loadOrders(searchField.getText().trim()));

        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadOrders("");
        });

        panel.add(searchPanel, BorderLayout.CENTER);
        panel.add(totalOrdersLabel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        tableModel = new DefaultTableModel(
                new Object[]{"Order ID", "Customer", "Email", "Date", "Total", "Status", "Payment", "Address"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ordersTable = new JTable(tableModel);
        ordersTable.setRowHeight(34);
        ordersTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        ordersTable.setForeground(TEXT_DARK);
        ordersTable.setSelectionBackground(LIGHT_PINK);
        ordersTable.setSelectionForeground(TEXT_DARK);
        ordersTable.setGridColor(new java.awt.Color(245, 220, 228));
        ordersTable.setShowGrid(true);

        JTableHeader header = ordersTable.getTableHeader();
        header.setBackground(LIGHT_PINK);
        header.setForeground(MAIN_PINK);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 34));

        ordersTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        ordersTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(170);
        ordersTable.getColumnModel().getColumn(3).setPreferredWidth(105);
        ordersTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        ordersTable.getColumnModel().getColumn(5).setPreferredWidth(110);
        ordersTable.getColumnModel().getColumn(6).setPreferredWidth(90);
        ordersTable.getColumnModel().getColumn(7).setPreferredWidth(220);

        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectOrderFromTable();
            }
        });

        JScrollPane scrollPane = new JScrollPane(ordersTable);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(CARD_COLOR);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_COLOR);
        panel.setPreferredSize(new Dimension(285, 430));
        panel.setMaximumSize(new Dimension(285, 430));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));

        JLabel icon = new JLabel("⚙");
        icon.setFont(new Font("SansSerif", Font.PLAIN, 42));
        icon.setForeground(MAIN_PINK);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Order Actions");
        title.setFont(new Font("Serif", Font.BOLD, 25));
        title.setForeground(MAIN_PINK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        selectedOrderLabel = new JLabel("No order selected");
        selectedOrderLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        selectedOrderLabel.setForeground(TEXT_GRAY);
        selectedOrderLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusBox = new JComboBox<>(new String[]{
                "Pending",
                "Processing",
                "Shipped",
                "Delivered",
                "Cancelled"
        });
        styleComboBox(statusBox);
        statusBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton detailsBtn = new JButton("View Details");
        styleSecondButton(detailsBtn);
        detailsBtn.setPreferredSize(new Dimension(200, 40));
        detailsBtn.setMaximumSize(new Dimension(200, 40));
        detailsBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton updateBtn = new JButton("Update Status");
        styleMainButton(updateBtn);
        updateBtn.setPreferredSize(new Dimension(200, 42));
        updateBtn.setMaximumSize(new Dimension(200, 42));
        updateBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton refreshBtn = new JButton("Refresh");
        styleButton(refreshBtn);
        refreshBtn.setPreferredSize(new Dimension(200, 38));
        refreshBtn.setMaximumSize(new Dimension(200, 38));
        refreshBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        detailsBtn.addActionListener(e -> showSelectedOrderDetails());
        updateBtn.addActionListener(e -> updateSelectedOrderStatus());
        refreshBtn.addActionListener(e -> loadOrders(searchField.getText().trim()));

        panel.add(icon);
        panel.add(Box.createVerticalStrut(8));
        panel.add(title);
        panel.add(Box.createVerticalStrut(10));
        panel.add(selectedOrderLabel);
        panel.add(Box.createVerticalStrut(18));
        panel.add(detailsBtn);
        panel.add(Box.createVerticalStrut(18));
        panel.add(createSmallLabel("New Status"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(statusBox);
        panel.add(Box.createVerticalStrut(18));
        panel.add(updateBtn);
        panel.add(Box.createVerticalStrut(12));
        panel.add(refreshBtn);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private void loadOrders(String keyword) {
        tableModel.setRowCount(0);
        selectedOrderId = -1;

        if (selectedOrderLabel != null) {
            selectedOrderLabel.setText("No order selected");
        }

        String sql =
                "SELECT o.order_id, o.order_date, o.total_amount, o.order_status, o.shipping_address, " +
                "c.first_name, c.last_name, c.email, " +
                "COALESCE(p.payment_method, 'N/A') AS payment_method " +
                "FROM orders o " +
                "JOIN customer c ON o.customer_id = c.customer_id " +
                "LEFT JOIN payment p ON o.order_id = p.order_id " +
                "WHERE (? = '' OR " +
                "CAST(o.order_id AS CHAR) LIKE ? OR " +
                "LOWER(c.first_name) LIKE ? OR " +
                "LOWER(c.last_name) LIKE ? OR " +
                "LOWER(c.email) LIKE ? OR " +
                "LOWER(o.order_status) LIKE ?) " +
                "ORDER BY o.order_date DESC, o.order_id DESC";

        int count = 0;
        String search = keyword == null ? "" : keyword.trim().toLowerCase();
        String likeSearch = "%" + search + "%";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, search);
            stmt.setString(2, likeSearch);
            stmt.setString(3, likeSearch);
            stmt.setString(4, likeSearch);
            stmt.setString(5, likeSearch);
            stmt.setString(6, likeSearch);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                count++;

                int orderId = rs.getInt("order_id");
                Date orderDate = rs.getDate("order_date");
                double total = rs.getDouble("total_amount");
                String status = rs.getString("order_status");
                String address = rs.getString("shipping_address");
                String customerName = safeText(rs.getString("first_name")) + " " + safeText(rs.getString("last_name"));
                String email = safeText(rs.getString("email"));
                String paymentMethod = safeText(rs.getString("payment_method"));

                tableModel.addRow(new Object[]{
                        orderId,
                        customerName,
                        email,
                        orderDate,
                        formatMoney(total),
                        safeText(status),
                        paymentMethod,
                        safeText(address)
                });
            }

            totalOrdersLabel.setText(count + " order(s)");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void selectOrderFromTable() {
        int row = ordersTable.getSelectedRow();

        if (row < 0) {
            selectedOrderId = -1;
            selectedOrderLabel.setText("No order selected");
            return;
        }

        selectedOrderId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        String currentStatus = tableModel.getValueAt(row, 5).toString();

        selectedOrderLabel.setText("Selected Order #" + selectedOrderId);
        statusBox.setSelectedItem(currentStatus);
    }

    private void updateSelectedOrderStatus() {
        if (selectedOrderId <= 0) {
            JOptionPane.showMessageDialog(this, "Please select an order first");
            return;
        }

        String newStatus = statusBox.getSelectedItem().toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Update Order #" + selectedOrderId + " to " + newStatus + "?",
                "Confirm Update",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "UPDATE orders SET order_status = ? WHERE order_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus);
            stmt.setInt(2, selectedOrderId);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Order status updated successfully 💖");

            loadOrders(searchField.getText().trim());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void showSelectedOrderDetails() {
        if (selectedOrderId <= 0) {
            JOptionPane.showMessageDialog(this, "Please select an order first");
            return;
        }

        JDialog dialog = new JDialog(this, "Order Details", true);
        dialog.setSize(850, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(true);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(BG_COLOR);

        JPanel wrapper = new JPanel(new BorderLayout(0, 15));
        wrapper.setBackground(BG_COLOR);
        wrapper.setBorder(BorderFactory.createEmptyBorder(22, 25, 25, 25));

        JPanel headerCard = createOrderDetailsHeader(selectedOrderId);
        JPanel detailsTableCard = createOrderItemsTable(selectedOrderId);

        wrapper.add(headerCard, BorderLayout.NORTH);
        wrapper.add(detailsTableCard, BorderLayout.CENTER);

        JButton closeBtn = new JButton("Close");
        styleMainButton(closeBtn);
        closeBtn.setPreferredSize(new Dimension(130, 40));
        closeBtn.addActionListener(e -> dialog.dispose());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.add(closeBtn);

        wrapper.add(bottomPanel, BorderLayout.SOUTH);

        dialog.add(wrapper, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private JPanel createOrderDetailsHeader(int orderId) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));

        JLabel title = new JLabel("Order #" + orderId + " Details");
        title.setFont(new Font("Serif", Font.BOLD, 30));
        title.setForeground(MAIN_PINK);

        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 15, 8));
        infoPanel.setOpaque(false);

        String sql =
                "SELECT o.order_id, o.order_date, o.total_amount, o.order_status, o.shipping_address, " +
                "c.first_name, c.last_name, c.email, c.phone_number, " +
                "COALESCE(p.payment_method, 'N/A') AS payment_method, " +
                "COALESCE(p.payment_status, 'N/A') AS payment_status " +
                "FROM orders o " +
                "JOIN customer c ON o.customer_id = c.customer_id " +
                "LEFT JOIN payment p ON o.order_id = p.order_id " +
                "WHERE o.order_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String customerName = safeText(rs.getString("first_name")) + " " + safeText(rs.getString("last_name"));

                infoPanel.add(createInfoLabel("Customer"));
                infoPanel.add(createValueLabel(customerName));

                infoPanel.add(createInfoLabel("Email"));
                infoPanel.add(createValueLabel(safeText(rs.getString("email"))));

                infoPanel.add(createInfoLabel("Phone"));
                infoPanel.add(createValueLabel(safeText(rs.getString("phone_number"))));

                infoPanel.add(createInfoLabel("Date"));
                infoPanel.add(createValueLabel(String.valueOf(rs.getDate("order_date"))));

                infoPanel.add(createInfoLabel("Status"));
                infoPanel.add(createValueLabel(safeText(rs.getString("order_status"))));

                infoPanel.add(createInfoLabel("Payment"));
                infoPanel.add(createValueLabel(safeText(rs.getString("payment_method")) + " / " + safeText(rs.getString("payment_status"))));

                infoPanel.add(createInfoLabel("Total"));
                infoPanel.add(createValueLabel(formatMoney(rs.getDouble("total_amount"))));

                infoPanel.add(createInfoLabel("Address"));
                infoPanel.add(createValueLabel(safeText(rs.getString("shipping_address"))));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        panel.add(title, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(12), BorderLayout.CENTER);
        panel.add(infoPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createOrderItemsTable(int orderId) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        DefaultTableModel detailsModel = new DefaultTableModel(
                new Object[]{"Product", "Size", "Color", "Quantity", "Unit Price", "Subtotal"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable detailsTable = new JTable(detailsModel);
        detailsTable.setRowHeight(32);
        detailsTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        detailsTable.setForeground(TEXT_DARK);
        detailsTable.setSelectionBackground(LIGHT_PINK);
        detailsTable.setSelectionForeground(TEXT_DARK);
        detailsTable.setGridColor(new java.awt.Color(245, 220, 228));
        detailsTable.setShowGrid(true);

        JTableHeader header = detailsTable.getTableHeader();
        header.setBackground(LIGHT_PINK);
        header.setForeground(MAIN_PINK);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 34));

        String sql =
                "SELECT p.product_name, s.size_name, c.color_name, oi.quantity, oi.unit_price, " +
                "(oi.quantity * oi.unit_price) AS subtotal " +
                "FROM order_item oi " +
                "JOIN product_variant pv ON oi.product_variant_id = pv.variant_id " +
                "JOIN product p ON pv.product_id = p.product_id " +
                "LEFT JOIN size s ON pv.size_id = s.size_id " +
                "LEFT JOIN color c ON pv.color_id = c.color_id " +
                "WHERE oi.order_id = ? " +
                "ORDER BY oi.order_item_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                detailsModel.addRow(new Object[]{
                        safeText(rs.getString("product_name")),
                        safeText(rs.getString("size_name")),
                        safeText(rs.getString("color_name")),
                        rs.getInt("quantity"),
                        formatMoney(rs.getDouble("unit_price")),
                        formatMoney(rs.getDouble("subtotal"))
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        JScrollPane scrollPane = new JScrollPane(detailsTable);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(CARD_COLOR);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text + ":");
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(TEXT_GRAY);
        return label;
    }

    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        label.setForeground(TEXT_DARK);
        return label;
    }

    private JLabel createSmallLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(TEXT_GRAY);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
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

    private void styleTextField(JTextField field) {
        field.setPreferredSize(new Dimension(230, 38));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setForeground(TEXT_DARK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    private void styleComboBox(JComboBox<String> box) {
        box.setPreferredSize(new Dimension(200, 38));
        box.setMaximumSize(new Dimension(200, 38));
        box.setBackground(java.awt.Color.WHITE);
        box.setForeground(TEXT_DARK);
        box.setFont(new Font("SansSerif", Font.PLAIN, 14));
        box.setFocusable(false);
        box.setBorder(BorderFactory.createLineBorder(BORDER_PINK));
    }

    private void styleButton(JButton btn) {
        btn.setBackground(LIGHT_PINK);
        btn.setForeground(MAIN_PINK);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createLineBorder(BORDER_PINK));
    }

    private void styleSecondButton(JButton btn) {
        btn.setBackground(SOFT_PINK);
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