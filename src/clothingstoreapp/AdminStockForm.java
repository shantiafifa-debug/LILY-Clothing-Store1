package clothingstoreapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminStockForm extends JFrame {

    private JTable stockTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JTextField stockField;
    private JComboBox<String> viewBox;
    private JLabel totalVariantsLabel;
    private JLabel selectedVariantLabel;

    private int selectedVariantId = -1;
    private int selectedProductId = -1;
    private String selectedSize = "";
    private String selectedColor = "";
    private double selectedPrice = 0;

    private final java.awt.Color BG_COLOR = new java.awt.Color(255, 240, 245);
    private final java.awt.Color CARD_COLOR = java.awt.Color.WHITE;
    private final java.awt.Color MAIN_PINK = new java.awt.Color(214, 105, 135);
    private final java.awt.Color LIGHT_PINK = new java.awt.Color(255, 220, 230);
    private final java.awt.Color SOFT_PINK = new java.awt.Color(255, 248, 250);
    private final java.awt.Color BORDER_PINK = new java.awt.Color(245, 190, 205);
    private final java.awt.Color TEXT_DARK = new java.awt.Color(70, 55, 62);
    private final java.awt.Color TEXT_GRAY = new java.awt.Color(115, 100, 108);

    public AdminStockForm() {
        setTitle("LILY - Stock Management");
        setSize(1280, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);

        add(createTopPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        loadStock("");
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BG_COLOR);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 35, 18, 35));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Stock Management");
        title.setFont(new Font("Serif", Font.BOLD, 40));
        title.setForeground(MAIN_PINK);

        JLabel subtitle = new JLabel("Manage existing stock or create new size/color variants");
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

        searchField = new JTextField(20);
        styleTextField(searchField);

        viewBox = new JComboBox<>(new String[]{"Existing Variants Only", "All + New Variants"});
        styleComboBox(viewBox);
        viewBox.setPreferredSize(new Dimension(185, 38));

        JButton searchBtn = new JButton("Search");
        styleMainButton(searchBtn);
        searchBtn.setPreferredSize(new Dimension(105, 38));

        JButton clearBtn = new JButton("Clear");
        styleButton(clearBtn);
        clearBtn.setPreferredSize(new Dimension(90, 38));

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("View:"));
        searchPanel.add(viewBox);
        searchPanel.add(searchBtn);
        searchPanel.add(clearBtn);

        totalVariantsLabel = new JLabel("0 item(s)");
        totalVariantsLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        totalVariantsLabel.setForeground(MAIN_PINK);

        searchBtn.addActionListener(e -> loadStock(searchField.getText().trim()));
        searchField.addActionListener(e -> loadStock(searchField.getText().trim()));
        viewBox.addActionListener(e -> loadStock(searchField.getText().trim()));

        clearBtn.addActionListener(e -> {
            searchField.setText("");
            viewBox.setSelectedItem("Existing Variants Only");
            loadStock("");
        });

        panel.add(searchPanel, BorderLayout.CENTER);
        panel.add(totalVariantsLabel, BorderLayout.EAST);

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
                new Object[]{"Product ID", "Variant ID", "Brand", "Product", "Size", "Color", "Price", "Stock", "Status"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        stockTable = new JTable(tableModel);
        stockTable.setRowHeight(34);
        stockTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        stockTable.setForeground(TEXT_DARK);
        stockTable.setSelectionBackground(LIGHT_PINK);
        stockTable.setSelectionForeground(TEXT_DARK);
        stockTable.setGridColor(new java.awt.Color(245, 220, 228));
        stockTable.setShowGrid(true);

        JTableHeader header = stockTable.getTableHeader();
        header.setBackground(LIGHT_PINK);
        header.setForeground(MAIN_PINK);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 34));

        stockTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        stockTable.getColumnModel().getColumn(1).setPreferredWidth(85);
        stockTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        stockTable.getColumnModel().getColumn(3).setPreferredWidth(210);
        stockTable.getColumnModel().getColumn(4).setPreferredWidth(75);
        stockTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        stockTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        stockTable.getColumnModel().getColumn(7).setPreferredWidth(75);
        stockTable.getColumnModel().getColumn(8).setPreferredWidth(110);

        stockTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectVariantFromTable();
            }
        });

        JScrollPane scrollPane = new JScrollPane(stockTable);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(CARD_COLOR);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_COLOR);
        panel.setPreferredSize(new Dimension(300, 430));
        panel.setMaximumSize(new Dimension(300, 430));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));

        JLabel icon = new JLabel("📦");
        icon.setFont(new Font("SansSerif", Font.PLAIN, 42));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Update Stock");
        title.setFont(new Font("Serif", Font.BOLD, 25));
        title.setForeground(MAIN_PINK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        selectedVariantLabel = new JLabel("No item selected");
        selectedVariantLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        selectedVariantLabel.setForeground(TEXT_GRAY);
        selectedVariantLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel stockLabel = createSmallLabel("New Stock Quantity");

        stockField = new JTextField();
        stockField.setMaximumSize(new Dimension(200, 38));
        stockField.setPreferredSize(new Dimension(200, 38));
        stockField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        stockField.setForeground(TEXT_DARK);
        stockField.setHorizontalAlignment(SwingConstants.CENTER);
        stockField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        JButton updateBtn = new JButton("Save Stock");
        styleMainButton(updateBtn);
        updateBtn.setPreferredSize(new Dimension(200, 42));
        updateBtn.setMaximumSize(new Dimension(200, 42));
        updateBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton soldOutBtn = new JButton("Set Sold Out");
        styleSecondButton(soldOutBtn);
        soldOutBtn.setPreferredSize(new Dimension(200, 38));
        soldOutBtn.setMaximumSize(new Dimension(200, 38));
        soldOutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton refreshBtn = new JButton("Refresh");
        styleButton(refreshBtn);
        refreshBtn.setPreferredSize(new Dimension(200, 38));
        refreshBtn.setMaximumSize(new Dimension(200, 38));
        refreshBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        updateBtn.addActionListener(e -> updateSelectedStock());
        soldOutBtn.addActionListener(e -> setSelectedSoldOut());
        refreshBtn.addActionListener(e -> loadStock(searchField.getText().trim()));

        panel.add(icon);
        panel.add(Box.createVerticalStrut(8));
        panel.add(title);
        panel.add(Box.createVerticalStrut(10));
        panel.add(selectedVariantLabel);
        panel.add(Box.createVerticalStrut(22));
        panel.add(stockLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(stockField);
        panel.add(Box.createVerticalStrut(20));
        panel.add(updateBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(soldOutBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(refreshBtn);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private void loadStock(String keyword) {
        tableModel.setRowCount(0);
        clearSelectionData();

        String search = keyword == null ? "" : keyword.trim().toLowerCase();
        boolean showOnlyExisting = viewBox == null || viewBox.getSelectedItem().toString().equals("Existing Variants Only");

        int count = 0;

        if (showOnlyExisting) {
            count = loadExistingVariants(search);
        } else {
            count = loadAllWithNewVariants(search);
        }

        totalVariantsLabel.setText(count + " item(s)");
    }

    private int loadExistingVariants(String search) {
        int count = 0;

        String sql =
                "SELECT p.product_id, pv.variant_id, p.brand_name, p.product_name, " +
                "s.size_name, c.color_name, pv.variant_price, pv.stock_quantity " +
                "FROM product_variant pv " +
                "JOIN product p ON pv.product_id = p.product_id " +
                "JOIN size s ON pv.size_id = s.size_id " +
                "JOIN color c ON pv.color_id = c.color_id " +
                "WHERE (? = '' OR " +
                "CAST(p.product_id AS CHAR) LIKE ? OR " +
                "CAST(pv.variant_id AS CHAR) LIKE ? OR " +
                "LOWER(p.brand_name) LIKE ? OR " +
                "LOWER(p.product_name) LIKE ? OR " +
                "LOWER(s.size_name) LIKE ? OR " +
                "LOWER(c.color_name) LIKE ?) " +
                "ORDER BY p.product_id ASC, pv.variant_id ASC";

        String likeSearch = "%" + search + "%";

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
                int stock = rs.getInt("stock_quantity");

                tableModel.addRow(new Object[]{
                        rs.getInt("product_id"),
                        rs.getInt("variant_id"),
                        safeText(rs.getString("brand_name")),
                        safeText(rs.getString("product_name")),
                        safeText(rs.getString("size_name")),
                        safeText(rs.getString("color_name")),
                        formatMoney(rs.getDouble("variant_price")),
                        stock,
                        stock <= 0 ? "SOLD OUT" : "Available"
                });

                count++;
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not load existing stock: " + e.getMessage());
        }

        return count;
    }

    private int loadAllWithNewVariants(String search) {
        int count = 0;

        List<StockCatalogItem> products = getDatabaseProducts();

        for (StockCatalogItem item : products) {
            String[] sizes = getSizesForProduct(item.productId, item.productName, item.categoryId);
            String[] colors = getColorsForProduct(item.productId, item.productName);

            for (String size : sizes) {
                for (String color : colors) {
                    if (!matchesSearch(item, size, color, search)) {
                        continue;
                    }

                    VariantInfo variant = getVariantInfo(item.productId, size, color);

                    tableModel.addRow(new Object[]{
                            item.productId,
                            variant.variantId > 0 ? variant.variantId : "New",
                            item.brandName,
                            item.productName,
                            size,
                            color,
                            formatMoney(item.price),
                            variant.variantId > 0 ? variant.stockQuantity : 0,
                            getStatusText(variant)
                    });

                    count++;
                }
            }
        }

        return count;
    }

    private boolean matchesSearch(StockCatalogItem item, String size, String color, String search) {
        if (search.isEmpty()) {
            return true;
        }

        return String.valueOf(item.productId).contains(search)
                || item.brandName.toLowerCase().contains(search)
                || item.productName.toLowerCase().contains(search)
                || size.toLowerCase().contains(search)
                || color.toLowerCase().contains(search);
    }

    private String getStatusText(VariantInfo variant) {
        if (variant.variantId <= 0) {
            return "Not Created";
        }

        if (variant.stockQuantity <= 0) {
            return "SOLD OUT";
        }

        return "Available";
    }

    private List<StockCatalogItem> getDatabaseProducts() {
        List<StockCatalogItem> list = new ArrayList<>();

        String sql =
                "SELECT product_id, product_name, brand_name, base_price, category_id " +
                "FROM product " +
                "ORDER BY product_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new StockCatalogItem(
                        rs.getInt("product_id"),
                        safeText(rs.getString("brand_name")),
                        safeText(rs.getString("product_name")),
                        rs.getDouble("base_price"),
                        rs.getInt("category_id")
                ));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not load products: " + e.getMessage());
        }

        return list;
    }

    private String[] getSizesForProduct(int productId, String productName, int categoryId) {
        List<String> sizes = new ArrayList<>();

        String sql =
                "SELECT DISTINCT s.size_name " +
                "FROM product_variant pv " +
                "JOIN size s ON pv.size_id = s.size_id " +
                "WHERE pv.product_id = ? " +
                "ORDER BY s.size_name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                sizes.add(rs.getString("size_name"));
            }

        } catch (Exception e) {
            System.out.println("Could not load sizes: " + e.getMessage());
        }

        if (!sizes.isEmpty()) {
            return sizes.toArray(new String[0]);
        }

        return defaultSizes(productName, categoryId);
    }

    private String[] getColorsForProduct(int productId, String productName) {
        List<String> colors = new ArrayList<>();

        String sql =
                "SELECT DISTINCT c.color_name " +
                "FROM product_variant pv " +
                "JOIN color c ON pv.color_id = c.color_id " +
                "WHERE pv.product_id = ? " +
                "ORDER BY c.color_name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                colors.add(rs.getString("color_name"));
            }

        } catch (Exception e) {
            System.out.println("Could not load colors: " + e.getMessage());
        }

        if (!colors.isEmpty()) {
            return colors.toArray(new String[0]);
        }

        return defaultColors(productName);
    }

    private String[] defaultSizes(String productName, int categoryId) {
        String name = productName == null ? "" : productName.toLowerCase();

        if (name.contains("sneaker") || name.contains("heels") || name.contains("shoe")) {
            return new String[]{"37", "38", "39", "40", "41"};
        }

        if (name.contains("jacket") || name.contains("hoodie")) {
            return new String[]{"S", "M", "L", "XL"};
        }

        return new String[]{"S", "M", "L"};
    }

    private String[] defaultColors(String productName) {
        String name = productName == null ? "" : productName.toLowerCase();

        if (name.contains("sneaker") || name.contains("shoe")) {
            return new String[]{"White", "Black"};
        }

        if (name.contains("skirt") || name.contains("pants")) {
            return new String[]{"Black", "White", "Beige"};
        }

        if (name.contains("shirt") || name.contains("top")) {
            return new String[]{"Burgundy", "Black", "White"};
        }

        if (name.contains("dress")) {
            return new String[]{"White", "Black", "Pink"};
        }

        if (name.contains("jacket")) {
            return new String[]{"Black", "Brown", "White"};
        }

        if (name.contains("hoodie")) {
            return new String[]{"Black", "White", "Blue"};
        }

        return new String[]{"Black", "White"};
    }

    private VariantInfo getVariantInfo(int productId, String sizeName, String colorName) {
        String sql =
                "SELECT pv.variant_id, pv.stock_quantity, pv.variant_price " +
                "FROM product_variant pv " +
                "JOIN size s ON pv.size_id = s.size_id " +
                "JOIN color c ON pv.color_id = c.color_id " +
                "WHERE pv.product_id = ? AND s.size_name = ? AND c.color_name = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            stmt.setString(2, sizeName);
            stmt.setString(3, colorName);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new VariantInfo(
                        rs.getInt("variant_id"),
                        rs.getInt("stock_quantity"),
                        rs.getDouble("variant_price")
                );
            }

        } catch (Exception e) {
            System.out.println("Could not get variant info: " + e.getMessage());
        }

        return new VariantInfo(-1, 0, 0);
    }

    private void selectVariantFromTable() {
        int row = stockTable.getSelectedRow();

        if (row < 0) {
            clearSelectionData();
            return;
        }

        Object variantValue = tableModel.getValueAt(row, 1);

        if (variantValue.toString().equals("New")) {
            selectedVariantId = -1;
        } else {
            selectedVariantId = Integer.parseInt(variantValue.toString());
        }

        selectedProductId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        selectedSize = tableModel.getValueAt(row, 4).toString();
        selectedColor = tableModel.getValueAt(row, 5).toString();
        selectedPrice = parseMoney(tableModel.getValueAt(row, 6).toString());

        String brand = tableModel.getValueAt(row, 2).toString();
        String product = tableModel.getValueAt(row, 3).toString();
        String stock = tableModel.getValueAt(row, 7).toString();

        selectedVariantLabel.setText("<html><center>" +
                (selectedVariantId > 0 ? "Variant #" + selectedVariantId : "New Variant") +
                "<br>" + brand + " - " + product +
                "<br>" + selectedSize + " / " + selectedColor +
                "</center></html>");

        stockField.setText(stock);
    }

    private void clearSelectionData() {
        selectedVariantId = -1;
        selectedProductId = -1;
        selectedSize = "";
        selectedColor = "";
        selectedPrice = 0;

        if (selectedVariantLabel != null) {
            selectedVariantLabel.setText("No item selected");
        }

        if (stockField != null) {
            stockField.setText("");
        }
    }

    private void updateSelectedStock() {
        if (selectedProductId <= 0 || selectedSize.isEmpty() || selectedColor.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select an item first");
            return;
        }

        String stockText = stockField.getText().trim();

        if (stockText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter stock quantity");
            return;
        }

        if (!stockText.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Stock quantity must be a positive number");
            return;
        }

        int newStock = Integer.parseInt(stockText);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Update stock to " + newStock + "?",
                "Confirm Stock Update",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        saveStock(newStock);
    }

    private void setSelectedSoldOut() {
        if (selectedProductId <= 0 || selectedSize.isEmpty() || selectedColor.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select an item first");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Set this item as SOLD OUT?",
                "Confirm Sold Out",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        saveStock(0);
    }

    private void saveStock(int newStock) {
        try (Connection conn = DBConnection.getConnection()) {
            int sizeId = getOrCreateSizeId(conn, selectedSize);
            int colorId = getOrCreateColorId(conn, selectedColor);

            if (selectedVariantId > 0) {
                updateStockInDatabase(conn, selectedVariantId, newStock);
            } else {
                selectedVariantId = createVariant(conn, selectedProductId, sizeId, colorId, selectedPrice, newStock);
            }

            JOptionPane.showMessageDialog(this, "Stock saved successfully 💖");

            loadStock(searchField.getText().trim());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void updateStockInDatabase(Connection conn, int variantId, int newStock) throws Exception {
        String sql = "UPDATE product_variant SET stock_quantity = ?, variant_price = ? WHERE variant_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newStock);
            stmt.setDouble(2, selectedPrice);
            stmt.setInt(3, variantId);
            stmt.executeUpdate();
        }
    }

    private int createVariant(Connection conn, int productId, int sizeId, int colorId, double price, int stock) throws Exception {
        int variantId = getNextId(conn, "product_variant", "variant_id");

        String sql =
                "INSERT INTO product_variant (variant_id, stock_quantity, variant_price, size_id, color_id, product_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, variantId);
            stmt.setInt(2, stock);
            stmt.setDouble(3, price);
            stmt.setInt(4, sizeId);
            stmt.setInt(5, colorId);
            stmt.setInt(6, productId);
            stmt.executeUpdate();
        }

        return variantId;
    }

    private int getOrCreateSizeId(Connection conn, String sizeName) throws Exception {
        String selectSql = "SELECT size_id FROM size WHERE size_name = ?";

        try (PreparedStatement stmt = conn.prepareStatement(selectSql)) {
            stmt.setString(1, sizeName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("size_id");
            }
        }

        int sizeId = getNextId(conn, "size", "size_id");

        String insertSql = "INSERT INTO size (size_id, size_name) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {
            stmt.setInt(1, sizeId);
            stmt.setString(2, sizeName);
            stmt.executeUpdate();
        }

        return sizeId;
    }

    private int getOrCreateColorId(Connection conn, String colorName) throws Exception {
        String selectSql = "SELECT color_id FROM color WHERE color_name = ?";

        try (PreparedStatement stmt = conn.prepareStatement(selectSql)) {
            stmt.setString(1, colorName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("color_id");
            }
        }

        int colorId = getNextId(conn, "color", "color_id");

        String insertSql = "INSERT INTO color (color_id, color_name) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {
            stmt.setInt(1, colorId);
            stmt.setString(2, colorName);
            stmt.executeUpdate();
        }

        return colorId;
    }

    private int getNextId(Connection conn, String tableName, String columnName) throws Exception {
        String sql = "SELECT MAX(" + columnName + ") FROM " + tableName;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1) + 1;
            }
        }

        return 1;
    }

    private double parseMoney(String moneyText) {
        try {
            return Double.parseDouble(moneyText.replace("JD", "").trim());
        } catch (Exception e) {
            return 0;
        }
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
        box.setPreferredSize(new Dimension(150, 36));
        box.setBackground(java.awt.Color.WHITE);
        box.setForeground(TEXT_DARK);
        box.setFont(new Font("SansSerif", Font.PLAIN, 13));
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

    private static class StockCatalogItem {
        int productId;
        String brandName;
        String productName;
        double price;
        int categoryId;

        StockCatalogItem(int productId, String brandName, String productName, double price, int categoryId) {
            this.productId = productId;
            this.brandName = brandName;
            this.productName = productName;
            this.price = price;
            this.categoryId = categoryId;
        }
    }

    private static class VariantInfo {
        int variantId;
        int stockQuantity;
        double price;

        VariantInfo(int variantId, int stockQuantity, double price) {
            this.variantId = variantId;
            this.stockQuantity = stockQuantity;
            this.price = price;
        }
    }
}