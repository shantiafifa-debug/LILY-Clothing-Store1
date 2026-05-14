package clothingstoreapp;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterForm extends JFrame {

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField addressField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    private final java.awt.Color BG_COLOR = new java.awt.Color(255, 240, 245);
    private final java.awt.Color CARD_COLOR = new java.awt.Color(255, 248, 250);
    private final java.awt.Color MAIN_PINK = new java.awt.Color(214, 105, 135);
    private final java.awt.Color LIGHT_PINK = new java.awt.Color(255, 220, 230);
    private final java.awt.Color BORDER_PINK = new java.awt.Color(245, 190, 205);
    private final java.awt.Color TEXT_DARK = new java.awt.Color(70, 55, 62);
    private final java.awt.Color TEXT_GRAY = new java.awt.Color(115, 100, 108);

    public RegisterForm() {
        setTitle("LILY - Create Account");
        setMinimumSize(new Dimension(600, 720));
        setSize(780, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(BG_COLOR);
        background.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        add(background);

        JPanel panel = new JPanel();
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK, 1),
                BorderFactory.createEmptyBorder(28, 45, 28, 45)
        ));
        panel.setPreferredSize(new Dimension(500, 650));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        background.add(panel);

        JLabel title = new JLabel("Create Account", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 34));
        title.setForeground(MAIN_PINK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Join LILY and start shopping beautifully", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(8));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(25));

        nameField = addField(panel, "Full Name");
        emailField = addField(panel, "Email");
        phoneField = addField(panel, "Phone Number");
        addressField = addField(panel, "Address");
        passwordField = addPasswordField(panel, "Password");
        confirmPasswordField = addPasswordField(panel, "Confirm Password");

        JLabel passwordHint = new JLabel("Password must be at least 6 characters");
        passwordHint.setFont(new Font("SansSerif", Font.ITALIC, 12));
        passwordHint.setForeground(TEXT_GRAY);
        passwordHint.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(passwordHint);

        panel.add(Box.createVerticalStrut(18));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setOpaque(false);

        JButton signUpBtn = new JButton("Sign Up");
        styleMainButton(signUpBtn);

        JButton backBtn = new JButton("Back to Login");
        styleSecondButton(backBtn);

        btnPanel.add(signUpBtn);
        btnPanel.add(backBtn);
        panel.add(btnPanel);

        signUpBtn.addActionListener(e -> createAccount());

        backBtn.addActionListener(e -> {
            new LoginForm().setVisible(true);
            this.dispose();
        });
    }

    private JTextField addField(JPanel panel, String labelText) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(TEXT_DARK);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField field = new JTextField();
        field.setMaximumSize(new Dimension(340, 38));
        field.setPreferredSize(new Dimension(340, 38));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));

        return field;
    }

    private JPasswordField addPasswordField(JPanel panel, String labelText) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(TEXT_DARK);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPasswordField field = new JPasswordField();
        field.setMaximumSize(new Dimension(340, 38));
        field.setPreferredSize(new Dimension(340, 38));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_PINK),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));

        return field;
    }

    private void styleMainButton(JButton btn) {
        btn.setPreferredSize(new Dimension(145, 40));
        btn.setBackground(MAIN_PINK);
        btn.setForeground(java.awt.Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(MAIN_PINK));
    }

    private void styleSecondButton(JButton btn) {
        btn.setPreferredSize(new Dimension(145, 40));
        btn.setBackground(LIGHT_PINK);
        btn.setForeground(MAIN_PINK);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(BORDER_PINK));
    }

    private void createAccount() {
        String fullName = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirm = new String(confirmPasswordField.getPassword()).trim();

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()
                || address.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        if (!fullName.contains(" ")) {
            JOptionPane.showMessageDialog(this, "Please enter your full name: first and last name");
            return;
        }

        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address");
            return;
        }

        if (!isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Phone number must contain 10 to 15 digits");
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match");
            return;
        }

        if (emailExists(email)) {
            JOptionPane.showMessageDialog(this, "This email is already registered");
            return;
        }

        String[] names = fullName.split(" ", 2);
        String firstName = names[0].trim();
        String lastName = names[1].trim();

        CustomerDAO dao = new CustomerDAO();
        int id = dao.getNextId();

        Customer customer = new Customer(
                id,
                firstName,
                lastName,
                email,
                phone,
                password,
                address
        );

        dao.addCustomer(customer);

        JOptionPane.showMessageDialog(this, "Account created successfully 💖");

        new LoginForm().setVisible(true);
        this.dispose();
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private boolean isValidPhone(String phone) {
        return phone.matches("\\d{10,15}");
    }

    private boolean emailExists(String email) {
        String sql = "SELECT customer_id FROM customer WHERE email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            return rs.next();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        return true;
    }
}