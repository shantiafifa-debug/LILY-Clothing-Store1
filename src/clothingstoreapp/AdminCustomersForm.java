package clothingstoreapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class AdminCustomersForm extends JFrame {

    private JTable customersTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> roleBox;
    private JLabel totalCustomersLabel;
    private JLabel selectedCustomerLabel;

    private int selectedCustomerId = -1;

    private final java.awt.Color BG_COLOR = new java.awt.Color(255, 240, 245);
    private final java.awt.Color CARD_COLOR = java.awt.Color.WHITE;
    private final java.awt.Color MAIN_PINK = new java.awt.Color(214, 105, 135);
    private final java.awt.Color LIGHT_PINK = new java.awt.Color(255, 220, 230);
    private final java.awt.Color SOFT_PINK = new java.awt.Color(255, 248, 250);
    private final java.awt.Color BORDER_PINK = new java.awt.Color(245, 190, 205);
    private final java.awt.Color TEXT_DARK = new java.awt.Color(70, 55, 62);
    private final java.awt.Color TEXT_GRAY = new java.awt.Color(115, 100, 108);

    public AdminCustomersForm() {
        setTitle("LILY - Customers Management");
        setSize(1200, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);

        add(createTopPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        loadCustomers("");
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BG_COLOR);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 35, 18, 35));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Customers Management");
        title.setFont(new Font("Serif", Font.BOLD, 40));
        title.setForeground(MAIN_PINK);

        JLabel subtitle = new JLabel("Manage customers, staff accounts, and admin roles");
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

        leftPanel.add(createFilterPanel(), BorderLayout.NORTH);
        leftPanel.add(createTablePanel(), BorderLayout.CENTER);

        mainPanel.add(leftPanel, BorderLayout.CENTER);
        mainPanel.add(createActionPanel(), BorderLayout.EAST);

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

        searchField = new JTextField(24);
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

        totalCustomersLabel = new JLabel("0 customer(s)");
        totalCustomersLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        totalCustomersLabel.setForeground(MAIN_PINK);

        searchBtn.addActionListener(e -> loadCustomers(searchField.getText().trim()));
        searchField.addActionListener(e -> loadCustomers(searchField.getText().trim()));

        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadCustomers("");
        });

        panel.add(searchPanel, BorderLayout.CENTER);
        panel.add(totalCustomersLabel, BorderLayout.EAST);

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
                new Object[]{"Customer ID", "Name", "Email", "Phone", "Address", "Role", "Orders", "Total Spent"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customersTable = new JTable(tableModel);
        customersTable.setRowHeight(34);
        customersTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        customersTable.setForeground(TEXT_DARK);
        customersTable.setSelectionBackground(LIGHT_PINK);
        customersTable.setSelectionForeground(TEXT_DARK);
        customersTable.setGridColor(new java.awt.Color(245, 220, 228));
        customersTable.setShowGrid(true);

        JTableHeader header = customersTable.getTableHeader();
        header.setBackground(LIGHT_PINK);
        header.setForeground(MAIN_PINK);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 34));

        customersTable.getColumnModel().getColumn(0).setPreferredWidth(85);
        customersTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        customersTable.getColumnModel().getColumn(2).setPreferredWidth(190);
        customersTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        customersTable.getColumnModel().getColumn(4).setPreferredWidth(210);
        customersTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        customersTable.getColumnModel().getColumn(6).setPreferredWidth(75);
        customersTable.getColumnModel().getColumn(7).setPreferredWidth(100);

        customersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectCustomerFromTable();
            }
        });

        JScrollPane scrollPane = new JScrollPane(customersTable);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(CARD_COLOR);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_COLOR);
        panel.setPreferredSize(new Dimension(295, 430));
        panel.setMaximumSize(new Dimension(295, 430));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));

        JLabel icon = new JLabel("👥");
        icon.setFont(new Font("SansSerif", Font.PLAIN, 42));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Update Role");
        title.setFont(new Font("Serif", Font.BOLD, 25));
        title.setForeground(MAIN_PINK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        selectedCustomerLabel = new JLabel("No customer selected");
        selectedCustomerLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        selectedCustomerLabel.setForeground(TEXT_GRAY);
        selectedCustomerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel roleLabel = createSmallLabel("New Role");

        roleBox = new JComboBox<>(new String[]{"Customer", "Staff", "Admin"});
        styleComboBox(roleBox);
        roleBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton updateRoleBtn = new JButton("Save Role");
        styleMainButton(updateRoleBtn);
        updateRoleBtn.setPreferredSize(new Dimension(200, 42));
        updateRoleBtn.setMaximumSize(new Dimension(200, 42));
        updateRoleBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton detailsBtn = new JButton("View Customer");
        styleSecondButton(detailsBtn);
        detailsBtn.setPreferredSize(new Dimension(200, 38));
        detailsBtn.setMaximumSize(new Dimension(200, 38));
        detailsBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton refreshBtn = new JButton("Refresh");
        styleButton(refreshBtn);
        refreshBtn.setPreferredSize(new Dimension(200, 38));
        refreshBtn.setMaximumSize(new Dimension(200, 38));
        refreshBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        updateRoleBtn.addActionListener(e -> updateSelectedCustomerRole());
        detailsBtn.addActionListener(e -> showSelectedCustomerDetails());
        refreshBtn.addActionListener(e -> loadCustomers(searchField.getText().trim()));

        panel.add(icon);
        panel.add(Box.createVerticalStrut(8));
        panel.add(title);
        panel.add(Box.createVerticalStrut(10));
        panel.add(selectedCustomerLabel);
        panel.add(Box.createVerticalStrut(22));
        panel.add(roleLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(roleBox);
        panel.add(Box.createVerticalStrut(20));
        panel.add(updateRoleBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(detailsBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(refreshBtn);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private void loadCustomers(String keyword) {
        tableModel.setRowCount(0);
        selectedCustomerId = -1;

        if (selectedCustomerLabel != null) {
            selectedCustomerLabel.setText("No customer selected");
        }

        String sql =
                "SELECT c.customer_id, c.first_name, c.last_name, c.email, c.phone_number, c.address, c.role, " +
                "COUNT(o.order_id) AS orders_count, " +
                "COALESCE(SUM(o.total_amount), 0) AS total_spent " +
                "FROM customer c " +
                "LEFT JOIN orders o ON c.customer_id = o.customer_id " +
                "WHERE (? = '' OR " +
                "CAST(c.customer_id AS CHAR) LIKE ? OR " +
                "LOWER(c.first_name) LIKE ? OR " +
                "LOWER(c.last_name) LIKE ? OR " +
                "LOWER(c.email) LIKE ? OR " +
                "LOWER(c.phone_number) LIKE ? OR " +
                "LOWER(c.role) LIKE ?) " +
                "GROUP BY c.customer_id, c.first_name, c.last_name, c.email, c.phone_number, c.address, c.role " +
                "ORDER BY c.customer_id ASC";

        String search = keyword == null ? "" : keyword.trim().toLowerCase();
        String likeSearch = "%" + search + "%";
        int count = 0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, search);
            stmt.setString(2, likeSearch);
            stmt.setString(3, likeSearch);
            stmt.setString(4, likeSearch);
            stmt.setString(5, likeSearch);
            stmt.setString(6, likeSearch);
            stmt.setString(7, likeSearch);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                count++;

                int customerId = rs.getInt("customer_id");
                String fullName = safeText(rs.getString("first_name")) + " " + safeText(rs.getString("last_name"));
                String email = safeText(rs.getString("email"));
                String phone = safeText(rs.getString("phone_number"));
                String address = safeText(rs.getString("address"));
                String role = safeText(rs.getString("role"));
                int ordersCount = rs.getInt("orders_count");
                double totalSpent = rs.getDouble("total_spent");

                tableModel.addRow(new Object[]{
                        customerId,
                        fullName,
                        email,
                        phone,
                        address,
                        role,
                        ordersCount,
                        formatMoney(totalSpent)
                });
            }

            totalCustomersLabel.setText(count + " customer(s)");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void selectCustomerFromTable() {
        int row = customersTable.getSelectedRow();

        if (row < 0) {
            selectedCustomerId = -1;
            selectedCustomerLabel.setText("No customer selected");
            return;
        }

        selectedCustomerId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        String name = tableModel.getValueAt(row, 1).toString();
        String role = tableModel.getValueAt(row, 5).toString();

        selectedCustomerLabel.setText("<html><center>Customer #" + selectedCustomerId + "<br>" + name + "</center></html>");
        roleBox.setSelectedItem(role);
    }

    private void updateSelectedCustomerRole() {
        if (selectedCustomerId <= 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer first");
            return;
        }

        String newRole = roleBox.getSelectedItem().toString();

        if (selectedCustomerId == Session.customerId && !newRole.equalsIgnoreCase("Admin")) {
            int confirmSelf = JOptionPane.showConfirmDialog(
                    this,
                    "You are changing your own role.\nIf you remove Admin role, you may lose access.\nContinue?",
                    "Warning",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmSelf != JOptionPane.YES_OPTION) {
                return;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Update Customer #" + selectedCustomerId + " role to " + newRole + "?",
                "Confirm Role Update",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "UPDATE customer SET role = ? WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newRole);
            stmt.setInt(2, selectedCustomerId);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Customer role updated successfully 💖");

            loadCustomers(searchField.getText().trim());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void showSelectedCustomerDetails() {
        if (selectedCustomerId <= 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer first");
            return;
        }

        JDialog dialog = new JDialog(this, "Customer Details", true);
        dialog.setSize(850, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(true);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(BG_COLOR);

        JPanel wrapper = new JPanel(new BorderLayout(0, 15));
        wrapper.setBackground(BG_COLOR);
        wrapper.setBorder(BorderFactory.createEmptyBorder(22, 25, 25, 25));

        JPanel headerCard = createCustomerHeader(selectedCustomerId);
        JPanel ordersCard = createCustomerOrdersTable(selectedCustomerId);

        wrapper.add(headerCard, BorderLayout.NORTH);
        wrapper.add(ordersCard, BorderLayout.CENTER);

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

    private JPanel createCustomerHeader(int customerId) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));

        JLabel title = new JLabel("Customer #" + customerId + " Details");
        title.setFont(new Font("Serif", Font.BOLD, 30));
        title.setForeground(MAIN_PINK);

        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 15, 8));
        infoPanel.setOpaque(false);

        String sql =
                "SELECT c.customer_id, c.first_name, c.last_name, c.email, c.phone_number, c.address, c.role, " +
                "COUNT(o.order_id) AS orders_count, " +
                "COALESCE(SUM(o.total_amount), 0) AS total_spent " +
                "FROM customer c " +
                "LEFT JOIN orders o ON c.customer_id = o.customer_id " +
                "WHERE c.customer_id = ? " +
                "GROUP BY c.customer_id, c.first_name, c.last_name, c.email, c.phone_number, c.address, c.role";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String fullName = safeText(rs.getString("first_name")) + " " + safeText(rs.getString("last_name"));

                infoPanel.add(createInfoLabel("Name"));
                infoPanel.add(createValueLabel(fullName));

                infoPanel.add(createInfoLabel("Email"));
                infoPanel.add(createValueLabel(safeText(rs.getString("email"))));

                infoPanel.add(createInfoLabel("Phone"));
                infoPanel.add(createValueLabel(safeText(rs.getString("phone_number"))));

                infoPanel.add(createInfoLabel("Address"));
                infoPanel.add(createValueLabel(safeText(rs.getString("address"))));

                infoPanel.add(createInfoLabel("Role"));
                infoPanel.add(createValueLabel(safeText(rs.getString("role"))));

                infoPanel.add(createInfoLabel("Orders Count"));
                infoPanel.add(createValueLabel(String.valueOf(rs.getInt("orders_count"))));

                infoPanel.add(createInfoLabel("Total Spent"));
                infoPanel.add(createValueLabel(formatMoney(rs.getDouble("total_spent"))));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        panel.add(title, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(12), BorderLayout.CENTER);
        panel.add(infoPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCustomerOrdersTable(int customerId) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        DefaultTableModel ordersModel = new DefaultTableModel(
                new Object[]{"Order ID", "Date", "Total", "Status", "Payment", "Address"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable ordersTable = new JTable(ordersModel);
        ordersTable.setRowHeight(32);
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

        String sql =
                "SELECT o.order_id, o.order_date, o.total_amount, o.order_status, o.shipping_address, " +
                "COALESCE(p.payment_method, 'N/A') AS payment_method " +
                "FROM orders o " +
                "LEFT JOIN payment p ON o.order_id = p.order_id " +
                "WHERE o.customer_id = ? " +
                "ORDER BY o.order_date DESC, o.order_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                ordersModel.addRow(new Object[]{
                        rs.getInt("order_id"),
                        rs.getDate("order_date"),
                        formatMoney(rs.getDouble("total_amount")),
                        safeText(rs.getString("order_status")),
                        safeText(rs.getString("payment_method")),
                        safeText(rs.getString("shipping_address"))
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        JScrollPane scrollPane = new JScrollPane(ordersTable);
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
        field.setPreferredSize(new Dimension(240, 38));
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