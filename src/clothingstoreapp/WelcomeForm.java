package clothingstoreapp;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class WelcomeForm extends JFrame {

    private final java.awt.Color BG_COLOR = new java.awt.Color(255, 240, 245);
    private final java.awt.Color CARD_COLOR = new java.awt.Color(255, 255, 255, 240);
    private final java.awt.Color MAIN_PINK = new java.awt.Color(214, 105, 135);
    private final java.awt.Color LIGHT_PINK = new java.awt.Color(255, 220, 230);
    private final java.awt.Color BORDER_PINK = new java.awt.Color(245, 190, 205);
    private final java.awt.Color TEXT_DARK = new java.awt.Color(70, 55, 62);
    private final java.awt.Color TEXT_GRAY = new java.awt.Color(115, 100, 108);

    public WelcomeForm() {
        setTitle("LILY - Home");
        setMinimumSize(new Dimension(1000, 720));
        setSize(1180, 820);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        BackgroundPanel background = new BackgroundPanel("src/image/home_top.jpeg");
        background.setLayout(new BorderLayout());
        setContentPane(background);

        background.add(createTopPanel(), BorderLayout.NORTH);
        background.add(createScrollableCenterPanel(), BorderLayout.CENTER);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(18, 35, 8, 35));

        JPanel brandPanel = new JPanel();
        brandPanel.setOpaque(false);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("LILY");
        logo.setFont(new Font("Serif", Font.BOLD, 42));
        logo.setForeground(MAIN_PINK);

        JLabel tagline = new JLabel("Fashion that feels like you");
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 15));
        tagline.setForeground(TEXT_GRAY);

        brandPanel.add(logo);
        brandPanel.add(Box.createVerticalStrut(2));
        brandPanel.add(tagline);

        JButton logoutBtn = new JButton("Logout");
        styleLogoutButton(logoutBtn);

        logoutBtn.addActionListener(e -> {
            Session.customerId = 0;
            new LoginForm().setVisible(true);
            this.dispose();
        });

        topPanel.add(brandPanel, BorderLayout.WEST);
        topPanel.add(logoutBtn, BorderLayout.EAST);

        return topPanel;
    }

    private JScrollPane createScrollableCenterPanel() {
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setOpaque(false);
        outerPanel.setBorder(BorderFactory.createEmptyBorder(8, 35, 40, 35));

        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        JPanel welcomeCard = createWelcomeCard();
        welcomeCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel navigationPanel = createNavigationPanel();
        navigationPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(welcomeCard);
        contentPanel.add(Box.createVerticalStrut(26));
        contentPanel.add(navigationPanel);

        outerPanel.add(contentPanel);

        JScrollPane scrollPane = new JScrollPane(outerPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        return scrollPane;
    }

    private JPanel createWelcomeCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(760, 170));
        card.setMaximumSize(new Dimension(760, 170));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK, 1),
                BorderFactory.createEmptyBorder(18, 35, 18, 35)
        ));

        JLabel welcome = new JLabel("Welcome back, " + getCustomerName() + " ♡");
        welcome.setFont(new Font("Serif", Font.BOLD, 35));
        welcome.setForeground(MAIN_PINK);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Your LILY closet is waiting for you");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subtitle.setForeground(TEXT_GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hint = new JLabel("Shop, save favorites, track orders, and review payments in one place");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 14));
        hint.setForeground(TEXT_DARK);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(welcome);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(10));
        card.add(hint);
        card.add(Box.createVerticalGlue());

        return card;
    }

    private JPanel createNavigationPanel() {
        boolean adminOrStaff = isAdminOrStaff();

        JPanel navigationPanel = new JPanel(new GridLayout(0, 3, 24, 26));
        navigationPanel.setOpaque(false);

        int cardCount = adminOrStaff ? 11 : 6;
        int rows = (int) Math.ceil(cardCount / 3.0);
        int panelHeight = rows * 210 + (rows - 1) * 26;

        navigationPanel.setPreferredSize(new Dimension(960, panelHeight));
        navigationPanel.setMaximumSize(new Dimension(960, panelHeight));

        navigationPanel.add(createMenuCard(
                "Shop Products",
                "Browse all LILY items with filters",
                "🛍",
                () -> openProducts()
        ));

        navigationPanel.add(createMenuCard(
                "Brands",
                "Explore curated brand picks",
                "✨",
                () -> openBrands()
        ));

        navigationPanel.add(createMenuCard(
                "My Cart",
                "Review items before checkout",
                "🛒",
                () -> openCart()
        ));

        navigationPanel.add(createMenuCard(
                "Wishlist",
                "Your saved favorite pieces",
                "♡",
                () -> openWishlist()
        ));

        navigationPanel.add(createMenuCard(
                "My Orders",
                "Track your placed orders",
                "📦",
                () -> openOrders()
        ));

        navigationPanel.add(createMenuCard(
                "Payments",
                "View your payment history",
                "💳",
                () -> openPayments()
        ));

        if (adminOrStaff) {
            navigationPanel.add(createMenuCard(
                    "Admin Panel",
                    "Manage customer orders and statuses",
                    "⚙",
                    () -> openAdminPanel()
            ));

            navigationPanel.add(createMenuCard(
                    "Stock Management",
                    "Update quantities by size and color",
                    "📦",
                    () -> openStockManagement()
            ));

            navigationPanel.add(createMenuCard(
                    "Products Management",
                    "Add, edit, and delete store products",
                    "🛍",
                    () -> openProductsManagement()
            ));

            navigationPanel.add(createMenuCard(
                    "Customers Management",
                    "Manage customers, staff, and roles",
                    "👥",
                    () -> openCustomersManagement()
            ));

            navigationPanel.add(createMenuCard(
                    "Reports",
                    "View sales, payments, and inventory insights",
                    "📊",
                    () -> openReports()
            ));
        }

        return navigationPanel;
    }

    private JPanel createMenuCard(String titleText, String descText, String iconText, Runnable action) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(CARD_COLOR);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setPreferredSize(new Dimension(300, 210));
        card.setMinimumSize(new Dimension(300, 210));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JLabel icon = new JLabel(iconText, SwingConstants.CENTER);
        icon.setFont(new Font("SansSerif", Font.PLAIN, 32));
        icon.setForeground(MAIN_PINK);
        icon.setPreferredSize(new Dimension(260, 44));

        JPanel middlePanel = new JPanel();
        middlePanel.setOpaque(false);
        middlePanel.setLayout(new BoxLayout(middlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Serif", Font.BOLD, 25));
        title.setForeground(MAIN_PINK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel desc = new JLabel("<html><div style='text-align:center; width:220px;'>" + descText + "</div></html>");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 13));
        desc.setForeground(TEXT_GRAY);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);
        desc.setHorizontalAlignment(SwingConstants.CENTER);

        middlePanel.add(Box.createVerticalStrut(4));
        middlePanel.add(title);
        middlePanel.add(Box.createVerticalStrut(8));
        middlePanel.add(desc);
        middlePanel.add(Box.createVerticalGlue());

        JButton openBtn = new JButton("Open");
        styleOpenButton(openBtn);
        openBtn.addActionListener(e -> action.run());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setPreferredSize(new Dimension(260, 42));
        buttonPanel.add(openBtn);

        card.add(icon, BorderLayout.NORTH);
        card.add(middlePanel, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.SOUTH);

        MouseAdapter clickAdapter = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new java.awt.Color(255, 248, 250, 245));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(CARD_COLOR);
            }
        };

        card.addMouseListener(clickAdapter);
        icon.addMouseListener(clickAdapter);
        middlePanel.addMouseListener(clickAdapter);
        title.addMouseListener(clickAdapter);
        desc.addMouseListener(clickAdapter);

        return card;
    }

    private void openProducts() {
        new ProductsForm().setVisible(true);
        this.dispose();
    }

    private void openBrands() {
        new BrandsForm().setVisible(true);
        this.dispose();
    }

    private void openCart() {
        new CartForm().setVisible(true);
        this.dispose();
    }

    private void openWishlist() {
        new WishlistForm().setVisible(true);
        this.dispose();
    }

    private void openOrders() {
        new OrdersForm().setVisible(true);
        this.dispose();
    }

    private void openPayments() {
        new PaymentForm().setVisible(true);
        this.dispose();
    }

    private void openAdminPanel() {
        new AdminOrdersForm().setVisible(true);
        this.dispose();
    }

    private void openStockManagement() {
        new AdminStockForm().setVisible(true);
        this.dispose();
    }

    private void openProductsManagement() {
        new AdminProductsForm().setVisible(true);
        this.dispose();
    }

    private void openCustomersManagement() {
        new AdminCustomersForm().setVisible(true);
        this.dispose();
    }

    private void openReports() {
        new AdminReportsForm().setVisible(true);
        this.dispose();
    }

    private String getCustomerName() {
        if (Session.customerId <= 0) {
            return "Beautiful";
        }

        String sql = "SELECT first_name FROM customer WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Session.customerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String name = rs.getString("first_name");

                if (name != null && !name.trim().isEmpty()) {
                    return name.trim();
                }
            }

        } catch (Exception e) {
            System.out.println("Could not load customer name: " + e.getMessage());
        }

        return "Beautiful";
    }

    private boolean isAdminOrStaff() {
        if (Session.customerId <= 0) {
            return false;
        }

        String sql = "SELECT role FROM customer WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Session.customerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");

                if (role == null) {
                    return false;
                }

                role = role.trim();

                return role.equalsIgnoreCase("Admin") || role.equalsIgnoreCase("Staff");
            }

        } catch (Exception e) {
            System.out.println("Could not load customer role: " + e.getMessage());
        }

        return false;
    }

    private void styleOpenButton(JButton btn) {
        btn.setPreferredSize(new Dimension(145, 38));
        btn.setBackground(MAIN_PINK);
        btn.setForeground(java.awt.Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createLineBorder(MAIN_PINK));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void styleLogoutButton(JButton btn) {
        btn.setPreferredSize(new Dimension(120, 42));
        btn.setBackground(LIGHT_PINK);
        btn.setForeground(MAIN_PINK);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createLineBorder(BORDER_PINK));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    class BackgroundPanel extends JPanel {
        private Image image;

        public BackgroundPanel(String path) {
            image = new ImageIcon(path).getImage();
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setColor(BG_COLOR);
            g2.fillRect(0, 0, getWidth(), getHeight());

            if (image != null) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));
                g2.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
            }

            g2.dispose();
        }
    }
}