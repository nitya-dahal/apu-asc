package ui;

import logic.ManagerController;
import model.User;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import static ui.ManagerDashboardFrame.*;

public class ChangePasswordPanel extends JFrame {
	
	private static final long serialVersionUID = 1L;
    private final User user;
    private JPasswordField newPassField;
    private JPasswordField confirmField;
    private JLabel statusLabel;

    public ChangePasswordPanel(User user) {
        this.user = user;
        setTitle("Change Password — Required");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); 
        setSize(420, 380);
        setLocationRelativeTo(null);
        setResizable(false);
        setContentPane(buildUI());
    }

    private JPanel buildUI() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(180, 50, 50));
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Password Change Required");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Your password was reset. Please set a new password to continue.");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(255, 200, 200));

        header.add(title, BorderLayout.NORTH);
        header.add(sub,   BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(24, 28, 24, 28));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill   = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        JLabel hint = new JLabel("<html><small>" + ManagerController.getPasswordRequirements() + "</small></html>");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(TEXT_MUTED);
        form.add(hint, gc);

        gc.gridwidth = 1;

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        JLabel newLabel = new JLabel("New Password:");
        newLabel.setFont(FONT_LABEL);
        form.add(newLabel, gc);

        gc.gridx = 1; gc.weightx = 1;
        newPassField = new JPasswordField(16);
        stylePassField(newPassField);
        form.add(newPassField, gc);

        gc.gridx = 0; gc.gridy = 2; gc.weightx = 0;
        JLabel confirmLabel = new JLabel("Confirm Password:");
        confirmLabel.setFont(FONT_LABEL);
        form.add(confirmLabel, gc);

        gc.gridx = 1; gc.weightx = 1;
        confirmField = new JPasswordField(16);
        stylePassField(confirmField);
        form.add(confirmField, gc);

        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2;
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        form.add(statusLabel, gc);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton saveBtn = new JButton("Change Password");
        saveBtn.setFont(FONT_BTN);
        saveBtn.setBackground(PRIMARY);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setBorderPainted(false);
        saveBtn.setFocusPainted(false);
        saveBtn.setBorder(new EmptyBorder(8, 18, 8, 18));
        saveBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        saveBtn.addActionListener(e -> doChange());
        footer.add(saveBtn);

        outer.add(header, BorderLayout.NORTH);
        outer.add(form,   BorderLayout.CENTER);
        outer.add(footer, BorderLayout.SOUTH);

        return outer;
    }

    private void doChange() {
        String newPass  = new String(newPassField.getPassword()).trim();
        String confirm  = new String(confirmField.getPassword()).trim();

        if (!ManagerController.isValidPassword(newPass)) {
            showStatus(ManagerController.getPasswordRequirements(), new Color(200, 60, 60));
            return;
        }

        if (!newPass.equals(confirm)) {
            showStatus("Passwords do not match.", new Color(200, 60, 60));
            return;
        }

        ManagerController.clearPasswordChangeFlag(user.getUserID(), newPass);
        user.setPassword(newPass);
        user.setMustChangePassword(false);

        JOptionPane.showMessageDialog(this,
            "Password changed successfully! You can now log in.",
            "Success", JOptionPane.INFORMATION_MESSAGE);

        dispose();

        Session.logout();
        new LoginFrame().setVisible(true);
    }

    private void showStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    private void stylePassField(JPasswordField f) {
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(5, 10, 5, 10)
        ));
    }
}