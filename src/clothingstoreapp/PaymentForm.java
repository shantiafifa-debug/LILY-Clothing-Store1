package clothingstoreapp;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class PaymentForm extends JFrame {

    private JPanel paymentPanel;
    private JLabel totalPaidLabel;
    private JLabel paymentsCountLabel;

    private double totalPaid = 0;
    private int paymentsCount = 0;

    private final java.awt.Color BG_COLOR = new java.awt.Color(255, 240, 245);
    private final java.awt.Color CARD_COLOR = java.awt.Color.WHITE;
    private final java.awt.Color MAIN_PINK = new java.awt.Color(214, 105, 135);
    private final java.awt.Color LIGHT_PINK = new java.awt.Color(255, 220, 230);
    private final java.awt.Color SOFT_PINK = new java.awt.Color(255, 248, 250);
    private final java.awt.Color BORDER_PINK = new java.awt.Color(245, 190, 205);
    private final java.awt.Color TEXT_DARK = new java.awt.Color(70, 55, 62);
    private final java.awt.Color TEXT_GRAY = new java.awt.Color(115, 100, 108);

    public PaymentForm() {
        setTitle("LILY - Payments");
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

        JLabel title = new JLabel("My Payments");
        title.setFont(new Font("Serif", Font.BOLD, 38));
        title.setForeground(MAIN_PINK);

        JLabel subtitle = new JLabel("Your LILY payment history, beautifully organized");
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

        paymentPanel = new JPanel();
        paymentPanel.setLayout(new BoxLayout(paymentPanel, BoxLayout.Y_AXIS));
        paymentPanel.setBackground(BG_COLOR);
        paymentPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JScrollPane scrollPane = new JScrollPane(paymentPanel);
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

        loadPayments();
    }

    private JPanel createSummaryPanel() {
        JPanel summaryPanel = new JPanel();
        summaryPanel.setBackground(CARD_COLOR);
        summaryPanel.setPreferredSize(new Dimension(270, 310));
        summaryPanel.setMaximumSize(new Dimension(270, 310));
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK, 1),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));

        JLabel icon = new JLabel("💳");
        icon.setFont(new Font("SansSerif", Font.PLAIN, 42));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel summaryTitle = new JLabel("Payment Summary");
        summaryTitle.setFont(new Font("Serif", Font.BOLD, 24));
        summaryTitle.setForeground(MAIN_PINK);
        summaryTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        paymentsCountLabel = new JLabel("0 payment(s)");
        paymentsCountLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        paymentsCountLabel.setForeground(TEXT_GRAY);
        paymentsCountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(220, 1));
        separator.setForeground(BORDER_PINK);

        JLabel totalText = new JLabel("Total Paid");
        totalText.setFont(new Font("SansSerif", Font.PLAIN, 16));
        totalText.setForeground(TEXT_GRAY);
        totalText.setAlignmentX(Component.CENTER_ALIGNMENT);

        totalPaidLabel = new JLabel("0.00 JD");
        totalPaidLabel.setFont(new Font("Serif", Font.BOLD, 31));
        totalPaidLabel.setForeground(MAIN_PINK);
        totalPaidLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel note = new JLabel("Paid with love");
        note.setFont(new Font("SansSerif", Font.ITALIC, 13));
        note.setForeground(TEXT_GRAY);
        note.setAlignmentX(Component.CENTER_ALIGNMENT);

        summaryPanel.add(icon);
        summaryPanel.add(Box.createVerticalStrut(8));
        summaryPanel.add(summaryTitle);
        summaryPanel.add(Box.createVerticalStrut(8));
        summaryPanel.add(paymentsCountLabel);
        summaryPanel.add(Box.createVerticalStrut(20));
        summaryPanel.add(separator);
        summaryPanel.add(Box.createVerticalStrut(22));
        summaryPanel.add(totalText);
        summaryPanel.add(Box.createVerticalStrut(6));
        summaryPanel.add(totalPaidLabel);
        summaryPanel.add(Box.createVerticalStrut(10));
        summaryPanel.add(note);

        return summaryPanel;
    }

    private void loadPayments() {
        paymentPanel.removeAll();

        totalPaid = 0;
        paymentsCount = 0;

        String sql =
                "SELECT pay.payment_id, pay.payment_method, pay.payment_date, " +
                "pay.payment_status, pay.amount_paid, o.order_id, o.order_status " +
                "FROM payment pay " +
                "JOIN orders o ON pay.order_id = o.order_id " +
                "WHERE o.customer_id = ? " +
                "ORDER BY pay.payment_date DESC, pay.payment_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Session.customerId);
            ResultSet rs = stmt.executeQuery();

            boolean found = false;

            while (rs.next()) {
                found = true;
                paymentsCount++;

                int paymentId = rs.getInt("payment_id");
                int orderId = rs.getInt("order_id");
                String method = rs.getString("payment_method");
                Timestamp date = rs.getTimestamp("payment_date");
                String paymentStatus = rs.getString("payment_status");
                String orderStatus = rs.getString("order_status");
                double amount = rs.getDouble("amount_paid");

                totalPaid += amount;

                addPaymentCard(paymentId, orderId, method, date, paymentStatus, orderStatus, amount);
            }

            if (!found) {
                showEmptyMessage();
            }

            totalPaidLabel.setText(formatMoney(totalPaid));
            paymentsCountLabel.setText(paymentsCount + " payment(s)");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        paymentPanel.revalidate();
        paymentPanel.repaint();
    }

    private void addPaymentCard(int paymentId, int orderId, String method,
                                Timestamp date, String paymentStatus,
                                String orderStatus, double amount) {

        JPanel card = new JPanel(new BorderLayout(22, 0));
        card.setBackground(CARD_COLOR);
        card.setMaximumSize(new Dimension(690, 170));
        card.setPreferredSize(new Dimension(690, 170));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK, 1),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));

        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel paymentTitle = new JLabel("Payment #" + paymentId);
        paymentTitle.setFont(new Font("Serif", Font.BOLD, 26));
        paymentTitle.setForeground(MAIN_PINK);

        JLabel statusBadge = new JLabel(safeText(paymentStatus));
        statusBadge.setOpaque(true);
        statusBadge.setHorizontalAlignment(SwingConstants.CENTER);
        statusBadge.setFont(new Font("SansSerif", Font.BOLD, 13));
        statusBadge.setForeground(MAIN_PINK);
        statusBadge.setBackground(LIGHT_PINK);
        statusBadge.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));

        headerPanel.add(paymentTitle, BorderLayout.WEST);
        headerPanel.add(statusBadge, BorderLayout.EAST);

        leftPanel.add(headerPanel);
        leftPanel.add(Box.createVerticalStrut(14));

        JPanel detailsPanel = new JPanel(new GridLayout(0, 2, 18, 8));
        detailsPanel.setOpaque(false);

        detailsPanel.add(createInfoLabel("Order"));
        detailsPanel.add(createValueLabel("#" + orderId));

        detailsPanel.add(createInfoLabel("Method"));
        detailsPanel.add(createValueLabel(safeText(method)));

        detailsPanel.add(createInfoLabel("Payment Date"));
        detailsPanel.add(createValueLabel(formatDate(date)));

        detailsPanel.add(createInfoLabel("Order Status"));
        detailsPanel.add(createValueLabel(safeText(orderStatus)));

        leftPanel.add(detailsPanel);

        JPanel rightPanel = new JPanel();
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(170, 135));
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, BORDER_PINK),
                BorderFactory.createEmptyBorder(10, 20, 10, 0)
        ));

        JLabel amountText = new JLabel("Amount");
        amountText.setFont(new Font("SansSerif", Font.PLAIN, 14));
        amountText.setForeground(TEXT_GRAY);
        amountText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel amountValue = new JLabel(formatMoney(amount));
        amountValue.setFont(new Font("Serif", Font.BOLD, 27));
        amountValue.setForeground(MAIN_PINK);
        amountValue.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel note = new JLabel("Completed");
        note.setFont(new Font("SansSerif", Font.ITALIC, 12));
        note.setForeground(TEXT_GRAY);
        note.setAlignmentX(Component.CENTER_ALIGNMENT);

        rightPanel.add(Box.createVerticalGlue());
        rightPanel.add(amountText);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(amountValue);
        rightPanel.add(Box.createVerticalStrut(7));
        rightPanel.add(note);
        rightPanel.add(Box.createVerticalGlue());

        card.add(leftPanel, BorderLayout.CENTER);
        card.add(rightPanel, BorderLayout.EAST);

        paymentPanel.add(card);
        paymentPanel.add(Box.createVerticalStrut(16));
    }

    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text + ":");
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setForeground(TEXT_GRAY);
        return label;
    }

    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 15));
        label.setForeground(TEXT_DARK);
        return label;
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

        JLabel empty = new JLabel("No payments yet");
        empty.setFont(new Font("Serif", Font.BOLD, 31));
        empty.setForeground(MAIN_PINK);
        empty.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hint = new JLabel("Your payment history will appear here after checkout");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 15));
        hint.setForeground(TEXT_GRAY);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton shopBtn = new JButton("Start Shopping");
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

        paymentPanel.add(emptyPanel);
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
}