package gui;

import javax.swing.*;
import java.awt.*;

import service.BankingService;
import model.User;

public class RegisterFrame extends JFrame {

    private BankingService service;

    // 🔹 Gradient Background Panel (same as login)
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

            GradientPaint gp1 = new GradientPaint(0, 0, lightBlue, 0, height / 2, mediumBlue);
            GradientPaint gp2 = new GradientPaint(0, height / 2, mediumBlue, 0, height, darkBlue);

            g2d.setPaint(gp1);
            g2d.fillRect(0, 0, width, height);

            g2d.setPaint(gp2);
            g2d.fillRect(0, height / 2, width, height);
        }
    }

    public RegisterFrame(BankingService service) {

        this.service = service;

        setTitle("Register - DYP Bank");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        add(panel);

        // 🔹 Components
        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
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

        JButton createBtn = new JButton("Create Account");
        JButton backBtn = new JButton("Back to Login");

        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));

        // 🔹 Alignment
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        passLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        createBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 🔹 Bigger fields
        usernameField.setMaximumSize(new Dimension(400, 50));
        passwordField.setMaximumSize(new Dimension(400, 50));

        // 🔹 Bigger buttons
        createBtn.setMaximumSize(new Dimension(220, 45));
        backBtn.setMaximumSize(new Dimension(220, 45));

        // 🔹 Layout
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

        panel.add(createBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(backBtn);

        panel.add(Box.createVerticalGlue());

        // 🔹 Create account action
        createBtn.addActionListener(e -> {
            try {
                service.register(
                        usernameField.getText(),
                        new String(passwordField.getPassword())
                );

                JOptionPane.showMessageDialog(this, "Account Created Successfully!");

                new LoginFrame();
                dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        // 🔹 Back button
        backBtn.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });

        setVisible(true);
    }
}