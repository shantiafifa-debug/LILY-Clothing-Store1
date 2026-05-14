package clothingstoreapp;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class CartForm extends JFrame {

    private JPanel cartPanel;
    private JLabel totalLabel;
    private JLabel itemsCountLabel;
    private JButton checkoutBtn;
    private double total = 0;
    private int itemsCount = 0;

    private final java.awt.Color BG_COLOR = new java.awt.Color(255, 240, 245);
    private final java.awt.Color CARD_COLOR = java.awt.Color.WHITE;
    private final java.awt.Color MAIN_PINK = new java.awt.Color(214, 105, 135);
    private final java.awt.Color LIGHT_PINK = new java.awt.Color(255, 220, 230);
    private final java.awt.Color SOFT_PINK = new java.awt.Color(255, 248, 250);
    private final java.awt.Color BORDER_PINK = new java.awt.Color(245, 190, 205);
    private final java.awt.Color TEXT_DARK = new java.awt.Color(70, 55, 62);
    private final java.awt.Color TEXT_GRAY = new java.awt.Color(115, 100, 108);

    public CartForm() {
        setTitle("LILY - My Cart");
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

        JLabel title = new JLabel("My Cart");
        title.setFont(new Font("Serif", Font.BOLD, 38));
        title.setForeground(MAIN_PINK);

        JLabel subtitle = new JLabel("Review your favorite LILY picks before checkout");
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

        cartPanel = new JPanel();
        cartPanel.setLayout(new BoxLayout(cartPanel, BoxLayout.Y_AXIS));
        cartPanel.setBackground(BG_COLOR);
        cartPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JScrollPane scrollPane = new JScrollPane(cartPanel);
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

        checkoutBtn.addActionListener(e -> checkout());

        loadCart();
    }

    private JPanel createSummaryPanel() {
        JPanel summaryPanel = new JPanel();
        summaryPanel.setBackground(CARD_COLOR);
        summaryPanel.setPreferredSize(new Dimension(270, 340));
        summaryPanel.setMaximumSize(new Dimension(270, 340));
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK, 1),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));

        JLabel summaryTitle = new JLabel("Cart Summary");
        summaryTitle.setFont(new Font("Serif", Font.BOLD, 25));
        summaryTitle.setForeground(MAIN_PINK);
        summaryTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        itemsCountLabel = new JLabel("0 item(s)");
        itemsCountLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        itemsCountLabel.setForeground(TEXT_GRAY);
        itemsCountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(220, 1));
        separator.setForeground(BORDER_PINK);

        JLabel totalText = new JLabel("Total");
        totalText.setFont(new Font("SansSerif", Font.PLAIN, 16));
        totalText.setForeground(TEXT_GRAY);
        totalText.setAlignmentX(Component.CENTER_ALIGNMENT);

        totalLabel = new JLabel("0.00 JD");
        totalLabel.setFont(new Font("Serif", Font.BOLD, 32));
        totalLabel.setForeground(MAIN_PINK);
        totalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel paymentHint = new JLabel("Choose payment at checkout");
        paymentHint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        paymentHint.setForeground(TEXT_GRAY);
        paymentHint.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel note = new JLabel("Ready to shine?");
        note.setFont(new Font("SansSerif", Font.ITALIC, 13));
        note.setForeground(TEXT_GRAY);
        note.setAlignmentX(Component.CENTER_ALIGNMENT);

        checkoutBtn = new JButton("Checkout");
        styleMainButton(checkoutBtn);
        checkoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        summaryPanel.add(summaryTitle);
        summaryPanel.add(Box.createVerticalStrut(8));
        summaryPanel.add(itemsCountLabel);
        summaryPanel.add(Box.createVerticalStrut(20));
        summaryPanel.add(separator);
        summaryPanel.add(Box.createVerticalStrut(22));
        summaryPanel.add(totalText);
        summaryPanel.add(Box.createVerticalStrut(6));
        summaryPanel.add(totalLabel);
        summaryPanel.add(Box.createVerticalStrut(8));
        summaryPanel.add(paymentHint);
        summaryPanel.add(Box.createVerticalStrut(10));
        summaryPanel.add(note);
        summaryPanel.add(Box.createVerticalGlue());
        summaryPanel.add(checkoutBtn);

        return summaryPanel;
    }

    private void loadCart() {
        cartPanel.removeAll();
        total = 0;
        itemsCount = 0;

        String sql =
                "SELECT ci.cart_item_id, ci.quantity, p.product_name, pv.variant_price, " +
                "pv.stock_quantity, s.size_name, co.color_name " +
                "FROM cart_item ci " +
                "JOIN cart c ON ci.cart_id = c.cart_id " +
                "JOIN product_variant pv ON ci.product_variant_id = pv.variant_id " +
                "JOIN product p ON pv.product_id = p.product_id " +
                "LEFT JOIN size s ON pv.size_id = s.size_id " +
                "LEFT JOIN color co ON pv.color_id = co.color_id " +
                "WHERE c.customer_id = ? " +
                "ORDER BY ci.cart_item_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Session.customerId);
            ResultSet rs = stmt.executeQuery();

            boolean found = false;

            while (rs.next()) {
                found = true;

                int cartItemId = rs.getInt("cart_item_id");
                String productName = rs.getString("product_name");
                int quantity = rs.getInt("quantity");
                double price = rs.getDouble("variant_price");
                int stockQuantity = rs.getInt("stock_quantity");
                String size = rs.getString("size_name");
                String color = rs.getString("color_name");

                total += quantity * price;
                itemsCount += quantity;

                addCartItemCard(cartItemId, productName, quantity, price, stockQuantity, size, color);
            }

            if (!found) {
                showEmptyMessage();
            }

            totalLabel.setText(formatMoney(total));
            itemsCountLabel.setText(itemsCount + " item(s)");
            checkoutBtn.setEnabled(found);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        cartPanel.revalidate();
        cartPanel.repaint();
    }

    private void addCartItemCard(int cartItemId, String name, int quantity, double price,
                                 int stockQuantity, String size, String color) {

        JPanel card = new JPanel(new BorderLayout(20, 0));
        card.setBackground(CARD_COLOR);
        card.setMaximumSize(new Dimension(690, 165));
        card.setPreferredSize(new Dimension(690, 165));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK, 1),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nameRow.setOpaque(false);

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Serif", Font.BOLD, 25));
        nameLabel.setForeground(MAIN_PINK);

        nameRow.add(nameLabel);

        if (stockQuantity <= 0) {
            JLabel soldOut = new JLabel("SOLD OUT");
            soldOut.setOpaque(true);
            soldOut.setBackground(LIGHT_PINK);
            soldOut.setForeground(MAIN_PINK);
            soldOut.setFont(new Font("SansSerif", Font.BOLD, 12));
            soldOut.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            nameRow.add(soldOut);
        } else {
            JLabel stockLabel = new JLabel("Stock: " + stockQuantity);
            stockLabel.setForeground(TEXT_GRAY);
            stockLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
            nameRow.add(stockLabel);
        }

        JLabel detailsLabel = new JLabel(
                "Size: " + safeText(size) + "   |   Color: " + safeText(color)
        );
        detailsLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        detailsLabel.setForeground(TEXT_GRAY);

        JLabel unitPriceLabel = new JLabel("Unit Price: " + formatMoney(price));
        unitPriceLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        unitPriceLabel.setForeground(TEXT_DARK);

        JLabel subtotalLabel = new JLabel("Subtotal: " + formatMoney(price * quantity));
        subtotalLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        subtotalLabel.setForeground(TEXT_DARK);

        infoPanel.add(nameRow);
        infoPanel.add(Box.createVerticalStrut(8));
        infoPanel.add(detailsLabel);
        infoPanel.add(Box.createVerticalStrut(6));
        infoPanel.add(unitPriceLabel);
        infoPanel.add(Box.createVerticalStrut(6));
        infoPanel.add(subtotalLabel);

        JPanel actionPanel = new JPanel();
        actionPanel.setOpaque(false);
        actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.Y_AXIS));
        actionPanel.setPreferredSize(new Dimension(170, 130));

        JPanel quantityPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        quantityPanel.setOpaque(false);

        JButton minusBtn = new JButton("-");
        styleMiniButton(minusBtn);

        JLabel quantityLabel = new JLabel(String.valueOf(quantity));
        quantityLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        quantityLabel.setForeground(TEXT_DARK);
        quantityLabel.setHorizontalAlignment(SwingConstants.CENTER);
        quantityLabel.setPreferredSize(new Dimension(35, 30));

        JButton plusBtn = new JButton("+");
        styleMiniButton(plusBtn);

        if (stockQuantity <= 0) {
            plusBtn.setEnabled(false);
        }

        quantityPanel.add(minusBtn);
        quantityPanel.add(quantityLabel);
        quantityPanel.add(plusBtn);

        JButton removeBtn = new JButton("Remove");
        styleRemoveButton(removeBtn);
        removeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        plusBtn.addActionListener(e -> {
            if (quantity >= stockQuantity) {
                JOptionPane.showMessageDialog(this, "Only " + stockQuantity + " item(s) available in stock");
                return;
            }

            updateQuantity(cartItemId, quantity + 1);
        });

        minusBtn.addActionListener(e -> {
            if (quantity > 1) {
                updateQuantity(cartItemId, quantity - 1);
            } else {
                deleteCartItem(cartItemId);
            }
        });

        removeBtn.addActionListener(e -> deleteCartItem(cartItemId));

        actionPanel.add(Box.createVerticalGlue());
        actionPanel.add(quantityPanel);
        actionPanel.add(Box.createVerticalStrut(14));
        actionPanel.add(removeBtn);
        actionPanel.add(Box.createVerticalGlue());

        card.add(infoPanel, BorderLayout.CENTER);
        card.add(actionPanel, BorderLayout.EAST);

        cartPanel.add(card);
        cartPanel.add(Box.createVerticalStrut(16));
    }

    private void updateQuantity(int cartItemId, int newQuantity) {
        try (Connection conn = DBConnection.getConnection()) {

            int availableStock = getStockForCartItem(conn, cartItemId);

            if (availableStock <= 0) {
                JOptionPane.showMessageDialog(this, "This item is SOLD OUT");
                return;
            }

            if (newQuantity > availableStock) {
                JOptionPane.showMessageDialog(this, "Only " + availableStock + " item(s) available in stock");
                return;
            }

            String sql = "UPDATE cart_item SET quantity = ? WHERE cart_item_id = ?";

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, newQuantity);
                stmt.setInt(2, cartItemId);
                stmt.executeUpdate();
            }

            loadCart();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private int getStockForCartItem(Connection conn, int cartItemId) throws Exception {
        String sql =
                "SELECT pv.stock_quantity " +
                "FROM cart_item ci " +
                "JOIN product_variant pv ON ci.product_variant_id = pv.variant_id " +
                "WHERE ci.cart_item_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cartItemId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("stock_quantity");
            }
        }

        return 0;
    }

    private void deleteCartItem(int cartItemId) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Remove this item from your cart?",
                "Confirm Remove",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM cart_item WHERE cart_item_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, cartItemId);
            stmt.executeUpdate();

            loadCart();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void checkout() {
        String shippingAddress = askShippingAddress();

        if (shippingAddress == null) {
            return;
        }

        String paymentMethod = choosePaymentMethod();

        if (paymentMethod == null) {
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int cartId = getCartId(conn);

                if (!cartHasItems(conn, cartId)) {
                    JOptionPane.showMessageDialog(this, "Your cart is empty");
                    conn.rollback();
                    return;
                }

                checkStockAvailability(conn, cartId);

                double totalAmount = calculateTotal(conn, cartId);
                int orderId = getNextId(conn, "orders", "order_id");

                String insertOrder =
                        "INSERT INTO orders (order_id, order_date, total_amount, order_status, shipping_address, customer_id) " +
                        "VALUES (?, CURDATE(), ?, 'Pending', ?, ?)";

                try (PreparedStatement stmt = conn.prepareStatement(insertOrder)) {
                    stmt.setInt(1, orderId);
                    stmt.setDouble(2, totalAmount);
                    stmt.setString(3, shippingAddress);
                    stmt.setInt(4, Session.customerId);
                    stmt.executeUpdate();
                }

                String selectItems =
                        "SELECT ci.quantity, ci.product_variant_id, pv.variant_price " +
                        "FROM cart_item ci " +
                        "JOIN product_variant pv ON ci.product_variant_id = pv.variant_id " +
                        "WHERE ci.cart_id = ?";

                try (PreparedStatement stmt = conn.prepareStatement(selectItems)) {
                    stmt.setInt(1, cartId);
                    ResultSet rs = stmt.executeQuery();

                    while (rs.next()) {
                        int orderItemId = getNextId(conn, "order_item", "order_item_id");
                        int quantity = rs.getInt("quantity");
                        int variantId = rs.getInt("product_variant_id");
                        double unitPrice = rs.getDouble("variant_price");

                        String insertOrderItem =
                                "INSERT INTO order_item (order_item_id, quantity, unit_price, order_id, product_variant_id) " +
                                "VALUES (?, ?, ?, ?, ?)";

                        try (PreparedStatement insertStmt = conn.prepareStatement(insertOrderItem)) {
                            insertStmt.setInt(1, orderItemId);
                            insertStmt.setInt(2, quantity);
                            insertStmt.setDouble(3, unitPrice);
                            insertStmt.setInt(4, orderId);
                            insertStmt.setInt(5, variantId);
                            insertStmt.executeUpdate();
                        }
                    }
                }

                decreaseStock(conn, cartId);
                createPayment(conn, orderId, totalAmount, paymentMethod);

                String clearCart = "DELETE FROM cart_item WHERE cart_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(clearCart)) {
                    stmt.setInt(1, cartId);
                    stmt.executeUpdate();
                }

                conn.commit();

                JOptionPane.showMessageDialog(
                        this,
                        "Order placed successfully 💖\n" +
                                "Payment Method: " + paymentMethod + "\n" +
                                "Shipping Address: " + shippingAddress
                );

                loadCart();

            } catch (Exception ex) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void checkStockAvailability(Connection conn, int cartId) throws Exception {
        String sql =
                "SELECT p.product_name, ci.quantity, pv.stock_quantity " +
                "FROM cart_item ci " +
                "JOIN product_variant pv ON ci.product_variant_id = pv.variant_id " +
                "JOIN product p ON pv.product_id = p.product_id " +
                "WHERE ci.cart_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cartId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String productName = rs.getString("product_name");
                int requestedQuantity = rs.getInt("quantity");
                int stockQuantity = rs.getInt("stock_quantity");

                if (stockQuantity <= 0) {
                    throw new Exception(productName + " is SOLD OUT");
                }

                if (requestedQuantity > stockQuantity) {
                    throw new Exception(
                            productName + " has only " + stockQuantity +
                                    " item(s) available in stock"
                    );
                }
            }
        }
    }

    private void decreaseStock(Connection conn, int cartId) throws Exception {
        String sql =
                "UPDATE product_variant pv " +
                "JOIN cart_item ci ON pv.variant_id = ci.product_variant_id " +
                "SET pv.stock_quantity = pv.stock_quantity - ci.quantity " +
                "WHERE ci.cart_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cartId);
            stmt.executeUpdate();
        }
    }

    private String askShippingAddress() {
        JDialog dialog = new JDialog(this, "Shipping Address", true);
        dialog.setSize(500, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(BG_COLOR);

        final String[] selectedAddress = {null};

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG_COLOR);
        outer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel container = new JPanel(new BorderLayout(0, 18));
        container.setBackground(CARD_COLOR);
        container.setPreferredSize(new Dimension(410, 270));
        container.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)
        ));

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Shipping Address");
        title.setFont(new Font("Serif", Font.BOLD, 30));
        title.setForeground(MAIN_PINK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Confirm where your order should be delivered");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(subtitle);

        JTextArea addressArea = new JTextArea(getCustomerAddress());
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        addressArea.setForeground(TEXT_DARK);
        addressArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setBorder(null);
        addressScroll.setPreferredSize(new Dimension(350, 85));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttonsPanel.setOpaque(false);

        JButton continueBtn = new JButton("Continue");
        styleMainButton(continueBtn);
        continueBtn.setPreferredSize(new Dimension(130, 38));
        continueBtn.setMaximumSize(new Dimension(130, 38));

        JButton cancelBtn = new JButton("Cancel");
        styleRemoveButton(cancelBtn);
        cancelBtn.setPreferredSize(new Dimension(110, 38));
        cancelBtn.setMaximumSize(new Dimension(110, 38));

        buttonsPanel.add(continueBtn);
        buttonsPanel.add(cancelBtn);

        continueBtn.addActionListener(e -> {
            String address = addressArea.getText().trim();

            if (address.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a shipping address");
                return;
            }

            if (address.length() < 5) {
                JOptionPane.showMessageDialog(dialog, "Shipping address is too short");
                return;
            }

            selectedAddress[0] = address;
            dialog.dispose();
        });

        cancelBtn.addActionListener(e -> {
            selectedAddress[0] = null;
            dialog.dispose();
        });

        container.add(headerPanel, BorderLayout.NORTH);
        container.add(addressScroll, BorderLayout.CENTER);
        container.add(buttonsPanel, BorderLayout.SOUTH);

        outer.add(container);
        dialog.add(outer, BorderLayout.CENTER);
        dialog.setVisible(true);

        return selectedAddress[0];
    }

    private String getCustomerAddress() {
        String sql = "SELECT address FROM customer WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Session.customerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String address = rs.getString("address");

                if (address != null && !address.trim().isEmpty()) {
                    return address.trim();
                }
            }

        } catch (Exception e) {
            System.out.println("Could not load customer address: " + e.getMessage());
        }

        return "";
    }

    private String choosePaymentMethod() {
        JDialog dialog = new JDialog(this, "Choose Payment Method", true);
        dialog.setSize(430, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(BG_COLOR);

        final String[] selectedMethod = {null};

        JPanel container = new JPanel();
        container.setBackground(CARD_COLOR);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK, 1),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));

        JLabel title = new JLabel("Payment Method");
        title.setFont(new Font("Serif", Font.BOLD, 30));
        title.setForeground(MAIN_PINK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("How would you like to pay?");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton cashBtn = new JButton("Cash");
        stylePaymentChoiceButton(cashBtn);

        JButton cardBtn = new JButton("Card");
        stylePaymentChoiceButton(cardBtn);

        JButton cancelBtn = new JButton("Cancel");
        styleRemoveButton(cancelBtn);
        cancelBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        cashBtn.addActionListener(e -> {
            selectedMethod[0] = "Cash";
            dialog.dispose();
        });

        cardBtn.addActionListener(e -> {
            boolean cardAccepted = showCardPaymentDialog();

            if (cardAccepted) {
                selectedMethod[0] = "Card";
                dialog.dispose();
            }
        });

        cancelBtn.addActionListener(e -> {
            selectedMethod[0] = null;
            dialog.dispose();
        });

        container.add(title);
        container.add(Box.createVerticalStrut(6));
        container.add(subtitle);
        container.add(Box.createVerticalStrut(28));
        container.add(cashBtn);
        container.add(Box.createVerticalStrut(12));
        container.add(cardBtn);
        container.add(Box.createVerticalStrut(18));
        container.add(cancelBtn);

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG_COLOR);
        outer.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        outer.add(container);

        dialog.add(outer, BorderLayout.CENTER);
        dialog.setVisible(true);

        return selectedMethod[0];
    }

    private boolean showCardPaymentDialog() {
        JDialog dialog = new JDialog(this, "Card Payment", true);
        dialog.setSize(520, 610);
        dialog.setMinimumSize(new Dimension(520, 610));
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(BG_COLOR);

        final boolean[] accepted = {false};

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG_COLOR);
        outer.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(CARD_COLOR);
        container.setPreferredSize(new Dimension(430, 525));
        container.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK, 1),
                BorderFactory.createEmptyBorder(24, 30, 24, 30)
        ));

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel icon = new JLabel("💳");
        icon.setFont(new Font("SansSerif", Font.PLAIN, 38));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Card Details");
        title.setFont(new Font("Serif", Font.BOLD, 31));
        title.setForeground(MAIN_PINK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Details are checked only, not saved");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(icon);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(subtitle);

        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setOpaque(false);
        fieldsPanel.setLayout(new GridLayout(4, 1, 0, 12));

        JTextField cardNameField = createStyledTextField();
        JTextField cardNumberField = createStyledTextField();
        JTextField expiryField = createStyledTextField();
        JPasswordField cvvField = createStyledPasswordField();

        fieldsPanel.add(createInputGroup("Card Holder Name", cardNameField));
        fieldsPanel.add(createInputGroup("Card Number", cardNumberField));
        fieldsPanel.add(createInputGroup("Expiry Date (MM/YY)", expiryField));
        fieldsPanel.add(createInputGroup("CVV", cvvField));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        buttonsPanel.setOpaque(false);

        JButton payBtn = new JButton("Pay Now");
        styleMainButton(payBtn);
        payBtn.setPreferredSize(new Dimension(145, 42));
        payBtn.setMaximumSize(new Dimension(145, 42));

        JButton cancelBtn = new JButton("Cancel");
        styleRemoveButton(cancelBtn);
        cancelBtn.setPreferredSize(new Dimension(120, 42));
        cancelBtn.setMaximumSize(new Dimension(120, 42));

        buttonsPanel.add(payBtn);
        buttonsPanel.add(cancelBtn);

        payBtn.addActionListener(e -> {
            String cardName = cardNameField.getText().trim();
            String cardNumber = cardNumberField.getText().replaceAll("\\s+", "");
            String expiry = expiryField.getText().trim();
            String cvv = new String(cvvField.getPassword()).trim();

            if (cardName.isEmpty() || cardNumber.isEmpty() || expiry.isEmpty() || cvv.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all card fields");
                return;
            }

            if (!cardNumber.matches("\\d{13,19}")) {
                JOptionPane.showMessageDialog(dialog, "Card number must contain 13 to 19 digits");
                return;
            }

            if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
                JOptionPane.showMessageDialog(dialog, "Expiry date must be in MM/YY format");
                return;
            }

            if (!cvv.matches("\\d{3,4}")) {
                JOptionPane.showMessageDialog(dialog, "CVV must contain 3 or 4 digits");
                return;
            }

            accepted[0] = true;
            dialog.dispose();
        });

        cancelBtn.addActionListener(e -> {
            accepted[0] = false;
            dialog.dispose();
        });

        container.add(headerPanel, BorderLayout.NORTH);
        container.add(fieldsPanel, BorderLayout.CENTER);
        container.add(buttonsPanel, BorderLayout.SOUTH);

        outer.add(container);
        dialog.add(outer, BorderLayout.CENTER);
        dialog.setVisible(true);

        return accepted[0];
    }

    private JPanel createInputGroup(String labelText, JComponent field) {
        JPanel group = new JPanel();
        group.setOpaque(false);
        group.setLayout(new BorderLayout(0, 5));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(TEXT_GRAY);

        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);

        return group;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(330, 38));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setPreferredSize(new Dimension(330, 38));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    private void createPayment(Connection conn, int orderId, double amount, String paymentMethod) throws Exception {
        int paymentId = getNextId(conn, "payment", "payment_id");

        String sql =
                "INSERT INTO payment (payment_id, payment_method, payment_date, payment_status, amount_paid, order_id) " +
                "VALUES (?, ?, CURDATE(), 'Paid', ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, paymentId);
            stmt.setString(2, paymentMethod);
            stmt.setDouble(3, amount);
            stmt.setInt(4, orderId);
            stmt.executeUpdate();
        }
    }

    private int getCartId(Connection conn) throws Exception {
        String sql = "SELECT cart_id FROM cart WHERE customer_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, Session.customerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("cart_id");
            }
        }

        throw new Exception("Cart not found");
    }

    private boolean cartHasItems(Connection conn, int cartId) throws Exception {
        String sql = "SELECT COUNT(*) FROM cart_item WHERE cart_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cartId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }

        return false;
    }

    private double calculateTotal(Connection conn, int cartId) throws Exception {
        String sql =
                "SELECT SUM(ci.quantity * pv.variant_price) AS total " +
                "FROM cart_item ci " +
                "JOIN product_variant pv ON ci.product_variant_id = pv.variant_id " +
                "WHERE ci.cart_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cartId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }
        }

        return 0;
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

    private void showEmptyMessage() {
        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);
        emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
        emptyPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel icon = new JLabel("♡");
        icon.setFont(new Font("Serif", Font.BOLD, 72));
        icon.setForeground(MAIN_PINK);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel empty = new JLabel("Your cart is empty");
        empty.setFont(new Font("Serif", Font.BOLD, 31));
        empty.setForeground(MAIN_PINK);
        empty.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hint = new JLabel("Add some beautiful pieces and come back here");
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

        cartPanel.add(emptyPanel);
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

    private void stylePaymentChoiceButton(JButton btn) {
        btn.setPreferredSize(new Dimension(260, 45));
        btn.setMaximumSize(new Dimension(260, 45));
        btn.setBackground(LIGHT_PINK);
        btn.setForeground(MAIN_PINK);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setBorder(BorderFactory.createLineBorder(BORDER_PINK));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void styleMiniButton(JButton btn) {
        btn.setPreferredSize(new Dimension(38, 30));
        btn.setBackground(LIGHT_PINK);
        btn.setForeground(MAIN_PINK);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setBorder(BorderFactory.createLineBorder(BORDER_PINK));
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