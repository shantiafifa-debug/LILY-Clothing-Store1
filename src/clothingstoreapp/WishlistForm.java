package clothingstoreapp;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class WishlistForm extends JFrame {

    private JPanel wishlistPanel;
    private JLabel itemsCountLabel;

    private final java.awt.Color BG_COLOR = new java.awt.Color(255, 240, 245);
    private final java.awt.Color CARD_COLOR = java.awt.Color.WHITE;
    private final java.awt.Color MAIN_PINK = new java.awt.Color(214, 105, 135);
    private final java.awt.Color LIGHT_PINK = new java.awt.Color(255, 220, 230);
    private final java.awt.Color SOFT_PINK = new java.awt.Color(255, 248, 250);
    private final java.awt.Color BORDER_PINK = new java.awt.Color(245, 190, 205);
    private final java.awt.Color TEXT_DARK = new java.awt.Color(70, 55, 62);
    private final java.awt.Color TEXT_GRAY = new java.awt.Color(115, 100, 108);

    public WishlistForm() {
        setTitle("LILY - Wishlist");
        setSize(1050, 720);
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

        JLabel title = new JLabel("My Wishlist");
        title.setFont(new Font("Serif", Font.BOLD, 38));
        title.setForeground(MAIN_PINK);

        JLabel subtitle = new JLabel("Your saved LILY favorites in one beautiful place");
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

        JPanel mainPanel = new JPanel(new BorderLayout(25, 0));
        mainPanel.setBackground(BG_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(5, 45, 35, 45));

        wishlistPanel = new JPanel();
        wishlistPanel.setLayout(new BoxLayout(wishlistPanel, BoxLayout.Y_AXIS));
        wishlistPanel.setBackground(BG_COLOR);
        wishlistPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JScrollPane scrollPane = new JScrollPane(wishlistPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);

        JPanel summaryPanel = createSummaryPanel();

        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(summaryPanel, BorderLayout.EAST);

        add(mainPanel, BorderLayout.CENTER);

        backBtn.addActionListener(e -> {
            new WelcomeForm().setVisible(true);
            this.dispose();
        });

        loadWishlist();
    }

    private JPanel createSummaryPanel() {
        JPanel summaryPanel = new JPanel();
        summaryPanel.setBackground(CARD_COLOR);
        summaryPanel.setPreferredSize(new Dimension(270, 280));
        summaryPanel.setMaximumSize(new Dimension(270, 280));
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK, 1),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));

        JLabel heartIcon = new JLabel("♡");
        heartIcon.setFont(new Font("Serif", Font.BOLD, 50));
        heartIcon.setForeground(MAIN_PINK);
        heartIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel summaryTitle = new JLabel("Wishlist");
        summaryTitle.setFont(new Font("Serif", Font.BOLD, 25));
        summaryTitle.setForeground(MAIN_PINK);
        summaryTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        itemsCountLabel = new JLabel("0 saved item(s)");
        itemsCountLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        itemsCountLabel.setForeground(TEXT_GRAY);
        itemsCountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel note = new JLabel("Save now, shine later");
        note.setFont(new Font("SansSerif", Font.ITALIC, 13));
        note.setForeground(TEXT_GRAY);
        note.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton shopBtn = new JButton("Shop More");
        styleMainButton(shopBtn);
        shopBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        shopBtn.addActionListener(e -> {
            new ProductsForm().setVisible(true);
            this.dispose();
        });

        summaryPanel.add(heartIcon);
        summaryPanel.add(Box.createVerticalStrut(4));
        summaryPanel.add(summaryTitle);
        summaryPanel.add(Box.createVerticalStrut(8));
        summaryPanel.add(itemsCountLabel);
        summaryPanel.add(Box.createVerticalStrut(16));
        summaryPanel.add(note);
        summaryPanel.add(Box.createVerticalGlue());
        summaryPanel.add(shopBtn);

        return summaryPanel;
    }

    private void loadWishlist() {
        wishlistPanel.removeAll();

        int count = 0;

        String sql =
                "SELECT wi.wishlist_item_id, wi.product_variant_id, p.product_name, " +
                "pv.variant_price, s.size_name, co.color_name " +
                "FROM wishlist_item wi " +
                "JOIN wishlist w ON wi.wishlist_id = w.wishlist_id " +
                "JOIN product_variant pv ON wi.product_variant_id = pv.variant_id " +
                "JOIN product p ON pv.product_id = p.product_id " +
                "LEFT JOIN size s ON pv.size_id = s.size_id " +
                "LEFT JOIN color co ON pv.color_id = co.color_id " +
                "WHERE w.customer_id = ? " +
                "ORDER BY wi.added_at DESC, wi.wishlist_item_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Session.customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                count++;

                int wishlistItemId = rs.getInt("wishlist_item_id");
                int productVariantId = rs.getInt("product_variant_id");
                String name = rs.getString("product_name");
                double price = rs.getDouble("variant_price");
                String size = rs.getString("size_name");
                String color = rs.getString("color_name");

                addWishlistCard(wishlistItemId, productVariantId, name, price, size, color);
            }

            if (count == 0) {
                showEmptyMessage();
            }

            itemsCountLabel.setText(count + " saved item(s)");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        wishlistPanel.revalidate();
        wishlistPanel.repaint();
    }

    private void addWishlistCard(int wishlistItemId, int productVariantId, String name,
                                 double price, String size, String color) {

        JPanel card = new JPanel(new BorderLayout(20, 0));
        card.setBackground(CARD_COLOR);
        card.setMaximumSize(new Dimension(690, 150));
        card.setPreferredSize(new Dimension(690, 150));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK, 1),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Serif", Font.BOLD, 25));
        nameLabel.setForeground(MAIN_PINK);

        JLabel detailsLabel = new JLabel(
                "Size: " + safeText(size) + "   |   Color: " + safeText(color)
        );
        detailsLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        detailsLabel.setForeground(TEXT_GRAY);

        JLabel priceLabel = new JLabel("Price: " + formatMoney(price));
        priceLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        priceLabel.setForeground(TEXT_DARK);

        JLabel savedLabel = new JLabel("Saved to your wishlist ♡");
        savedLabel.setFont(new Font("SansSerif", Font.ITALIC, 13));
        savedLabel.setForeground(TEXT_GRAY);

        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(8));
        infoPanel.add(detailsLabel);
        infoPanel.add(Box.createVerticalStrut(7));
        infoPanel.add(priceLabel);
        infoPanel.add(Box.createVerticalStrut(7));
        infoPanel.add(savedLabel);

        JPanel actionPanel = new JPanel();
        actionPanel.setOpaque(false);
        actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.Y_AXIS));
        actionPanel.setPreferredSize(new Dimension(170, 120));

        JButton moveBtn = new JButton("Move to Cart");
        styleMainButton(moveBtn);
        moveBtn.setPreferredSize(new Dimension(145, 36));
        moveBtn.setMaximumSize(new Dimension(145, 36));
        moveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton removeBtn = new JButton("Remove");
        styleRemoveButton(removeBtn);
        removeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        moveBtn.addActionListener(e -> moveToCart(wishlistItemId, productVariantId));
        removeBtn.addActionListener(e -> deleteWishlistItem(wishlistItemId));

        actionPanel.add(Box.createVerticalGlue());
        actionPanel.add(moveBtn);
        actionPanel.add(Box.createVerticalStrut(12));
        actionPanel.add(removeBtn);
        actionPanel.add(Box.createVerticalGlue());

        card.add(infoPanel, BorderLayout.CENTER);
        card.add(actionPanel, BorderLayout.EAST);

        wishlistPanel.add(card);
        wishlistPanel.add(Box.createVerticalStrut(16));
    }

    private void moveToCart(int wishlistItemId, int productVariantId) {
        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int cartId = getOrCreateCartId(conn);

                String checkSql = "SELECT cart_item_id, quantity FROM cart_item WHERE cart_id = ? AND product_variant_id = ?";
                try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                    checkStmt.setInt(1, cartId);
                    checkStmt.setInt(2, productVariantId);

                    ResultSet rs = checkStmt.executeQuery();

                    if (rs.next()) {
                        int cartItemId = rs.getInt("cart_item_id");
                        int quantity = rs.getInt("quantity") + 1;

                        String updateSql = "UPDATE cart_item SET quantity = ? WHERE cart_item_id = ?";
                        try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                            updateStmt.setInt(1, quantity);
                            updateStmt.setInt(2, cartItemId);
                            updateStmt.executeUpdate();
                        }

                    } else {
                        int cartItemId = getNextId(conn, "cart_item", "cart_item_id");

                        String insertSql = "INSERT INTO cart_item (cart_item_id, quantity, cart_id, product_variant_id) VALUES (?, ?, ?, ?)";
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                            insertStmt.setInt(1, cartItemId);
                            insertStmt.setInt(2, 1);
                            insertStmt.setInt(3, cartId);
                            insertStmt.setInt(4, productVariantId);
                            insertStmt.executeUpdate();
                        }
                    }
                }

                String deleteSql = "DELETE FROM wishlist_item WHERE wishlist_item_id = ?";
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                    deleteStmt.setInt(1, wishlistItemId);
                    deleteStmt.executeUpdate();
                }

                conn.commit();

                JOptionPane.showMessageDialog(this, "Item moved to cart 💖");
                loadWishlist();

            } catch (Exception ex) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, ex.getMessage());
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

    private void deleteWishlistItem(int wishlistItemId) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Remove this item from your wishlist?",
                "Confirm Remove",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM wishlist_item WHERE wishlist_item_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, wishlistItemId);
            stmt.executeUpdate();

            loadWishlist();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void showEmptyMessage() {
        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);
        emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
        emptyPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel icon = new JLabel("♡");
        icon.setFont(new Font("Serif", Font.BOLD, 72));
        icon.setForeground(MAIN_PINK);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel empty = new JLabel("Your wishlist is empty");
        empty.setFont(new Font("Serif", Font.BOLD, 31));
        empty.setForeground(MAIN_PINK);
        empty.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hint = new JLabel("Save your favorite pieces and find them here later");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 15));
        hint.setForeground(TEXT_GRAY);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton shopBtn = new JButton("Shop Now");
        styleMainButton(shopBtn);
        shopBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        shopBtn.addActionListener(e -> {
            new ProductsForm().setVisible(true);
            this.dispose();
        });

        emptyPanel.add(Box.createVerticalStrut(105));
        emptyPanel.add(icon);
        emptyPanel.add(Box.createVerticalStrut(8));
        emptyPanel.add(empty);
        emptyPanel.add(Box.createVerticalStrut(6));
        emptyPanel.add(hint);
        emptyPanel.add(Box.createVerticalStrut(22));
        emptyPanel.add(shopBtn);

        wishlistPanel.add(emptyPanel);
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

    private void styleButton(JButton btn) {
        btn.setPreferredSize(new Dimension(110, 40));
        btn.setBackground(LIGHT_PINK);
        btn.setForeground(MAIN_PINK);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createLineBorder(BORDER_PINK));
    }

    private void styleMainButton(JButton btn) {
        btn.setPreferredSize(new Dimension(210, 45));
        btn.setMaximumSize(new Dimension(210, 45));
        btn.setBackground(MAIN_PINK);
        btn.setForeground(java.awt.Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
        btn.setBorder(BorderFactory.createLineBorder(MAIN_PINK));
    }

    private void styleRemoveButton(JButton btn) {
        btn.setPreferredSize(new Dimension(120, 34));
        btn.setMaximumSize(new Dimension(120, 34));
        btn.setBackground(SOFT_PINK);
        btn.setForeground(MAIN_PINK);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createLineBorder(BORDER_PINK));
    }
}