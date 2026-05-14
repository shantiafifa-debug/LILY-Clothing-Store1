package clothingstoreapp;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginForm extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    public LoginForm() {
        setTitle("LILY - Login");
        setMinimumSize(new Dimension(900, 550));
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new java.awt.Color(255, 240, 245));
        add(mainPanel);

        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(new java.awt.Color(255, 248, 250));
        leftPanel.setPreferredSize(new Dimension(380, 550));
        mainPanel.add(leftPanel, BorderLayout.WEST);

        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        leftPanel.add(formPanel);

        JLabel title = new JLabel("Welcome Back", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 34));
        title.setForeground(new java.awt.Color(214, 105, 135));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Login to continue to LILY", SwingConstants.CENTER);
        subtitle.setForeground(new java.awt.Color(120, 90, 100));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        formPanel.add(title);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(subtitle);
        formPanel.add(Box.createVerticalStrut(30));

        emailField = addField(formPanel, "Email");
        passwordField = addPasswordField(formPanel, "Password");

        JButton loginBtn = new JButton("Login");
        styleMainButton(loginBtn);
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(loginBtn);

        JButton createBtn = new JButton("Create Account");
        styleSecondButton(createBtn);
        createBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(createBtn);

        JLabel hint = new JLabel("Ready to shine?");
        hint.setFont(new Font("Serif", Font.ITALIC, 22));
        hint.setForeground(new java.awt.Color(214, 105, 135));
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(Box.createVerticalStrut(25));
        formPanel.add(hint);

        ImagePanel imagePanel = new ImagePanel("C:\\Users\\User\\Documents\\NetBeansProjects\\ClothingStoreApp\\src\\image\\login_bg.png");
        mainPanel.add(imagePanel, BorderLayout.CENTER);

        loginBtn.addActionListener(e -> login());
        createBtn.addActionListener(e -> {
            new RegisterForm().setVisible(true);
            this.dispose();
        });
    }

    private JTextField addField(JPanel panel, String labelText) {
        JLabel label = new JLabel(labelText);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField field = new JTextField();
        field.setMaximumSize(new Dimension(260, 38));
        field.setPreferredSize(new Dimension(260, 38));

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(15));

        return field;
    }

    private JPasswordField addPasswordField(JPanel panel, String labelText) {
        JLabel label = new JLabel(labelText);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPasswordField field = new JPasswordField();
        field.setMaximumSize(new Dimension(260, 38));
        field.setPreferredSize(new Dimension(260, 38));

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(15));

        return field;
    }

    private void styleMainButton(JButton btn) {
        btn.setMaximumSize(new Dimension(260, 42));
        btn.setPreferredSize(new Dimension(260, 42));
        btn.setBackground(new java.awt.Color(244, 157, 178));
        btn.setForeground(java.awt.Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setFocusPainted(false);
    }

    private void styleSecondButton(JButton btn) {
        btn.setMaximumSize(new Dimension(260, 38));
        btn.setPreferredSize(new Dimension(260, 38));
        btn.setBackground(new java.awt.Color(255, 220, 230));
        btn.setForeground(new java.awt.Color(214, 105, 135));
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
    }

    private void login() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        String sql = "SELECT * FROM customer WHERE email = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Session.customerId = rs.getInt("customer_id");
                JOptionPane.showMessageDialog(this, "Login Successful");
                new WelcomeForm().setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Wrong email or password");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    class ImagePanel extends JPanel {
        private Image image;

        public ImagePanel(String path) {
            image = new ImageIcon(path).getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
        }
    }
}