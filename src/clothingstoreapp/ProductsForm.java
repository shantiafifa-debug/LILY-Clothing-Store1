package clothingstoreapp;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductsForm extends JFrame {

    private JPanel productsPanel;
    private JTextField searchField;
    private JComboBox<String> genderBox;
    private JComboBox<String> priceBox;
    private JLabel resultCountLabel;

    private String currentGender = "All";
    private String currentPrice = "All";

    private final int CARD_WIDTH = 300;
    private final int CARD_HEIGHT = 540;

    private final java.awt.Color BG_COLOR = new java.awt.Color(255, 240, 245);
    private final java.awt.Color CARD_COLOR = java.awt.Color.WHITE;
    private final java.awt.Color MAIN_PINK = new java.awt.Color(214, 105, 135);
    private final java.awt.Color LIGHT_PINK = new java.awt.Color(255, 220, 230);
    private final java.awt.Color SOFT_PINK = new java.awt.Color(255, 248, 250);
    private final java.awt.Color BORDER_PINK = new java.awt.Color(245, 190, 205);
    private final java.awt.Color TEXT_DARK = new java.awt.Color(70, 55, 62);
    private final java.awt.Color TEXT_GRAY = new java.awt.Color(115, 100, 108);

    public ProductsForm() {
        setTitle("LILY - Products");
        setSize(1150, 820);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);

        add(createTopPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        loadProducts();
    }

    private JPanel createTopPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_COLOR);
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 35, 12, 35));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Shop Products");
        title.setFont(new Font("Serif", Font.BOLD, 40));
        title.setForeground(MAIN_PINK);

        JLabel subtitle = new JLabel("Find your perfect LILY piece");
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

        wrapper.add(titlePanel, BorderLayout.WEST);
        wrapper.add(backBtn, BorderLayout.EAST);

        JPanel filtersCard = new JPanel(new BorderLayout(15, 0));
        filtersCard.setBackground(CARD_COLOR);
        filtersCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));

        JPanel filtersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        filtersPanel.setOpaque(false);

        searchField = new JTextField(20);
        styleTextField(searchField);

        genderBox = new JComboBox<>(new String[]{"All", "Women", "Men"});
        styleComboBox(genderBox);

        priceBox = new JComboBox<>(new String[]{"All", "Under 50 JD", "50 - 70 JD", "Above 70 JD"});
        styleComboBox(priceBox);

        JButton searchBtn = new JButton("Search");
        styleMainButton(searchBtn);
        searchBtn.setPreferredSize(new Dimension(105, 38));

        JButton clearBtn = new JButton("Clear");
        styleButton(clearBtn);
        clearBtn.setPreferredSize(new Dimension(90, 38));

        filtersPanel.add(createFilterGroup("Search", searchField));
        filtersPanel.add(createFilterGroup("Gender", genderBox));
        filtersPanel.add(createFilterGroup("Price", priceBox));
        filtersPanel.add(searchBtn);
        filtersPanel.add(clearBtn);

        resultCountLabel = new JLabel("0 product(s)");
        resultCountLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        resultCountLabel.setForeground(MAIN_PINK);

        filtersCard.add(filtersPanel, BorderLayout.CENTER);
        filtersCard.add(resultCountLabel, BorderLayout.EAST);

        JPanel bottomWrapper = new JPanel(new BorderLayout());
        bottomWrapper.setOpaque(false);
        bottomWrapper.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        bottomWrapper.add(filtersCard, BorderLayout.CENTER);

        wrapper.add(bottomWrapper, BorderLayout.SOUTH);

        genderBox.addActionListener(e -> {
            currentGender = genderBox.getSelectedItem().toString();
            loadProducts();
        });

        priceBox.addActionListener(e -> {
            currentPrice = priceBox.getSelectedItem().toString();
            loadProducts();
        });

        searchBtn.addActionListener(e -> loadProducts());
        searchField.addActionListener(e -> loadProducts());

        clearBtn.addActionListener(e -> {
            searchField.setText("");
            genderBox.setSelectedItem("All");
            priceBox.setSelectedItem("All");
            currentGender = "All";
            currentPrice = "All";
            loadProducts();
        });

        return wrapper;
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(8, 35, 35, 35));

        productsPanel = new JPanel();
        productsPanel.setBackground(BG_COLOR);
        productsPanel.setLayout(new BoxLayout(productsPanel, BoxLayout.Y_AXIS));
        productsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 25, 0));

        JScrollPane scroll = new JScrollPane(productsPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_COLOR);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        mainPanel.add(scroll, BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createFilterGroup(String labelText, JComponent component) {
        JPanel group = new JPanel();
        group.setOpaque(false);
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(TEXT_GRAY);

        group.add(label);
        group.add(Box.createVerticalStrut(5));
        group.add(component);

        return group;
    }

    private void loadProducts() {
        productsPanel.removeAll();

        ProductDAO dao = new ProductDAO();
        List<Product> products = dao.getAllProducts();

        String searchText = searchField == null ? "" : searchField.getText().trim().toLowerCase();

        List<JPanel> visibleCards = new ArrayList<>();

        for (Product p : products) {
            if (!isMainLilyProduct(p)) continue;
            if (!matchesSearch(p, searchText)) continue;
            if (!matchesGender(p)) continue;
            if (!matchesPrice(p)) continue;

            visibleCards.add(addProductCard(
                    p.getProduct_id(),
                    p.getImage_url(),
                    p.getProduct_name(),
                    p.getDescription(),
                    p.getBase_price(),
                    getSizes(p.getProduct_name()),
                    getColors(p.getProduct_name())
            ));
        }

        if (visibleCards.isEmpty()) {
            showNoProductsMessage();
        } else {
            addCardsInRows(visibleCards);
        }

        resultCountLabel.setText(visibleCards.size() + " product(s)");

        productsPanel.revalidate();
        productsPanel.repaint();
    }

    private boolean isMainLilyProduct(Product p) {
        return p.getProduct_id() < 10;
    }

    private void addCardsInRows(List<JPanel> cards) {
        int index = 0;

        while (index < cards.size()) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 26, 0));
            rowPanel.setOpaque(false);
            rowPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
            rowPanel.setPreferredSize(new Dimension(1030, CARD_HEIGHT + 10));
            rowPanel.setMaximumSize(new Dimension(1030, CARD_HEIGHT + 10));
            rowPanel.setMinimumSize(new Dimension(1030, CARD_HEIGHT + 10));

            for (int i = 0; i < 3 && index < cards.size(); i++) {
                rowPanel.add(cards.get(index));
                index++;
            }

            productsPanel.add(rowPanel);
            productsPanel.add(Box.createVerticalStrut(22));
        }
    }

    private boolean matchesSearch(Product p, String searchText) {
        if (searchText.isEmpty()) return true;

        String productName = p.getProduct_name() == null ? "" : p.getProduct_name().toLowerCase();
        String description = p.getDescription() == null ? "" : p.getDescription().toLowerCase();

        return productName.contains(searchText) || description.contains(searchText);
    }

    private boolean matchesGender(Product p) {
        if (currentGender.equals("All")) return true;
        if (currentGender.equals("Men")) return p.getCategory_id() == 1;
        if (currentGender.equals("Women")) return p.getCategory_id() == 2;
        return true;
    }

    private boolean matchesPrice(Product p) {
        double price = p.getBase_price();

        if (currentPrice.equals("Under 50 JD")) return price < 50;
        if (currentPrice.equals("50 - 70 JD")) return price >= 50 && price <= 70;
        if (currentPrice.equals("Above 70 JD")) return price > 70;

        return true;
    }

    private int getSelectedVariantStock(int productId, String sizeName, String colorName) {
        String sql =
                "SELECT pv.stock_quantity " +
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
                return rs.getInt("stock_quantity");
            }

        } catch (Exception e) {
            System.out.println("Could not check selected variant stock: " + e.getMessage());
        }

        return 10;
    }

    private int getVariantStock(Connection conn, int variantId) throws Exception {
        String sql = "SELECT stock_quantity FROM product_variant WHERE variant_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, variantId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("stock_quantity");
            }
        }

        return 0;
    }

    private String[] getSizes(String name) {
        switch (name) {
            case "Leather Jacket": return new String[]{"M", "L", "XL"};
            case "Wide Pants": return new String[]{"S", "M", "L"};
            case "Blue Jeans": return new String[]{"M", "L", "XL"};
            case "Burgundy Top": return new String[]{"S", "M", "L"};
            case "Blue Shirt": return new String[]{"M", "L", "XL"};
            case "Burgundy Dress": return new String[]{"S", "M", "L"};
            case "Heels": return new String[]{"37", "38", "39", "40"};
            case "heels": return new String[]{"S", "M", "L"};
            case "Sneakers": return new String[]{"40", "41", "42", "43"};
            case "Black Hoodie": return new String[]{"S", "M", "L", "XL"};
            case "hoodie": return new String[]{"S", "M", "L", "XL"};
            case "dress": return new String[]{"S", "M", "L"};
            case "jacket": return new String[]{"S", "M", "L", "XL"};
            case "Shirt": return new String[]{"S", "M", "L"};
            case "Top": return new String[]{"S", "M", "L"};
            default: return new String[]{"S", "M", "L"};
        }
    }

    private String[] getColors(String name) {
        switch (name) {
            case "Leather Jacket": return new String[]{"Brown", "Black", "White", "Burgundy"};
            case "Wide Pants": return new String[]{"Grey", "Black", "White", "Blue"};
            case "Blue Jeans": return new String[]{"Blue", "Black", "Grey", "White"};
            case "Burgundy Top": return new String[]{"Burgundy", "Black", "White", "Brown"};
            case "Blue Shirt": return new String[]{"Blue", "White", "Green", "Black"};
            case "Burgundy Dress": return new String[]{"Burgundy", "Black", "White", "Brown"};
            case "Heels": return new String[]{"Burgundy", "Black", "White", "Brown"};
            case "heels": return new String[]{"Black", "White", "Burgundy"};
            case "Sneakers": return new String[]{"Green", "White", "Blue", "Black"};
            case "Black Hoodie": return new String[]{"Black", "White", "Blue", "Brown"};
            case "hoodie": return new String[]{"Black", "White", "Blue", "Brown"};
            case "dress": return new String[]{"Black", "White", "Burgundy"};
            case "jacket": return new String[]{"Black", "Brown", "White"};
            case "Shirt": return new String[]{"Black", "White", "Burgundy"};
            case "Top": return new String[]{"Black", "White", "Burgundy"};
            default: return new String[]{"Black", "White"};
        }
    }

    private JPanel addProductCard(int productId, String path, String name, String description, double price,
                                  String[] sizes, String[] colors) {

        JPanel card = new JPanel();
        card.setBackground(CARD_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        card.setMinimumSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        card.setMaximumSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setBackground(SOFT_PINK);
        imagePanel.setPreferredSize(new Dimension(260, 140));
        imagePanel.setMaximumSize(new Dimension(260, 140));
        imagePanel.setMinimumSize(new Dimension(260, 140));
        imagePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        imagePanel.setBorder(BorderFactory.createLineBorder(new java.awt.Color(250, 215, 225)));

        JLabel imageLabel = createImageLabel(path);
        imagePanel.add(imageLabel, BorderLayout.CENTER);

        JPanel badgePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 0));
        badgePanel.setOpaque(false);
        badgePanel.setPreferredSize(new Dimension(260, 32));
        badgePanel.setMaximumSize(new Dimension(260, 32));
        badgePanel.setMinimumSize(new Dimension(260, 32));
        badgePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel availabilityBadge = new JLabel();
        availabilityBadge.setOpaque(true);
        availabilityBadge.setFont(new Font("SansSerif", Font.BOLD, 12));
        availabilityBadge.setBorder(BorderFactory.createEmptyBorder(5, 16, 5, 16));

        badgePanel.add(availabilityBadge);

        JLabel title = new JLabel("<html><center>" + safeText(name) + "</center></html>");
        title.setFont(new Font("Serif", Font.BOLD, 18));
        title.setForeground(MAIN_PINK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setPreferredSize(new Dimension(260, 38));
        title.setMaximumSize(new Dimension(260, 38));
        title.setMinimumSize(new Dimension(260, 38));

        JLabel descLabel = new JLabel("<html><center>" + shortDescription(description) + "</center></html>");
        descLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        descLabel.setForeground(TEXT_GRAY);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descLabel.setHorizontalAlignment(SwingConstants.CENTER);
        descLabel.setPreferredSize(new Dimension(260, 34));
        descLabel.setMaximumSize(new Dimension(260, 34));
        descLabel.setMinimumSize(new Dimension(260, 34));

        JLabel priceLabel = new JLabel(formatMoney(price));
        priceLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        priceLabel.setForeground(TEXT_DARK);
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        priceLabel.setPreferredSize(new Dimension(260, 22));
        priceLabel.setMaximumSize(new Dimension(260, 22));
        priceLabel.setMinimumSize(new Dimension(260, 22));

        JLabel hint = new JLabel();
        hint.setFont(new Font("SansSerif", Font.ITALIC, 12));
        hint.setForeground(TEXT_GRAY);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        hint.setPreferredSize(new Dimension(260, 22));
        hint.setMaximumSize(new Dimension(260, 22));
        hint.setMinimumSize(new Dimension(260, 22));

        JComboBox<String> sizeBox = new JComboBox<>(sizes);
        styleComboBox(sizeBox);
        sizeBox.setPreferredSize(new Dimension(230, 34));
        sizeBox.setMaximumSize(new Dimension(230, 34));
        sizeBox.setMinimumSize(new Dimension(230, 34));
        sizeBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JComboBox<String> colorBox = new JComboBox<>(colors);
        styleComboBox(colorBox);
        colorBox.setPreferredSize(new Dimension(230, 34));
        colorBox.setMaximumSize(new Dimension(230, 34));
        colorBox.setMinimumSize(new Dimension(230, 34));
        colorBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setPreferredSize(new Dimension(240, 40));
        buttonPanel.setMaximumSize(new Dimension(240, 40));
        buttonPanel.setMinimumSize(new Dimension(240, 40));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton cartBtn = new JButton("Cart");
        styleProductMainButton(cartBtn);

        JButton wishBtn = new JButton("Wishlist");
        styleProductSecondButton(wishBtn);

        Runnable updateSelectedAvailability = () -> {
            String selectedSize = sizeBox.getSelectedItem().toString();
            String selectedColor = colorBox.getSelectedItem().toString();

            int selectedStock = getSelectedVariantStock(productId, selectedSize, selectedColor);

            if (selectedStock <= 0) {
                availabilityBadge.setText("SOLD OUT");
                availabilityBadge.setBackground(LIGHT_PINK);
                availabilityBadge.setForeground(MAIN_PINK);

                hint.setText("Selected style is unavailable");

                cartBtn.setText("Sold Out");
                cartBtn.setEnabled(false);
                cartBtn.setBackground(new java.awt.Color(210, 210, 210));
                cartBtn.setForeground(java.awt.Color.WHITE);
            } else {
                availabilityBadge.setText("AVAILABLE");
                availabilityBadge.setBackground(SOFT_PINK);
                availabilityBadge.setForeground(TEXT_GRAY);

                hint.setText("Available stock: " + selectedStock);

                cartBtn.setText("Cart");
                cartBtn.setEnabled(true);
                cartBtn.setBackground(MAIN_PINK);
                cartBtn.setForeground(java.awt.Color.WHITE);
            }
        };

        sizeBox.addActionListener(e -> updateSelectedAvailability.run());
        colorBox.addActionListener(e -> updateSelectedAvailability.run());

        cartBtn.addActionListener(e -> {
            String selectedSize = sizeBox.getSelectedItem().toString();
            String selectedColor = colorBox.getSelectedItem().toString();

            boolean added = addToCart(productId, selectedSize, selectedColor, price);

            if (added) {
                JOptionPane.showMessageDialog(this,
                        name + " added to cart 💖\nSize: " + selectedSize +
                                "\nColor: " + selectedColor +
                                "\nPrice: " + formatMoney(price));
                updateSelectedAvailability.run();
            }
        });

        wishBtn.addActionListener(e -> {
            String selectedSize = sizeBox.getSelectedItem().toString();
            String selectedColor = colorBox.getSelectedItem().toString();

            addToWishlist(productId, selectedSize, selectedColor, price);

            JOptionPane.showMessageDialog(this,
                    name + " added to wishlist ♡\nSize: " + selectedSize +
                            "\nColor: " + selectedColor);
        });

        buttonPanel.add(cartBtn);
        buttonPanel.add(wishBtn);

        card.add(imagePanel);
        card.add(Box.createVerticalStrut(8));
        card.add(badgePanel);
        card.add(Box.createVerticalStrut(6));
        card.add(title);
        card.add(Box.createVerticalStrut(2));
        card.add(descLabel);
        card.add(Box.createVerticalStrut(2));
        card.add(priceLabel);
        card.add(Box.createVerticalStrut(2));
        card.add(hint);
        card.add(Box.createVerticalStrut(5));
        card.add(createSmallLabel("Size"));
        card.add(Box.createVerticalStrut(2));
        card.add(sizeBox);
        card.add(Box.createVerticalStrut(5));
        card.add(createSmallLabel("Color"));
        card.add(Box.createVerticalStrut(2));
        card.add(colorBox);
        card.add(Box.createVerticalStrut(9));
        card.add(buttonPanel);

        updateSelectedAvailability.run();

        return card;
    }

    private JLabel createImageLabel(String path) {
        JLabel imageLabel;

        if (path != null && !path.trim().isEmpty()) {
            File file = new File(path);

            if (file.exists()) {
                ImageIcon icon = new ImageIcon(file.getAbsolutePath());
                Image img = icon.getImage().getScaledInstance(230, 130, Image.SCALE_SMOOTH);
                imageLabel = new JLabel(new ImageIcon(img));
            } else {
                imageLabel = new JLabel("Image not found", SwingConstants.CENTER);
                imageLabel.setForeground(java.awt.Color.RED);
                imageLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
            }
        } else {
            imageLabel = new JLabel("No image", SwingConstants.CENTER);
            imageLabel.setForeground(TEXT_GRAY);
            imageLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        }

        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);

        return imageLabel;
    }

    private JLabel createSmallLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(TEXT_GRAY);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setPreferredSize(new Dimension(260, 18));
        label.setMaximumSize(new Dimension(260, 18));
        label.setMinimumSize(new Dimension(260, 18));
        return label;
    }

    private String shortDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            return "Beautiful LILY piece for your closet";
        }

        String text = description.trim();

        if (text.length() > 70) {
            return text.substring(0, 67) + "...";
        }

        return text;
    }

    private void showNoProductsMessage() {
        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);
        emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
        emptyPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyPanel.setPreferredSize(new Dimension(900, 420));
        emptyPanel.setMaximumSize(new Dimension(900, 420));

        JLabel icon = new JLabel("♡");
        icon.setFont(new Font("Serif", Font.BOLD, 70));
        icon.setForeground(MAIN_PINK);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel empty = new JLabel("No products found");
        empty.setFont(new Font("Serif", Font.BOLD, 30));
        empty.setForeground(MAIN_PINK);
        empty.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hint = new JLabel("Try changing the search or filters");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 15));
        hint.setForeground(TEXT_GRAY);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        emptyPanel.add(Box.createVerticalStrut(110));
        emptyPanel.add(icon);
        emptyPanel.add(Box.createVerticalStrut(8));
        emptyPanel.add(empty);
        emptyPanel.add(Box.createVerticalStrut(6));
        emptyPanel.add(hint);

        productsPanel.add(emptyPanel);
    }

    private boolean addToCart(int productId, String sizeName, String colorName, double price) {
        try (Connection conn = DBConnection.getConnection()) {

            int cartId = getOrCreateCartId(conn);
            int sizeId = getOrCreateSizeId(conn, sizeName);
            int colorId = getOrCreateColorId(conn, colorName);
            int variantId = getOrCreateVariantId(conn, productId, sizeId, colorId, price);

            int stock = getVariantStock(conn, variantId);

            if (stock <= 0) {
                JOptionPane.showMessageDialog(this, "This item is SOLD OUT");
                return false;
            }

            String checkSql = "SELECT cart_item_id, quantity FROM cart_item WHERE cart_id = ? AND product_variant_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, cartId);
                checkStmt.setInt(2, variantId);

                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    int cartItemId = rs.getInt("cart_item_id");
                    int quantity = rs.getInt("quantity");

                    if (quantity + 1 > stock) {
                        JOptionPane.showMessageDialog(this, "Only " + stock + " item(s) available in stock");
                        return false;
                    }

                    String updateSql = "UPDATE cart_item SET quantity = ? WHERE cart_item_id = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setInt(1, quantity + 1);
                        updateStmt.setInt(2, cartItemId);
                        updateStmt.executeUpdate();
                    }

                } else {
                    String insertSql = "INSERT INTO cart_item (cart_item_id, quantity, cart_id, product_variant_id) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setInt(1, getNextId(conn, "cart_item", "cart_item_id"));
                        insertStmt.setInt(2, 1);
                        insertStmt.setInt(3, cartId);
                        insertStmt.setInt(4, variantId);
                        insertStmt.executeUpdate();
                    }
                }
            }

            return true;

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return false;
        }
    }

    private void addToWishlist(int productId, String sizeName, String colorName, double price) {
        try (Connection conn = DBConnection.getConnection()) {

            int wishlistId = getOrCreateWishlistId(conn);
            int sizeId = getOrCreateSizeId(conn, sizeName);
            int colorId = getOrCreateColorId(conn, colorName);
            int variantId = getOrCreateVariantId(conn, productId, sizeId, colorId, price);

            String checkSql = "SELECT wishlist_item_id FROM wishlist_item WHERE wishlist_id = ? AND product_variant_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, wishlistId);
                checkStmt.setInt(2, variantId);

                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Already in wishlist");
                    return;
                }
            }

            String insertSql = "INSERT INTO wishlist_item (wishlist_item_id, added_at, wishlist_id, product_variant_id) VALUES (?, NOW(), ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {
                stmt.setInt(1, getNextId(conn, "wishlist_item", "wishlist_item_id"));
                stmt.setInt(2, wishlistId);
                stmt.setInt(3, variantId);
                stmt.executeUpdate();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private int getOrCreateCartId(Connection conn) throws Exception {
        String selectSql = "SELECT cart_id FROM cart WHERE customer_id = ?";

        try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
            selectStmt.setInt(1, Session.customerId);
            ResultSet rs = selectStmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("cart_id");
            }
        }

        int cartId = getNextId(conn, "cart", "cart_id");

        String insertSql = "INSERT INTO cart (cart_id, created_at, customer_id) VALUES (?, NOW(), ?)";
        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
            insertStmt.setInt(1, cartId);
            insertStmt.setInt(2, Session.customerId);
            insertStmt.executeUpdate();
        }

        return cartId;
    }

    private int getOrCreateWishlistId(Connection conn) throws Exception {
        String sql = "SELECT wishlist_id FROM wishlist WHERE customer_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, Session.customerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("wishlist_id");
            }
        }

        int wishlistId = getNextId(conn, "wishlist", "wishlist_id");

        String insert = "INSERT INTO wishlist (wishlist_id, created_at, customer_id) VALUES (?, NOW(), ?)";
        try (PreparedStatement insertStmt = conn.prepareStatement(insert)) {
            insertStmt.setInt(1, wishlistId);
            insertStmt.setInt(2, Session.customerId);
            insertStmt.executeUpdate();
        }

        return wishlistId;
    }

    private int getOrCreateSizeId(Connection conn, String sizeName) throws Exception {
        String selectSql = "SELECT size_id FROM size WHERE size_name = ?";

        try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
            selectStmt.setString(1, sizeName);
            ResultSet rs = selectStmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("size_id");
            }
        }

        int sizeId = getNextId(conn, "size", "size_id");

        String insertSql = "INSERT INTO size (size_id, size_name) VALUES (?, ?)";
        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
            insertStmt.setInt(1, sizeId);
            insertStmt.setString(2, sizeName);
            insertStmt.executeUpdate();
        }

        return sizeId;
    }

    private int getOrCreateColorId(Connection conn, String colorName) throws Exception {
        String selectSql = "SELECT color_id FROM color WHERE color_name = ?";

        try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
            selectStmt.setString(1, colorName);
            ResultSet rs = selectStmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("color_id");
            }
        }

        int colorId = getNextId(conn, "color", "color_id");

        String insertSql = "INSERT INTO color (color_id, color_name) VALUES (?, ?)";
        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
            insertStmt.setInt(1, colorId);
            insertStmt.setString(2, colorName);
            insertStmt.executeUpdate();
        }

        return colorId;
    }

    private int getOrCreateVariantId(Connection conn, int productId, int sizeId, int colorId, double price) throws Exception {
        String selectSql = "SELECT variant_id, variant_price FROM product_variant WHERE product_id = ? AND size_id = ? AND color_id = ?";

        try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
            selectStmt.setInt(1, productId);
            selectStmt.setInt(2, sizeId);
            selectStmt.setInt(3, colorId);

            ResultSet rs = selectStmt.executeQuery();

            if (rs.next()) {
                int variantId = rs.getInt("variant_id");
                double oldPrice = rs.getDouble("variant_price");

                if (oldPrice == 0 && price > 0) {
                    String updateSql = "UPDATE product_variant SET variant_price = ? WHERE variant_id = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setDouble(1, price);
                        updateStmt.setInt(2, variantId);
                        updateStmt.executeUpdate();
                    }
                }

                return variantId;
            }
        }

        int variantId = getNextId(conn, "product_variant", "variant_id");

        String insertSql = "INSERT INTO product_variant (variant_id, stock_quantity, variant_price, size_id, color_id, product_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
            insertStmt.setInt(1, variantId);
            insertStmt.setInt(2, 10);
            insertStmt.setDouble(3, price);
            insertStmt.setInt(4, sizeId);
            insertStmt.setInt(5, colorId);
            insertStmt.setInt(6, productId);
            insertStmt.executeUpdate();
        }

        return variantId;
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

    private void styleTextField(JTextField field) {
        field.setPreferredSize(new Dimension(210, 36));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    private void styleComboBox(JComboBox<String> box) {
        box.setPreferredSize(new Dimension(150, 36));
        box.setMaximumSize(new Dimension(230, 36));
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

    private void styleMainButton(JButton btn) {
        btn.setBackground(MAIN_PINK);
        btn.setForeground(java.awt.Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createLineBorder(MAIN_PINK));
    }

    private void styleProductMainButton(JButton btn) {
        btn.setPreferredSize(new Dimension(115, 40));
        btn.setMinimumSize(new Dimension(115, 40));
        btn.setBackground(MAIN_PINK);
        btn.setForeground(java.awt.Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createLineBorder(MAIN_PINK));
    }

    private void styleProductSecondButton(JButton btn) {
        btn.setPreferredSize(new Dimension(115, 40));
        btn.setMinimumSize(new Dimension(115, 40));
        btn.setBackground(LIGHT_PINK);
        btn.setForeground(MAIN_PINK);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createLineBorder(BORDER_PINK));
    }

    private String safeText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "N/A";
        }
        return value;
    }

    private String formatMoney(double amount) {
        return String.format("%.2f JD", amount);
    }
}