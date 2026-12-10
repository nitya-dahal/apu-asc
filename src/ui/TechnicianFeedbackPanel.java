package ui;

import logic.TechnicianController;
import model.Appointment;
import model.User;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

import static ui.TechnicianDashboardFrame.*;
import static ui.TechnicianAppointmentsPanel.styledBtn;

public class TechnicianFeedbackPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private JComboBox<String> apptCombo;
    private JTextArea         messageArea;
    private JLabel            statusLabel;
    private JPanel            comboWrapper; 

    private final ArrayList<String> apptIDs = new ArrayList<>();

    public TechnicianFeedbackPanel(TechnicianDashboardFrame dashboard) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(540, 420));

        add(buildHeader(),          BorderLayout.NORTH);
        add(buildForm(),            BorderLayout.CENTER);
        add(buildFooter(dashboard), BorderLayout.SOUTH);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Submit Feedback");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Write service notes for a completed appointment");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(253, 230, 138));

        header.add(title, BorderLayout.NORTH);
        header.add(sub,   BorderLayout.SOUTH);
        return header;
    }

    // ── Form ──────────────────────────────────────────────────────────────────
    private JPanel buildForm() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.setBorder(new EmptyBorder(20, 28, 10, 28));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(16, 14, 16, 14));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(8, 8, 8, 8);
        gc.anchor  = GridBagConstraints.NORTHWEST;
        gc.fill    = GridBagConstraints.HORIZONTAL;

        // ── Appointment row: label | combo | refresh button ──────────────────
        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        form.add(fieldLabel("Appointment:"), gc);

        // comboWrapper holds the combo so refreshCombo() can swap it in place
        comboWrapper = new JPanel(new BorderLayout(6, 0));
        comboWrapper.setOpaque(false);
        apptCombo = buildCombo();
        comboWrapper.add(apptCombo, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("↻ Refresh");
        refreshBtn.setFont(new Font("SansSerif", Font.PLAIN, 11));
        refreshBtn.setForeground(PRIMARY);
        refreshBtn.setBackground(new Color(255, 243, 220));
        refreshBtn.setBorderPainted(true);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshBtn.setToolTipText("Click after marking an appointment as Completed");
        refreshBtn.addActionListener(e -> refreshCombo());
        comboWrapper.add(refreshBtn, BorderLayout.EAST);

        gc.gridx = 1; gc.weightx = 1;
        form.add(comboWrapper, gc);

        // ── Feedback text area ───────────────────────────────────────────────
        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        gc.anchor = GridBagConstraints.NORTHWEST;
        form.add(fieldLabel("Feedback Notes:"), gc);

        gc.gridx = 1; gc.weightx = 1; gc.weighty = 1;
        gc.fill = GridBagConstraints.BOTH;
        messageArea = new JTextArea(6, 28);
        messageArea.setFont(FONT_BODY);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(6, 8, 6, 8)
        ));
        JScrollPane scroll = new JScrollPane(messageArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        form.add(scroll, gc);

        // ── Status label ─────────────────────────────────────────────────────
        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2;
        gc.weighty = 0; gc.fill = GridBagConstraints.HORIZONTAL;
        statusLabel = new JLabel(" ");
        statusLabel.setFont(FONT_BODY);
        statusLabel.setMinimumSize(new Dimension(0, 18));
        statusLabel.setPreferredSize(new Dimension(0, 18));
        statusLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        form.add(statusLabel, gc);

        wrapper.add(form, BorderLayout.CENTER);
        return wrapper;
    }

    // ── Build / Rebuild combo ─────────────────────────────────────────────────
    private JComboBox<String> buildCombo() {
        apptIDs.clear();
        JComboBox<String> combo = new JComboBox<>();
        combo.setFont(FONT_BODY);

        User user = Session.getLoggedInUser();
        if (user == null) {
            combo.addItem("Session expired — please log in again");
            apptIDs.add(null);
            return combo;
        }

        ArrayList<Appointment> appts =
            TechnicianController.getAppointmentsByTechnician(user.getUserID());

        for (Appointment a : appts) {
            if (a.getStatus().trim().equalsIgnoreCase("Completed")
                    && !TechnicianController.hasAlreadySubmittedFeedback(
                            a.getAppointmentID(), user.getUserID())) {
                combo.addItem(a.getAppointmentID() + "  |  "
                    + a.getServiceType() + "  |  " + a.getAppointmentDate());
                apptIDs.add(a.getAppointmentID());
            }
        }

        if (combo.getItemCount() == 0) {
            combo.addItem("No completed appointments available");
            apptIDs.add(null);
        }

        return combo;
    }

    /** Swaps the combo box in-place with freshly read data from the file. */
    private void refreshCombo() {
        comboWrapper.remove(apptCombo);
        apptCombo = buildCombo();
        comboWrapper.add(apptCombo, BorderLayout.CENTER);
        comboWrapper.revalidate();
        comboWrapper.repaint();
        showStatus("Appointment list refreshed.", ACCENT);
    }

    // ── Footer ────────────────────────────────────────────────────────────────
    private JPanel buildFooter(TechnicianDashboardFrame dashboard) {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton submitBtn = styledBtn("Submit Feedback", PRIMARY);
        submitBtn.addActionListener(e -> doSubmit());

        JButton closeBtn = styledBtn("Cancel", TEXT_MUTED);
        closeBtn.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());

        footer.add(submitBtn);
        footer.add(closeBtn);
        return footer;
    }

    // ── Submit logic ──────────────────────────────────────────────────────────
    private void doSubmit() {
        int idx = apptCombo.getSelectedIndex();
        if (idx < 0 || idx >= apptIDs.size() || apptIDs.get(idx) == null) {
            showStatus("No valid appointment selected. Try clicking ↻ Refresh.", ERR_CLR);
            return;
        }

        String apptID  = apptIDs.get(idx);
        String message = messageArea.getText().trim();
        User   user    = Session.getLoggedInUser();

        if (user == null) {
            showStatus("Session expired. Please log in again.", ERR_CLR);
            return;
        }

        if (!TechnicianController.isValidFeedback(message)) {
            showStatus("Feedback notes cannot be empty.", ERR_CLR);
            return;
        }

        if (message.length() > 500) {
            showStatus("Feedback must be 500 characters or fewer.", ERR_CLR);
            return;
        }

        boolean ok = TechnicianController.submitFeedback(apptID, user.getUserID(), message);
        if (ok) {
            showStatus("✔  Feedback submitted successfully.", SUCCESS);
            messageArea.setText("");
            // Remove the just-submitted appointment from the combo immediately
            apptIDs.remove(idx);
            apptCombo.removeItemAt(idx);
            if (apptCombo.getItemCount() == 0) {
                apptCombo.addItem("No completed appointments available — mark one done first");
                apptIDs.add(null);
            }
        } else {
            showStatus("Feedback already submitted for this appointment.", WARNING);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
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
}