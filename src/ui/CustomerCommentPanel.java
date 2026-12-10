package ui;

import logic.CustomerController;
import model.Appointment;
import model.User;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

import static ui.CustomerDashboardFrame.*;
import static ui.CustomerAppointmentsPanel.styledBtn;

public class CustomerCommentPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private JComboBox<String>   apptCombo;
    private JComboBox<String>   targetRoleCombo;
    private JTextField          targetIDField;
    private JTextArea           messageArea;
    private JComboBox<Integer>  ratingCombo;
    private JLabel              statusLabel;

    private ArrayList<Appointment> appointments;

    public CustomerCommentPanel(CustomerDashboardFrame parent) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(520, 460));

        User user = Session.getLoggedInUser();
        appointments = CustomerController.getAppointmentsByCustomer(user.getUserID());

        add(buildHeader(),        BorderLayout.NORTH);
        add(buildForm(),          BorderLayout.CENTER);
        add(buildFooter(parent),  BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Leave a Comment");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Rate and comment on staff involved in your appointments");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(153, 230, 224));

        header.add(title, BorderLayout.NORTH);
        header.add(sub,   BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(24, 28, 24, 28));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(9, 8, 9, 8);
        gc.anchor  = GridBagConstraints.WEST;
        gc.fill    = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        form.add(label("Appointment:"), gc);

        gc.gridx = 1; gc.weightx = 1;
        String[] apptItems;
        if (appointments.isEmpty()) {
            apptItems = new String[]{"No appointments available"};
        } else {
            apptItems = new String[appointments.size()];
            for (int i = 0; i < appointments.size(); i++) {
                Appointment a = appointments.get(i);
                apptItems[i] = a.getAppointmentID() + " — " + a.getServiceType()
                    + " (" + a.getAppointmentDate() + ")";
            }
        }
        apptCombo = new JComboBox<>(apptItems);
        apptCombo.setFont(FONT_BODY);
        form.add(apptCombo, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        form.add(label("Target Role:"), gc);

        gc.gridx = 1; gc.weightx = 1;
        targetRoleCombo = new JComboBox<>(new String[]{"Counter Staff", "Technician"});
        targetRoleCombo.setFont(FONT_BODY);
        targetRoleCombo.addActionListener(e -> autoFillTargetID());
        form.add(targetRoleCombo, gc);

        gc.gridx = 0; gc.gridy = 2; gc.weightx = 0;
        form.add(label("Target Staff ID:"), gc);

        gc.gridx = 1; gc.weightx = 1;
        targetIDField = inputField();
        targetIDField.setEditable(false);
        targetIDField.setBackground(new Color(245, 250, 249));
        form.add(targetIDField, gc);

        apptCombo.addActionListener(e -> autoFillTargetID());
        autoFillTargetID();

        gc.gridx = 0; gc.gridy = 3; gc.weightx = 0;
        form.add(label("Rating (1–5):"), gc);

        gc.gridx = 1; gc.weightx = 1;
        ratingCombo = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        ratingCombo.setFont(FONT_BODY);
        ratingCombo.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object val,
                    int idx, boolean sel, boolean foc) {
                super.getListCellRendererComponent(list, val, idx, sel, foc);
                if (val instanceof Integer) {
                    int stars = (Integer) val;
                    setText("★".repeat(stars) + "☆".repeat(5 - stars) + "  (" + stars + ")");
                }
                return this;
            }
        });
        form.add(ratingCombo, gc);

        gc.gridx = 0; gc.gridy = 4; gc.weightx = 0; gc.anchor = GridBagConstraints.NORTHWEST;
        form.add(label("Comment:"), gc);

        gc.gridx = 1; gc.weightx = 1; gc.weighty = 1; gc.fill = GridBagConstraints.BOTH;
        messageArea = new JTextArea(5, 20);
        messageArea.setFont(FONT_BODY);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(6, 10, 6, 10)
        ));
        JScrollPane msgScroll = new JScrollPane(messageArea);
        msgScroll.setBorder(BorderFactory.createEmptyBorder());
        form.add(msgScroll, gc);

        gc.gridx = 0; gc.gridy = 5; gc.gridwidth = 2;
        gc.weighty = 0; gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor  = GridBagConstraints.WEST;
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        form.add(statusLabel, gc);

        return form;
    }

    private void autoFillTargetID() {
        int idx = apptCombo.getSelectedIndex();
        if (appointments.isEmpty() || idx < 0 || idx >= appointments.size()) {
            targetIDField.setText("");
            return;
        }
        Appointment a = appointments.get(idx);
        String role = (String) targetRoleCombo.getSelectedItem();
        if ("Technician".equals(role)) {
            targetIDField.setText(a.getTechnicianID());
        } else {
            targetIDField.setText(a.getCounterStaffID());
        }
    }

    private JPanel buildFooter(CustomerDashboardFrame parent) {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton submitBtn = styledBtn("Submit Comment", PRIMARY);
        submitBtn.addActionListener(e -> doSubmit());

        JButton closeBtn = styledBtn("Close", TEXT_MUTED);
        closeBtn.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());

        footer.add(submitBtn);
        footer.add(closeBtn);
        return footer;
    }

    private void doSubmit() {
        if (appointments.isEmpty()) {
            showStatus("You have no appointments to comment on.", ERR_CLR);
            return;
        }

        int idx        = apptCombo.getSelectedIndex();
        String apptID  = appointments.get(idx).getAppointmentID();
        String role    = (String) targetRoleCombo.getSelectedItem();
        String targetID = targetIDField.getText().trim();
        String message  = messageArea.getText().trim();
        int    rating   = (Integer) ratingCombo.getSelectedItem();

        if (!CustomerController.isValidComment(message)) {
            showStatus("Please enter a comment message.", ERR_CLR);
            return;
        }

        User user = Session.getLoggedInUser();

        if (CustomerController.hasAlreadyCommented(user.getUserID(), apptID, targetID)) {
            showStatus("You have already commented on this appointment for this staff member.", ERR_CLR);
            return;
        }

        boolean ok = CustomerController.addComment(
            user.getUserID(), apptID, role, targetID, message, rating);

        if (ok) {
            showStatus("✔  Comment submitted successfully!", SUCCESS);
            messageArea.setText("");
            ratingCombo.setSelectedIndex(0);
        } else {
            showStatus("Failed to submit. Please check your input.", ERR_CLR);
        }
    }

    private void showStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        return l;
    }

    private JTextField inputField() {
        JTextField f = new JTextField();
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(5, 10, 5, 10)
        ));
        return f;
    }
}