package ui;

import logic.CustomerController;
import model.Customer;
import model.User;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import static ui.CustomerDashboardFrame.*;
import static ui.CustomerAppointmentsPanel.styledBtn;

public class CustomerProfilePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final CustomerDashboardFrame dashboard;

    private JTextField    nameField;
    private JTextField    usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JTextField    carPlateField;
    private JLabel        statusLabel;

    public CustomerProfilePanel(CustomerDashboardFrame dashboard) {
        this.dashboard = dashboard;
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(520, 480));

        add(buildHeader(),       BorderLayout.NORTH);
        add(buildForm(),         BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Edit My Profile");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Update your personal details and car plate number");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(153, 230, 224));

        header.add(title, BorderLayout.NORTH);
        header.add(sub,   BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildForm() {
        User user = Session.getLoggedInUser();
        String currentName     = user != null ? user.getName()     : "";
        String currentUsername = user != null ? user.getUsername() : "";
        String currentPassword = user != null ? user.getPassword() : "";
        String currentCarPlate = "";
        if (user instanceof Customer) {
            currentCarPlate = ((Customer) user).getCarPlateNumber();
        }

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.setBorder(new EmptyBorder(20, 28, 10, 28));

        JPanel infoCard = new JPanel();
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        infoCard.setBackground(CARD);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, ACCENT),
            new EmptyBorder(10, 14, 10, 14)
        ));

        JLabel idLbl = new JLabel("Customer ID:  " + (user != null ? user.getUserID() : "—"));
        idLbl.setFont(FONT_BODY);
        idLbl.setForeground(TEXT_MUTED);
        idLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel roleLbl = new JLabel("Role:  Customer");
        roleLbl.setFont(FONT_BODY);
        roleLbl.setForeground(TEXT_MUTED);
        roleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoCard.add(idLbl);
        infoCard.add(Box.createVerticalStrut(4));
        infoCard.add(roleLbl);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(16, 14, 16, 14));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(7, 8, 7, 8);
        gc.anchor  = GridBagConstraints.WEST;
        gc.fill    = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        JLabel hint = new JLabel("<html><small>" +
            CustomerController.getPasswordRequirements() + "</small></html>");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(TEXT_MUTED);
        form.add(hint, gc);
        gc.gridwidth = 1;

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        form.add(fieldLabel("Full Name:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        nameField = styledField(currentName);
        form.add(nameField, gc);

        gc.gridx = 0; gc.gridy = 2; gc.weightx = 0;
        form.add(fieldLabel("Username:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        usernameField = styledField(currentUsername);
        form.add(usernameField, gc);

        gc.gridx = 0; gc.gridy = 3; gc.weightx = 0;
        form.add(fieldLabel("New Password:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        passwordField = styledPassField(currentPassword);
        form.add(passwordField, gc);

        gc.gridx = 0; gc.gridy = 4; gc.weightx = 0;
        form.add(fieldLabel("Confirm Password:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        confirmField = styledPassField(currentPassword);
        form.add(confirmField, gc);

        gc.gridx = 0; gc.gridy = 5; gc.weightx = 0;
        form.add(fieldLabel("Car Plate No.:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        carPlateField = styledField(currentCarPlate);
        form.add(carPlateField, gc);

        gc.gridx = 0; gc.gridy = 6; gc.gridwidth = 2;
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        form.add(statusLabel, gc);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(BG);
        center.add(infoCard);
        center.add(Box.createVerticalStrut(14));
        center.add(form);

        wrapper.add(center, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton saveBtn = styledBtn("Save Changes", PRIMARY);
        saveBtn.addActionListener(e -> doSave());

        JButton closeBtn = styledBtn("Cancel", TEXT_MUTED);
        closeBtn.addActionListener(e -> SwingUtilities.getWindowAncestor(CustomerProfilePanel.this).dispose());

        footer.add(saveBtn);
        footer.add(closeBtn);
        return footer;
    }

    private void doSave() {
        String name     = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirm  = new String(confirmField.getPassword()).trim();
        String carPlate = carPlateField.getText().trim();

        User user = Session.getLoggedInUser();
        if (user == null) return;


        if (!CustomerController.isValidProfileInput(name, username, password, carPlate)) {
            showStatus("All fields are required.", ERR_CLR);
            return;
        }

        if (!CustomerController.isValidPassword(password)) {
            showStatus(CustomerController.getPasswordRequirements(), ERR_CLR);
            return;
        }

        if (!password.equals(confirm)) {
            showStatus("Passwords do not match.", ERR_CLR);
            return;
        }

        if (CustomerController.isUsernameTaken(username, user.getUserID())) {
            showStatus("Username is already taken. Please choose another.", ERR_CLR);
            return;
        }

        boolean ok = CustomerController.updateProfile(
            user.getUserID(), name, username, password, carPlate);

        if (ok) {
            user.setName(name);
            user.setUsername(username);
            user.setPassword(password);
            if (user instanceof Customer) {
                ((Customer) user).setCarPlateNumber(carPlate.toUpperCase().trim());
            }

            showStatus("✔  Profile updated successfully.", SUCCESS);

            Timer t = new Timer(1200, ev -> {
                SwingUtilities.getWindowAncestor(this).dispose();
                if (dashboard != null) dashboard.refreshDashboard();
            });
            t.setRepeats(false);
            t.start();

        } else {
            showStatus("Update failed. Please try again.", ERR_CLR);
        }
    }

    private void showStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    private JTextField styledField(String value) {
        JTextField f = new JTextField(value, 18);
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(5, 10, 5, 10)
        ));
        return f;
    }

    private JPasswordField styledPassField(String value) {
        JPasswordField f = new JPasswordField(value, 18);
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(5, 10, 5, 10)
        ));
        return f;
    }
}