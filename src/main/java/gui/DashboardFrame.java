package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

import model.User;
import service.BankingService;
import gui.ProfileFrame;

public class DashboardFrame extends JFrame {

    private User user;
    private BankingService service;

    public DashboardFrame(User user, BankingService service) {

        this.user = user;
        this.service = service;

        setTitle("Dashboard - DYP Bank");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // 🔹 TOP PANEL
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.BLACK);
        topPanel.setPreferredSize(new Dimension(1000, 70));

        JLabel welcomeLabel = new JLabel("Welcome " + user.getUsername());
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));

        JLabel profileIcon = new JLabel("👤");
        profileIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        profileIcon.setForeground(Color.WHITE);
        profileIcon.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 20));

        profileIcon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        profileIcon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new ProfileFrame(user, service);
                dispose();
            }
        });

        topPanel.add(welcomeLabel, BorderLayout.WEST);
        topPanel.add(profileIcon, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // 🔹 MAIN PANEL (CARDS)
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridLayout(2, 3, 30, 30));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        mainPanel.setBackground(new Color(240, 248, 255));

        // 🔹 CARDS (TEMP PLACEHOLDERS)
        mainPanel.add(createCard("Deposit", "💰", () -> {
            new DepositFrame(user, service);
            dispose();
        }));

        mainPanel.add(createCard("Withdraw", "🏧", () ->{
                new WithdrawFrame(user, service);
                dispose();
        }));

        mainPanel.add(createCard("Transfer", "🔄", () ->{
                new TransferFrame(user, service);
                dispose();
        }));

        mainPanel.add(createCard("Balance", "📊", () ->{
                new BalanceFrame(user, service);
                dispose();
        }));

        mainPanel.add(createCard("History", "📜", () ->{
                new HistoryFrame(user, service);
                dispose();
        }));
        

        mainPanel.add(createCard("Logout", "🚪", () -> {
            new LoginFrame();
            dispose();
        }));

        add(mainPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    // 🔹 CARD METHOD
    private JPanel createCard(String title, String icon, Runnable action) {

        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        card.add(iconLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);

        // 🔹 CLICK + HOVER
        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                action.run();
            }

            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(220, 240, 255));
            }

            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
            }
        });

        return card;
    }
}