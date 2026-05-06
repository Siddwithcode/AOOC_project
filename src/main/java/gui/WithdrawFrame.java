package gui;

import javax.swing.*;
import java.awt.*;

import model.User;
import service.BankingService;

public class WithdrawFrame extends JFrame {

    private User user;
    private BankingService service;

    // 🔹 Same gradient panel as Login/Deposit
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

    public WithdrawFrame(User user, BankingService service) {

        this.user = user;
        this.service = service;

        setTitle("Withdraw - DYP Bank");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        add(panel);

        // 🔹 UI Components
        JLabel title = new JLabel("Withdraw Money");
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel amountLabel = new JLabel("Enter Amount");
        amountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        amountLabel.setForeground(Color.WHITE);

        JTextField amountField = new JTextField();
        amountField.setMaximumSize(new Dimension(400, 50));

        JButton withdrawBtn = new JButton("Withdraw");
        JButton backBtn = new JButton("Back");

        withdrawBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));

        withdrawBtn.setMaximumSize(new Dimension(200, 45));
        backBtn.setMaximumSize(new Dimension(200, 45));

        // 🔹 Alignment
        amountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        amountField.setAlignmentX(Component.CENTER_ALIGNMENT);
        withdrawBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 🔹 Layout
        panel.add(Box.createRigidArea(new Dimension(0, 60)));
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 40)));

        panel.add(amountLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(amountField);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        panel.add(withdrawBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(backBtn);

        panel.add(Box.createVerticalGlue());

        // 🔹 Withdraw action
        withdrawBtn.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText());

                service.withdraw(user.getUsername(), amount);

                JOptionPane.showMessageDialog(this, "Withdrawal Successful!");

                new DashboardFrame(user, service);
                dispose();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid amount");
            } catch (Exception ex) {
                // Handles BankingException (like insufficient balance)
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        // 🔹 Back action
        backBtn.addActionListener(e -> {
            new DashboardFrame(user, service);
            dispose();
        });

        setVisible(true);
    }
}