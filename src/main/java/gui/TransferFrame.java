package gui;

import javax.swing.*;
import java.awt.*;

import model.User;
import service.BankingService;

public class TransferFrame extends JFrame {

    private User user;
    private BankingService service;

    // 🔹 Gradient Panel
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

    public TransferFrame(User user, BankingService service) {

        this.user = user;
        this.service = service;

        setTitle("Transfer - DYP Bank");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        add(panel);

        // 🔹 Components
        JLabel title = new JLabel("Transfer Money");
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel accLabel = new JLabel("Enter Receiver Account Number");
        accLabel.setForeground(Color.WHITE);
        accLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        JTextField accField = new JTextField();
        accField.setMaximumSize(new Dimension(400, 50));

        JLabel amountLabel = new JLabel("Enter Amount");
        amountLabel.setForeground(Color.WHITE);
        amountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        JTextField amountField = new JTextField();
        amountField.setMaximumSize(new Dimension(400, 50));

        JButton transferBtn = new JButton("Transfer");
        JButton backBtn = new JButton("Back");

        transferBtn.setMaximumSize(new Dimension(200, 45));
        backBtn.setMaximumSize(new Dimension(200, 45));

        // 🔹 Alignment
        accLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        accField.setAlignmentX(Component.CENTER_ALIGNMENT);
        amountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        amountField.setAlignmentX(Component.CENTER_ALIGNMENT);
        transferBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 🔹 Layout
        panel.add(Box.createRigidArea(new Dimension(0, 50)));
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        panel.add(accLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(accField);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        panel.add(amountLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(amountField);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        panel.add(transferBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(backBtn);

        panel.add(Box.createVerticalGlue());

        // 🔥 Transfer logic
        transferBtn.addActionListener(e -> {
            try {
                String toAccount = accField.getText();
                double amount = Double.parseDouble(amountField.getText());

                service.transfer(user.getUsername(), toAccount, amount);

                JOptionPane.showMessageDialog(this, "Transfer Successful!");

                new DashboardFrame(user, service);
                dispose();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid amount");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        backBtn.addActionListener(e -> {
            new DashboardFrame(user, service);
            dispose();
        });

        setVisible(true);
    }
}