package ui;

import logic.CounterStaffContoller;
import model.User;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import static ui.CounterStaffDashboardFrame.*;

public class CounterStaffProfilePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final CounterStaffContoller controller = new CounterStaffContoller();

    private JTextField txtName, txtUsername, txtPhone;
    private JPasswordField txtPassword;

    public CounterStaffProfilePanel(CounterStaffDashboardFrame dashboard) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(460, 360));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        populateFields();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel title = new JLabel("Edit Profile Configuration");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.NORTH);
        return header;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(16, 24, 16, 24));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; form.add(new JLabel("Full Name:"), gc);
        txtName = new JTextField(15); gc.gridx = 1; form.add(txtName, gc);

        gc.gridx = 0; gc.gridy = 1; form.add(new JLabel("Username:"), gc);
        txtUsername = new JTextField(15); gc.gridx = 1; form.add(txtUsername, gc);

        gc.gridx = 0; gc.gridy = 2; form.add(new JLabel("New Password (Min 8):"), gc);
        txtPassword = new JPasswordField(15); gc.gridx = 1; form.add(txtPassword, gc);

        gc.gridx = 0; gc.gridy = 3; form.add(new JLabel("Phone Number (10 Digits):"), gc);
        txtPhone = new JTextField(15); gc.gridx = 1; form.add(txtPhone, gc);

        return form;
    }

    private void populateFields() {
        User u = Session.getLoggedInUser();
        if (u != null) {
            txtName.setText(u.getName());
            txtUsername.setText(u.getUsername());
            txtPassword.setText(u.getPassword());
            if (u instanceof model.CounterStaff) {
                txtPhone.setText(((model.CounterStaff) u).getPhoneNumber());
            }
        }
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton btnSave = styledBtn("Save Changes", PRIMARY);
        JButton btnCancel = styledBtn("Cancel", TEXT_MUTED);

        btnSave.addActionListener(e -> {
            User u = Session.getLoggedInUser();
            if (u == null) return;

            String pw = new String(txtPassword.getPassword()).trim();
            String phone = txtPhone.getText().trim();

            // Password validation — must be at least 8 chars
            if (pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Password cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (pw.length() < 8) {
                JOptionPane.showMessageDialog(this, "Password must be at least 8 characters.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Phone number validation — exactly 10 digits
            String cleanPhone = phone.replaceAll("\\D", "");
            if (cleanPhone.length() != 10) {
                JOptionPane.showMessageDialog(this, "Phone number must be exactly 10 digits.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean ok = CounterStaffContoller.updateProfile(
                u.getUserID(),
                txtName.getText().trim(),
                txtUsername.getText().trim(),
                pw,
                phone
            );

            if (ok) {
                // Refresh the session object so the UI reflects the new phone immediately
                if (u instanceof model.CounterStaff) {
                    u.setName(txtName.getText().trim());
                    u.setUsername(txtUsername.getText().trim());
                    u.setPassword(pw);
                    ((model.CounterStaff) u).setPhoneNumber(phone);
                }
                JOptionPane.showMessageDialog(this, "Profile updated successfully! Security records refreshed.", "Success", JOptionPane.INFORMATION_MESSAGE);
                SwingUtilities.getWindowAncestor(this).dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Update failed. Username may already be taken.", "Update Rejected", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancel.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());

        footer.add(btnSave); footer.add(btnCancel);
        return footer;
    }
}