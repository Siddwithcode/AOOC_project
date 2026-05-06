package gui;

import javax.swing.*;
import java.awt.*;

import service.BankingService;
import service.BankingServiceImpl;
import dao.MongoUserDao;
import dao.MongoTransactionDao;

public class LoginFrame extends JFrame {

    private BankingService service;

    // 🔹 Custom Gradient Panel
    class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2d = (Graphics2D) g;
            int width = getWidth();
            int height = getHeight();

            Color lightBlue = new Color(173, 216, 230);
            Color mediumBlue = new Color(70, 130, 180);
            Color darkBlue = new Color(25, 25, 112);

            GradientPaint gp = new GradientPaint(
                    0, 0, lightBlue,
                    0, height / 2, mediumBlue,
                    true
            );

            g2d.setPaint(gp);
            g2d.fillRect(0, 0, width, height);

            GradientPaint gp2 = new GradientPaint(
                    0, height / 2, mediumBlue,
                    0, height, darkBlue,
                    true
            );

            g2d.setPaint(gp2);
            g2d.fillRect(0, height / 2, width, height);
        }
    }

    public LoginFrame() {

        service = new BankingServiceImpl(
                new MongoUserDao(),
                new MongoTransactionDao()
        );

        setTitle("DYP Bank");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // 🔹 Use Gradient Panel
        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        add(panel);

        // 🔹 Components
        JLabel title = new JLabel("DYP Bank");
        title.setFont(new Font("Segoe UI", Font.BOLD, 40));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        userLabel.setForeground(Color.WHITE);

        JTextField usernameField = new JTextField();

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        passLabel.setForeground(Color.WHITE);

        JPasswordField passwordField = new JPasswordField();

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));

        // 🔹 Center alignment
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        passLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 🔹 Bigger fields
        usernameField.setMaximumSize(new Dimension(400, 50));
        passwordField.setMaximumSize(new Dimension(400, 50));

        // 🔹 Bigger buttons
        loginBtn.setMaximumSize(new Dimension(200, 45));
        registerBtn.setMaximumSize(new Dimension(200, 45));

        // 🔹 Layout spacing
        panel.add(Box.createRigidArea(new Dimension(0, 40)));

        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 40)));

        panel.add(userLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(usernameField);
        panel.add(Box.createRigidArea(new Dimension(0, 25)));

        panel.add(passLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(passwordField);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        panel.add(loginBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(registerBtn);

        panel.add(Box.createVerticalGlue());

        // 🔹 Login action
        loginBtn.addActionListener(e -> {
            try {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());

                model.User user = service.login(username, password);

                JOptionPane.showMessageDialog(this, "Login Successful");

                new DashboardFrame(user, service);
                dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        // 🔹 Register action
        registerBtn.addActionListener(e -> {
            new RegisterFrame(service);
            dispose();
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        new LoginFrame();
    }
}