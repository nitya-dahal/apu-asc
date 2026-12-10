package ui;

import logic.CounterStaffContoller;
import model.User;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

import static ui.CounterStaffDashboardFrame.*;

public class CounterStaffBookingPanel extends JPanel{
	private static final long serialVersionUID = 1L;
    private final CounterStaffContoller controller = new CounterStaffContoller();

    private JTextField txtCustomerID, txtTechnicianID, txtDate, txtTime;
    private JComboBox<String> comboServiceType;

    public CounterStaffBookingPanel(CounterStaffDashboardFrame dashboard) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(500, 420));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel title = new JLabel("Book Vehicle Service Appointment");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.NORTH);
        return header;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; form.add(new JLabel("Customer ID (e.g. C001):"), gc);
        txtCustomerID = new JTextField(15); gc.gridx = 1; form.add(txtCustomerID, gc);

        gc.gridx = 0; gc.gridy = 1; form.add(new JLabel("Technician ID (e.g. T001):"), gc);
        txtTechnicianID = new JTextField(15); gc.gridx = 1; form.add(txtTechnicianID, gc);

        gc.gridx = 0; gc.gridy = 2; form.add(new JLabel("Service Type Option:"), gc);
        comboServiceType = new JComboBox<>(new String[]{"Normal Service", "Major Service"});
        gc.gridx = 1; form.add(comboServiceType, gc);

        gc.gridx = 0; gc.gridy = 3; form.add(new JLabel("Date (YYYY-MM-DD):"), gc);
        txtDate = new JTextField(LocalDate.now().toString()); gc.gridx = 1; form.add(txtDate, gc);

        gc.gridx = 0; gc.gridy = 4; form.add(new JLabel("Time Frame (e.g. 14:00):"), gc);
        txtTime = new JTextField(15); gc.gridx = 1; form.add(txtTime, gc);

        return form;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton btnBook = styledBtn("Commit Booking", PRIMARY);
        JButton btnCancel = styledBtn("Cancel", TEXT_MUTED);

        btnBook.addActionListener(e -> {
            User currentStaff = Session.getLoggedInUser();
            String staffID = (currentStaff != null) ? currentStaff.getUserID() : "STAFF_SYS";

            // Validate time format HH:MM
            String timeInput = txtTime.getText().trim();
            if (!timeInput.matches("^([01]?\\d|2[0-3]):[0-5]\\d$")) {
                JOptionPane.showMessageDialog(this, "Invalid time format. Please enter time as HH:MM (e.g. 09:00 or 14:30).", "Time Format Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean ok = controller.bookServiceAppointment(
                txtCustomerID.getText().trim(),
                staffID,
                txtTechnicianID.getText().trim(),
                comboServiceType.getSelectedItem().toString(),
                txtDate.getText().trim(),
                txtTime.getText().trim()
            );

            if (ok) {
                JOptionPane.showMessageDialog(this, "Appointment cataloged successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                SwingUtilities.getWindowAncestor(this).dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Scheduling failure. Check outstanding balances or technician resource conflicts.", "Conflict Detected", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnCancel.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());

        footer.add(btnBook); footer.add(btnCancel);
        return footer;
    }

}