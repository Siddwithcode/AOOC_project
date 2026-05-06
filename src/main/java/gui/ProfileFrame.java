package gui;

import javax.swing.*;
import java.awt.*;

import model.User;
import service.BankingService;

public class ProfileFrame extends JFrame {

    private User user;
    private BankingService service;

    // 🔹 Gradient Background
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

    public ProfileFrame(User user, BankingService service) {

        this.user = user;
        this.service = service;

        setTitle("Profile - DYP Bank");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        add(panel);

        // 🔹 Title
        JLabel title = new JLabel("My Profile");
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 🔹 Data Labels
        JLabel usernameLabel = new JLabel("Username: " + user.getUsername());
        JLabel accLabel = new JLabel("Account No: " + user.getAccount().getAccountNumber());
        JLabel balanceLabel = new JLabel("Balance: ₹" + user.getAccount().getBalance());

        JLabel[] labels = {usernameLabel, accLabel, balanceLabel};

        for (JLabel lbl : labels) {
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 20));
            lbl.setForeground(Color.WHITE);
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        JButton backBtn = new JButton("Back");
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 🔹 Layout
        panel.add(Box.createRigidArea(new Dimension(0, 80)));
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 40)));

        for (JLabel lbl : labels) {
            panel.add(lbl);
            panel.add(Box.createRigidArea(new Dimension(0, 20)));
        }

        panel.add(Box.createRigidArea(new Dimension(0, 30)));
        panel.add(backBtn);

        panel.add(Box.createVerticalGlue());

        // 🔹 Back action
        backBtn.addActionListener(e -> {
            new DashboardFrame(user, service);
            dispose();
        });

        setVisible(true);
    }
}