package clothingstoreapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.sql.*;

public class AdminProductsForm extends JFrame {

    private JTable productsTable;
    private DefaultTableModel tableModel;

    private JTextField searchField;
    private JTextField nameField;
    private JTextField brandField;
    private JTextField priceField;
    private JTextField imageField;
    private JTextArea descriptionArea;
    private JComboBox<String> categoryBox;

    private JLabel totalProductsLabel;
    private JLabel selectedProductLabel;

    private int selectedProductId = -1;

    private final java.awt.Color BG_COLOR = new java.awt.Color(255, 240, 245);
    private final java.awt.Color CARD_COLOR = java.awt.Color.WHITE;
    private final java.awt.Color MAIN_PINK = new java.awt.Color(214, 105, 135);
    private final java.awt.Color LIGHT_PINK = new java.awt.Color(255, 220, 230);
    private final java.awt.Color SOFT_PINK = new java.awt.Color(255, 248, 250);
    private final java.awt.Color BORDER_PINK = new java.awt.Color(245, 190, 205);
    private final java.awt.Color TEXT_DARK = new java.awt.Color(70, 55, 62);
    private final java.awt.Color TEXT_GRAY = new java.awt.Color(115, 100, 108);

    public AdminProductsForm() {
        setTitle("LILY - Products Management");
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);

        add(createTopPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        loadProducts("");
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BG_COLOR);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 35, 18, 35));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Products Management");
        title.setFont(new Font("Serif", Font.BOLD, 40));
        title.setForeground(MAIN_PINK);

        JLabel subtitle = new JLabel("Add, edit, search, and manage LILY and brand products");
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
        mainPanel.add(createFormPanel(), BorderLayout.EAST);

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

        totalProductsLabel = new JLabel("0 product(s)");
        totalProductsLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        totalProductsLabel.setForeground(MAIN_PINK);

        searchBtn.addActionListener(e -> loadProducts(searchField.getText().trim()));
        searchField.addActionListener(e -> loadProducts(searchField.getText().trim()));

        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadProducts("");
        });

        panel.add(searchPanel, BorderLayout.CENTER);
        panel.add(totalProductsLabel, BorderLayout.EAST);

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
                new Object[]{"Product ID", "Name", "Brand", "Description", "Price", "Image", "Category"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productsTable = new JTable(tableModel);
        productsTable.setRowHeight(34);
        productsTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        productsTable.setForeground(TEXT_DARK);
        productsTable.setSelectionBackground(LIGHT_PINK);
        productsTable.setSelectionForeground(TEXT_DARK);
        productsTable.setGridColor(new java.awt.Color(245, 220, 228));
        productsTable.setShowGrid(true);

        JTableHeader header = productsTable.getTableHeader();
        header.setBackground(LIGHT_PINK);
        header.setForeground(MAIN_PINK);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 34));

        productsTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        productsTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        productsTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        productsTable.getColumnModel().getColumn(3).setPreferredWidth(240);
        productsTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        productsTable.getColumnModel().getColumn(5).setPreferredWidth(220);
        productsTable.getColumnModel().getColumn(6).setPreferredWidth(85);

        productsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectProductFromTable();
            }
        });

        JScrollPane scrollPane = new JScrollPane(productsTable);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(CARD_COLOR);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JScrollPane createFormPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_COLOR);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)
        ));

        JLabel icon = new JLabel("🛍");
        icon.setFont(new Font("SansSerif", Font.PLAIN, 38));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Product Editor");
        title.setFont(new Font("Serif", Font.BOLD, 25));
        title.setForeground(MAIN_PINK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        selectedProductLabel = new JLabel("New product");
        selectedProductLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        selectedProductLabel.setForeground(TEXT_GRAY);
        selectedProductLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        nameField = new JTextField();
        styleEditorField(nameField);

        brandField = new JTextField();
        styleEditorField(brandField);

        priceField = new JTextField();
        styleEditorField(priceField);

        imageField = new JTextField();
        styleEditorField(imageField);

        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        descriptionArea.setForeground(TEXT_DARK);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));

        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setPreferredSize(new Dimension(260, 85));
        descScroll.setMaximumSize(new Dimension(260, 85));
        descScroll.setMinimumSize(new Dimension(260, 85));
        descScroll.setBorder(null);

        categoryBox = new JComboBox<>(new String[]{"Men", "Women"});
        styleComboBox(categoryBox);
        categoryBox.setMaximumSize(new Dimension(260, 36));
        categoryBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton chooseImageBtn = new JButton("Choose Image");
        styleSecondButton(chooseImageBtn);
        chooseImageBtn.setPreferredSize(new Dimension(260, 38));
        chooseImageBtn.setMaximumSize(new Dimension(260, 38));
        chooseImageBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton saveBtn = new JButton("Save Product");
        styleMainButton(saveBtn);
        saveBtn.setPreferredSize(new Dimension(260, 42));
        saveBtn.setMaximumSize(new Dimension(260, 42));
        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton newBtn = new JButton("New Product");
        styleSecondButton(newBtn);
        newBtn.setPreferredSize(new Dimension(260, 40));
        newBtn.setMaximumSize(new Dimension(260, 40));
        newBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton deleteBtn = new JButton("Delete Product");
        styleDangerButton(deleteBtn);
        deleteBtn.setPreferredSize(new Dimension(260, 40));
        deleteBtn.setMaximumSize(new Dimension(260, 40));
        deleteBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        chooseImageBtn.addActionListener(e -> chooseImage());
        saveBtn.addActionListener(e -> saveProduct());
        newBtn.addActionListener(e -> clearForm());
        deleteBtn.addActionListener(e -> deleteSelectedProduct());

        panel.add(icon);
        panel.add(Box.createVerticalStrut(4));
        panel.add(title);
        panel.add(Box.createVerticalStrut(8));
        panel.add(selectedProductLabel);
        panel.add(Box.createVerticalStrut(12));

        panel.add(createSmallLabel("Product Name"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(nameField);
        panel.add(Box.createVerticalStrut(8));

        panel.add(createSmallLabel("Brand"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(brandField);
        panel.add(Box.createVerticalStrut(8));

        panel.add(createSmallLabel("Description"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(descScroll);
        panel.add(Box.createVerticalStrut(8));

        panel.add(createSmallLabel("Price"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(priceField);
        panel.add(Box.createVerticalStrut(8));

        panel.add(createSmallLabel("Category"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(categoryBox);
        panel.add(Box.createVerticalStrut(8));

        panel.add(createSmallLabel("Image Path"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(imageField);
        panel.add(Box.createVerticalStrut(7));
        panel.add(chooseImageBtn);
        panel.add(Box.createVerticalStrut(16));

        panel.add(saveBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(newBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(deleteBtn);
        panel.add(Box.createVerticalStrut(18));

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setPreferredSize(new Dimension(350, 640));
        scrollPane.setMinimumSize(new Dimension(350, 560));
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(CARD_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        return scrollPane;
    }

    private void loadProducts(String keyword) {
        tableModel.setRowCount(0);

        String sql =
                "SELECT product_id, product_name, brand_name, description, base_price, image_url, category_id " +
                "FROM product " +
                "WHERE (? = '' OR " +
                "CAST(product_id AS CHAR) LIKE ? OR " +
                "LOWER(product_name) LIKE ? OR " +
                "LOWER(brand_name) LIKE ? OR " +
                "LOWER(description) LIKE ? OR " +
                "CASE WHEN category_id = 1 THEN 'men' ELSE 'women' END LIKE ?) " +
                "ORDER BY product_id ASC";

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

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                count++;

                int productId = rs.getInt("product_id");
                String name = safeText(rs.getString("product_name"));
                String brand = safeText(rs.getString("brand_name"));
                String description = safeText(rs.getString("description"));
                double price = rs.getDouble("base_price");
                String image = safeText(rs.getString("image_url"));
                int categoryId = rs.getInt("category_id");

                tableModel.addRow(new Object[]{
                        productId,
                        name,
                        brand,
                        description,
                        formatMoney(price),
                        image,
                        categoryId == 1 ? "Men" : "Women"
                });
            }

            totalProductsLabel.setText(count + " product(s)");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void selectProductFromTable() {
        int row = productsTable.getSelectedRow();

        if (row < 0) {
            return;
        }

        selectedProductId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());

        nameField.setText(tableModel.getValueAt(row, 1).toString());
        brandField.setText(tableModel.getValueAt(row, 2).toString());
        descriptionArea.setText(tableModel.getValueAt(row, 3).toString());
        priceField.setText(tableModel.getValueAt(row, 4).toString().replace("JD", "").trim());
        imageField.setText(tableModel.getValueAt(row, 5).toString());
        categoryBox.setSelectedItem(tableModel.getValueAt(row, 6).toString());

        selectedProductLabel.setText("Editing Product #" + selectedProductId);
    }

    private void clearForm() {
        selectedProductId = -1;
        selectedProductLabel.setText("New product");

        nameField.setText("");
        brandField.setText("LILY");
        descriptionArea.setText("");
        priceField.setText("");
        imageField.setText("");
        categoryBox.setSelectedItem("Women");

        productsTable.clearSelection();
    }

    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose Product Image");

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            imageField.setText(file.getPath());
        }
    }

    private void saveProduct() {
        String name = nameField.getText().trim();
        String brand = brandField.getText().trim();
        String description = descriptionArea.getText().trim();
        String priceText = priceField.getText().trim();
        String image = imageField.getText().trim();
        int categoryId = categoryBox.getSelectedItem().toString().equals("Men") ? 1 : 2;

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter product name");
            return;
        }

        if (brand.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter product brand");
            return;
        }

        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter product description");
            return;
        }

        if (priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter product price");
            return;
        }

        double price;

        try {
            price = Double.parseDouble(priceText);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Price must be a valid number");
            return;
        }

        if (price <= 0) {
            JOptionPane.showMessageDialog(this, "Price must be greater than 0");
            return;
        }

        if (image.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter or choose image path");
            return;
        }

        if (selectedProductId <= 0) {
            addNewProduct(name, brand, description, price, image, categoryId);
        } else {
            updateProduct(name, brand, description, price, image, categoryId);
        }
    }

    private void addNewProduct(String name, String brand, String description, double price, String image, int categoryId) {
        String sql =
                "INSERT INTO product (product_id, product_name, brand_name, description, base_price, image_url, category_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            int newProductId = getNextId(conn, "product", "product_id");

            stmt.setInt(1, newProductId);
            stmt.setString(2, name);
            stmt.setString(3, brand);
            stmt.setString(4, description);
            stmt.setDouble(5, price);
            stmt.setString(6, image);
            stmt.setInt(7, categoryId);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Product added successfully 💖");

            clearForm();
            loadProducts(searchField.getText().trim());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void updateProduct(String name, String brand, String description, double price, String image, int categoryId) {
        String sql =
                "UPDATE product " +
                "SET product_name = ?, brand_name = ?, description = ?, base_price = ?, image_url = ?, category_id = ? " +
                "WHERE product_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setString(2, brand);
            stmt.setString(3, description);
            stmt.setDouble(4, price);
            stmt.setString(5, image);
            stmt.setInt(6, categoryId);
            stmt.setInt(7, selectedProductId);
            stmt.executeUpdate();

            updateVariantPrices(conn, selectedProductId, price);

            JOptionPane.showMessageDialog(this, "Product updated successfully 💖");

            clearForm();
            loadProducts(searchField.getText().trim());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void updateVariantPrices(Connection conn, int productId, double price) throws Exception {
        String sql = "UPDATE product_variant SET variant_price = ? WHERE product_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, price);
            stmt.setInt(2, productId);
            stmt.executeUpdate();
        }
    }

    private void deleteSelectedProduct() {
        if (selectedProductId <= 0) {
            JOptionPane.showMessageDialog(this, "Please select a product first");
            return;
        }

        if (productHasOrders(selectedProductId)) {
            JOptionPane.showMessageDialog(
                    this,
                    "This product has old orders, so it cannot be deleted.\nYou can edit its name, price, brand, description, or stock instead."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete Product #" + selectedProductId + "?\nThis will also remove its cart, wishlist, and stock variants.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            deleteCartItemsForProduct(conn, selectedProductId);
            deleteWishlistItemsForProduct(conn, selectedProductId);
            deleteVariantsForProduct(conn, selectedProductId);
            deleteProduct(conn, selectedProductId);

            conn.commit();

            JOptionPane.showMessageDialog(this, "Product deleted successfully");

            clearForm();
            loadProducts(searchField.getText().trim());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private boolean productHasOrders(int productId) {
        String sql =
                "SELECT COUNT(*) " +
                "FROM order_item oi " +
                "JOIN product_variant pv ON oi.product_variant_id = pv.variant_id " +
                "WHERE pv.product_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        return true;
    }

    private void deleteCartItemsForProduct(Connection conn, int productId) throws Exception {
        String sql =
                "DELETE ci FROM cart_item ci " +
                "JOIN product_variant pv ON ci.product_variant_id = pv.variant_id " +
                "WHERE pv.product_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            stmt.executeUpdate();
        }
    }

    private void deleteWishlistItemsForProduct(Connection conn, int productId) throws Exception {
        String sql =
                "DELETE wi FROM wishlist_item wi " +
                "JOIN product_variant pv ON wi.product_variant_id = pv.variant_id " +
                "WHERE pv.product_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            stmt.executeUpdate();
        }
    }

    private void deleteVariantsForProduct(Connection conn, int productId) throws Exception {
        String sql = "DELETE FROM product_variant WHERE product_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            stmt.executeUpdate();
        }
    }

    private void deleteProduct(Connection conn, int productId) throws Exception {
        String sql = "DELETE FROM product WHERE product_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            stmt.executeUpdate();
        }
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

    private void styleEditorField(JTextField field) {
        field.setMaximumSize(new Dimension(260, 36));
        field.setPreferredSize(new Dimension(260, 36));
        field.setMinimumSize(new Dimension(260, 36));
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(TEXT_DARK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
    }

    private void styleComboBox(JComboBox<String> box) {
        box.setPreferredSize(new Dimension(150, 36));
        box.setMaximumSize(new Dimension(260, 36));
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

    private void styleDangerButton(JButton btn) {
        btn.setBackground(new java.awt.Color(245, 225, 225));
        btn.setForeground(new java.awt.Color(160, 70, 80));
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createLineBorder(new java.awt.Color(220, 150, 160)));
    }

    private void styleMainButton(JButton btn) {
        btn.setBackground(MAIN_PINK);
        btn.setForeground(java.awt.Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createLineBorder(MAIN_PINK));
    }
}