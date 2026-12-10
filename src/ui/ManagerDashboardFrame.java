package ui;

import logic.ManagerController;
import model.User;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;

public class ManagerDashboardFrame extends JFrame {
	private static final long serialVersionUID = 1L;

	static final Color BG         = new Color(245, 247, 250);
    static final Color CARD       = Color.WHITE;
    static final Color PRIMARY    = new Color(26,  54,  93);
    static final Color ACCENT     = new Color(41,  98, 168);
    static final Color TEXT_DARK  = new Color(30,  30,  40);
    static final Color TEXT_MUTED = new Color(120, 130, 150);
    static final Color BORDER_CLR = new Color(220, 225, 235);
    static final Color SUCCESS    = new Color(39, 174,  96);
    static final Color WARNING    = new Color(230, 126,  34);

    static final Font FONT_TITLE  = new Font("Georgia",   Font.BOLD,  22);
    static final Font FONT_LABEL  = new Font("SansSerif", Font.BOLD,  12);
    static final Font FONT_BODY   = new Font("SansSerif", Font.PLAIN, 12);
    static final Font FONT_BTN    = new Font("SansSerif", Font.BOLD,  13);
    static final Font FONT_STAT_N = new Font("SansSerif", Font.BOLD,  28);
    static final Font FONT_STAT_L = new Font("SansSerif", Font.PLAIN, 11);

    public ManagerDashboardFrame() {
        setTitle("APU-ASC — Manager Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 660);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildMainMenu(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(14, 24, 14, 24));
        header.setPreferredSize(new Dimension(0, 62));

        JLabel title = new JLabel("APU – ASC  |  Manager Portal");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);

        User user = Session.getLoggedInUser();
        String name = (user != null) ? user.getName() : "Manager";
        JLabel welcome = new JLabel("Welcome, " + name);
        welcome.setFont(FONT_BODY);
        welcome.setForeground(new Color(180, 200, 230));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(new Color(180, 50, 50));
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Session.logout();
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(welcome);
        right.add(logoutBtn);

        header.add(title, BorderLayout.WEST);
        header.add(right,  BorderLayout.EAST);
        return header;
    }

    private JPanel buildMainMenu() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.setBorder(new EmptyBorder(24, 28, 24, 28));

        wrapper.add(buildStatsRow(), BorderLayout.NORTH);

        wrapper.add(buildMenuGrid(), BorderLayout.CENTER);

        return wrapper;
    }

    private JPanel buildStatsRow() {
        HashMap<String, Object> stats = ManagerController.getDashboardStats();

        JPanel row = new JPanel(new GridLayout(1, 4, 14, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(0, 0, 22, 0));

        row.add(statCard("Total Staff",
            String.valueOf(
                (int) stats.get("managerCount") +
                (int) stats.get("staffCount") +
                (int) stats.get("techCount")),
            PRIMARY));
        row.add(statCard("Customers",
            String.valueOf(stats.get("customerCount")), ACCENT));
        row.add(statCard("Pending Appointments",
            String.valueOf(stats.get("pendingAppts")), WARNING));
        row.add(statCard("Total Revenue",
            String.format("RM %.2f", (double) stats.get("totalRevenue")), SUCCESS));

        return row;
    }

    private JPanel statCard(String label, String value, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
            new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel val = new JLabel(value);
        val.setFont(FONT_STAT_N);
        val.setForeground(accent);
        val.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label.toUpperCase());
        lbl.setFont(FONT_STAT_L);
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(val);
        card.add(Box.createVerticalStrut(4));
        card.add(lbl);

        return card;
    }

    private JPanel buildMenuGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 3, 14, 14));
        grid.setOpaque(false);

        grid.add(menuButton("👥  Manage Staff",
            "Add, edit or remove managers,\ncounter staff and technicians.",
            e -> openPanel(new ManageStaffPanel(this))));

        grid.add(menuButton("💰  Set Service Prices",
            "Update prices for normal\nand major service.",
            e -> openPanel(new SetPricesPanel(this))));

        grid.add(menuButton("💬  Feedbacks & Comments",
            "View all technician feedbacks\nand customer comments.",
            e -> openPanel(new ViewFeedbackPanel(this))));

        grid.add(menuButton("📊  Reports",
            "Generate and export the full\noperational report.",
            e -> openPanel(new ReportsPanel(this))));

        grid.add(menuButton("🔑  Reset Staff Password",
            "Generate a temporary password\nfor a staff member.",
            e -> doPasswordReset()));

        JPanel empty = new JPanel();
        empty.setOpaque(false);
        grid.add(empty);

        return grid;
    }

    private JButton menuButton(String title, String desc, ActionListener action) {
        JButton btn = new JButton();
        btn.setLayout(new BoxLayout(btn, BoxLayout.Y_AXIS));
        btn.setBackground(CARD);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel titleLbl = new JLabel("<html><b>" + title + "</b></html>");
        titleLbl.setFont(FONT_BTN);
        titleLbl.setForeground(PRIMARY);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLbl = new JLabel("<html><small>" + desc.replace("\n", "<br>") + "</small></html>");
        descLbl.setFont(FONT_BODY);
        descLbl.setForeground(TEXT_MUTED);
        descLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.add(titleLbl);
        btn.add(Box.createVerticalStrut(8));
        btn.add(descLbl);

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(237, 242, 250));
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT, 1),
                    new EmptyBorder(20, 20, 20, 20)
                ));
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(CARD);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_CLR, 1),
                    new EmptyBorder(20, 20, 20, 20)
                ));
            }
        });

        btn.addActionListener(action);
        return btn;
    }

    // Open a sub-panel in a new dialog
    public void openPanel(JPanel panel) {
        JDialog dialog = new JDialog(this, true);
        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        refreshDashboard();
    }

    public void refreshDashboard() {
        getContentPane().removeAll();
        add(buildHeader(),   BorderLayout.NORTH);
        add(buildMainMenu(), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void doPasswordReset() {
        String userID = JOptionPane.showInputDialog(this,
            "Enter the Staff ID to reset password:", "Reset Password",
            JOptionPane.PLAIN_MESSAGE);

        if (userID == null || userID.trim().isEmpty()) return;

        String tempPass = ManagerController.resetStaffPassword(userID.trim());

        if (tempPass == null) {
            JOptionPane.showMessageDialog(this,
                "Staff ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                "Password reset successfully!\n\n" +
                "Temporary password: " + tempPass + "\n\n" +
                "The staff member will be asked to change it on next login.",
                "Password Reset", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}