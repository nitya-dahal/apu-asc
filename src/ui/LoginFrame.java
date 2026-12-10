package ui;

import model.User;
import util.FileManager;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {
	private static final long serialVersionUID = 1L;

	// Palette
    private static final Color BG         = new Color(240, 243, 248);
    private static final Color CARD       = Color.WHITE;
    private static final Color PRIMARY    = new Color(26,  54,  93);
    private static final Color ACCENT     = new Color(41,  98, 168);
    private static final Color STRIP1     = new Color(26,  54,  93);
    private static final Color STRIP2     = new Color(41,  98, 168);
    private static final Color STRIP3     = new Color(180, 50,  50);
    private static final Color TEXT_DARK  = new Color(30,  30,  40);
    private static final Color TEXT_MUTED = new Color(120, 130, 150);
    private static final Color BORDER_CLR = new Color(220, 225, 235);
    private static final Color ERR_CLR    = new Color(200,  60,  60);
    private static final Color INPUT_FOCUS= new Color(41,  98, 168);

    // Fonts 
    private static final Font FONT_TITLE  = new Font("Georgia",   Font.BOLD,   28);
    private static final Font FONT_SUB    = new Font("Georgia",   Font.ITALIC, 13);
    private static final Font FONT_LABEL  = new Font("SansSerif", Font.BOLD,   11);
    private static final Font FONT_INPUT  = new Font("SansSerif", Font.PLAIN,  13);
    private static final Font FONT_BTN    = new Font("SansSerif", Font.BOLD,   13);
    private static final Font FONT_FOOTER = new Font("SansSerif", Font.PLAIN,  10);

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JLabel         errorLabel;
    private JButton        loginBtn;

    // Animation
    private Timer  animTimer;
    private int    animDots   = 0;
    private boolean loading   = false;

    public LoginFrame() {
        setTitle("APU Automotive Service Centre — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 580);
        setLocationRelativeTo(null);
        setResizable(false);
        setContentPane(buildUI());
    }

    // Root panel 
    private JPanel buildUI() {
        JPanel outer = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(200, 210, 225, 80));
                for (int x = 0; x < getWidth(); x += 22) {
                    for (int y = 0; y < getHeight(); y += 22) {
                        g2.fillOval(x, y, 3, 3);
                    }
                }
            }
        };
        outer.setBackground(BG);

        JPanel card = buildCard();
        outer.add(card);
        return outer;
    }

    // Card 
    private JPanel buildCard() {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 18));
                g2.fillRoundRect(4, 6, getWidth() - 4, getHeight() - 4, 16, 16);
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(380, 510));
        card.setBorder(new EmptyBorder(0, 0, 6, 6)); 

        card.add(buildCardTop(),    BorderLayout.NORTH);
        card.add(buildCardForm(),   BorderLayout.CENTER);
        card.add(buildCardFooter(), BorderLayout.SOUTH);

        return card;
    }

    // colour strips + logo + title
    private JPanel buildCardTop() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel stripes = new JPanel(new GridLayout(1, 3, 0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth() / 3;
                g2.setColor(STRIP1); g2.fillRect(0,     0, w,         getHeight());
                g2.setColor(STRIP2); g2.fillRect(w,     0, w,         getHeight());
                g2.setColor(STRIP3); g2.fillRect(w * 2, 0, getWidth() - w * 2, getHeight());
                g2.dispose();
            }
        };
        stripes.setPreferredSize(new Dimension(0, 7));
        stripes.setOpaque(false);

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        titleBlock.setBorder(new EmptyBorder(28, 36, 20, 36));

        // Car drawing
        JPanel carIcon = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int cx = getWidth() / 2;
                int cy = getHeight() / 2;

                // Car body
                g2.setColor(PRIMARY);
                g2.fillRoundRect(cx - 34, cy - 10, 68, 22, 10, 10);

                // Car roof
                g2.setColor(ACCENT);
                int[] rx = {cx - 20, cx - 14, cx + 14, cx + 20};
                int[] ry = {cy - 10, cy - 22, cy - 22, cy - 10};
                g2.fillPolygon(rx, ry, 4);

                // Wheels
                g2.setColor(TEXT_DARK);
                g2.fillOval(cx - 26, cy + 8,  16, 16);
                g2.fillOval(cx + 10, cy + 8,  16, 16);
                g2.setColor(Color.WHITE);
                g2.fillOval(cx - 22, cy + 12, 8,  8);
                g2.fillOval(cx + 14, cy + 12, 8,  8);

                // Windscreen shine
                g2.setColor(new Color(255, 255, 255, 120));
                g2.fillRoundRect(cx - 10, cy - 20, 14, 10, 4, 4);

                g2.dispose();
            }
            @Override public Dimension getPreferredSize() { return new Dimension(100, 48); }
        };
        carIcon.setOpaque(false);
        carIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("APU – ASC");
        title.setFont(FONT_TITLE);
        title.setForeground(PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Automotive Service Centre");
        sub.setFont(FONT_SUB);
        sub.setForeground(TEXT_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        titleBlock.add(carIcon);
        titleBlock.add(Box.createVerticalStrut(10));
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(sub);

        top.add(stripes,    BorderLayout.NORTH);
        top.add(titleBlock, BorderLayout.CENTER);

        return top;
    }

    // Card form
    private JPanel buildCardForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(4, 36, 10, 36));

        // Divider
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_CLR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        // Username
        JLabel userLabel = fieldLabel("USERNAME");
        usernameField = new RoundTextField();
        usernameField.setFont(FONT_INPUT);
        usernameField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        });

        // Password
        JLabel passLabel = fieldLabel("PASSWORD");
        passwordField = new RoundPasswordField();
        passwordField.setFont(FONT_INPUT);
        passwordField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        });

        // Error label
        errorLabel = new JLabel(" ", SwingConstants.CENTER);
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        errorLabel.setForeground(ERR_CLR);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorLabel.setMinimumSize(new Dimension(308, 20));
        errorLabel.setPreferredSize(new Dimension(308, 20));
        errorLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        // Login button
        loginBtn = new JButton("LOG IN") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isPressed() ? PRIMARY.darker()
                         : getModel().isRollover() ? ACCENT
                         : PRIMARY;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                String txt = getText();
                int tx = (getWidth() - fm.stringWidth(txt)) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(txt, tx, ty);
                g2.dispose();
            }
        };
        loginBtn.setFont(FONT_BTN);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setContentAreaFilled(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setFocusPainted(false);
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> doLogin());

        form.add(sep);
        form.add(Box.createVerticalStrut(18));
        form.add(userLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(14));
        form.add(passLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(8));
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(16));
        form.add(loginBtn);

        return form;
    }

    // Card footer
    private JPanel buildCardFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 36, 22, 36));

        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_CLR);

        JLabel copy = new JLabel("Asia Pacific University © 2026  |  All rights reserved");
        copy.setFont(FONT_FOOTER);
        copy.setForeground(TEXT_MUTED);
        copy.setHorizontalAlignment(SwingConstants.CENTER);

        footer.add(sep,  BorderLayout.NORTH);
        footer.add(copy, BorderLayout.SOUTH);
        return footer;
    }

    // Login logic
    private void doLogin() {
        if (loading) return;

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        // Start loading animation
        startLoadingAnimation();

        Timer delay = new Timer(1800, e -> {
            stopLoadingAnimation();

            User user = FileManager.findUserByUsername(username);

            if (user == null || !user.getPassword().equals(password)) {
                showError("Invalid username or password.");
                passwordField.setText("");
                return;
            }

            Session.login(user);
            dispose();

            if (Session.requiresPasswordChange()) {
                new ChangePasswordPanel(user).setVisible(true);
                return;
            }

            switch (user.getRole()) {
                case "Manager":
                    new ManagerDashboardFrame().setVisible(true);
                    break;
                case "Counter Staff": 
                	new CounterStaffDashboardFrame().setVisible(true); 
                	break;
                case "Technician":
                	new TechnicianDashboardFrame().setVisible(true);
                	break;
                case "Customer":
                	new CustomerDashboardFrame().setVisible(true);
                	break;
                default:
                    JOptionPane.showMessageDialog(null,
                        "Dashboard for '" + user.getRole() + "' not yet implemented.");
                    new LoginFrame().setVisible(true);
            }
        });
        delay.setRepeats(false);
        delay.start();
    }

    // Loading animation
    private void startLoadingAnimation() {
        loading  = true;
        animDots = 0;
        loginBtn.setEnabled(false);
        animTimer = new Timer(300, e -> {
            animDots = (animDots + 1) % 4;
            loginBtn.setText("Signing in" + ".".repeat(animDots));
            loginBtn.repaint();
        });
        animTimer.start();
    }

    private void stopLoadingAnimation() {
        if (animTimer != null) animTimer.stop();
        loading = false;
        loginBtn.setEnabled(true);
        loginBtn.setText("LOG IN");
        loginBtn.repaint();
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_DARK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    // text field 
    static class RoundTextField extends JTextField {
        private static final long serialVersionUID = 1L;
        RoundTextField() {
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            g2.setColor(hasFocus() ? INPUT_FOCUS : BORDER_CLR);
            g2.setStroke(new BasicStroke(hasFocus() ? 1.8f : 1.2f));
            g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 10, 10));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // password field 
    static class RoundPasswordField extends JPasswordField {
        private static final long serialVersionUID = 1L;
        RoundPasswordField() {
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            g2.setColor(hasFocus() ? INPUT_FOCUS : BORDER_CLR);
            g2.setStroke(new BasicStroke(hasFocus() ? 1.8f : 1.2f));
            g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 10, 10));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new LoginFrame().setVisible(true);
        });
    }
}