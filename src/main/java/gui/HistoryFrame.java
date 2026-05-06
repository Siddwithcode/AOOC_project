package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import model.User;
import model.Transaction;
import service.BankingService;

public class HistoryFrame extends JFrame {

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

    public HistoryFrame(User user, BankingService service) {

        this.user = user;
        this.service = service;

        setTitle("Transaction History - DYP Bank");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        GradientPanel panel = new GradientPanel();
        panel.setLayout(new BorderLayout());
        add(panel);

        // 🔹 Title
        JLabel title = new JLabel("Transaction History", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));

        panel.add(title, BorderLayout.NORTH);

        // 🔹 Table
        String[] columns = {"Date", "Type", "Amount", "Note", "Account"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);

        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(scrollPane, BorderLayout.CENTER);

        // 🔹 Bottom buttons
        JPanel bottomPanel = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        JButton backBtn = new JButton("Back");

        bottomPanel.add(refreshBtn);
        bottomPanel.add(backBtn);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        // 🔹 Load data function
        Runnable loadData = () -> {
            try {
                tableModel.setRowCount(0); // clear table

                List<Transaction> transactions =
                        service.getTransactionHistory(user.getUsername());

                for (Transaction t : transactions) {
                    tableModel.addRow(new Object[]{
                            t.getTimestamp(),
                            t.getType(),
                            t.getAmount(),
                            t.getNote(),
                            t.getAccountNumber()
                    });
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        };

        // Load initially
        loadData.run();

        // 🔹 Button actions
        refreshBtn.addActionListener(e -> loadData.run());

        backBtn.addActionListener(e -> {
            new DashboardFrame(user, service);
            dispose();
        });

        setVisible(true);
    }
}