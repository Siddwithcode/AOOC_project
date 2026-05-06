package gui;

import javax.swing.*;
import java.awt.*;

import model.User;
import service.BankingService;

public class BalanceFrame extends JFrame {

    private User user;
    private BankingService service;

    // 🔹 Gradient Background (same as other screens)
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

    public BalanceFrame(User user, BankingService service) {

        this.user = user;
        this.service = service;

        setTitle("Balance - DYP Bank");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        add(panel);

        JLabel title = new JLabel("Account Balance");
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel balanceLabel = new JLabel();
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        balanceLabel.setForeground(Color.WHITE);
        balanceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton refreshBtn = new JButton("Refresh");
        JButton backBtn = new JButton("Back");

        refreshBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 🔹 Layout
        panel.add(Box.createRigidArea(new Dimension(0, 80)));
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 40)));
        panel.add(balanceLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));
        panel.add(refreshBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(backBtn);

        panel.add(Box.createVerticalGlue());

        // 🔹 Function to update balance
        Runnable updateBalance = () -> {
            try {
                double balance = service.checkBalance(user.getUsername());
                balanceLabel.setText("₹ " + balance);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        };

        // Load balance initially
        updateBalance.run();

        // 🔹 Button actions
        refreshBtn.addActionListener(e -> updateBalance.run());

        backBtn.addActionListener(e -> {
            new DashboardFrame(user, service);
            dispose();
        });

        setVisible(true);
    }
}