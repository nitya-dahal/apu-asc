package ui;

import logic.CounterStaffContoller;
import model.Appointment;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

import static ui.CounterStaffDashboardFrame.*;

public class CounterStaffPaymentPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final CounterStaffContoller controller = new CounterStaffContoller();
    private JComboBox<String> comboAppointments;
    private final ArrayList<Appointment> pendingList = new ArrayList<>();

    public CounterStaffPaymentPanel(CounterStaffDashboardFrame dashboard) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(520, 260));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel title = new JLabel("Process Billings & Export Invoices");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.NORTH);
        return header;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(10, 10, 10, 10);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0;
        form.add(new JLabel("Unpaid Appointment Registry:"), gc);

        comboAppointments = new JComboBox<>();
        comboAppointments.setFont(FONT_BODY);
        
        // Scan files for active unpaid invoices
        ArrayList<Appointment> all = controller.getAllAppointments();
        for (Appointment a : all) {
            if (a.getStatus().equalsIgnoreCase("Assigned") || a.getStatus().equalsIgnoreCase("Unpaid")) {
                comboAppointments.addItem(a.getAppointmentID() + " - " + a.getCustomerID() + " (" + a.getServiceType() + ")");
                pendingList.add(a);
            }
        }

        if (comboAppointments.getItemCount() == 0) {
            comboAppointments.addItem("No accounts outstanding payment records.");
        }

        gc.gridx = 1; gc.weightx = 1;
        form.add(comboAppointments, gc);

        return form;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton btnPay = styledBtn("Process Payment", SUCCESS);
        JButton btnClose = styledBtn("Cancel", TEXT_MUTED);

        btnPay.addActionListener(e -> {
            int idx = comboAppointments.getSelectedIndex();
            if (idx == -1 || pendingList.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No outstanding account target selected.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Appointment target = pendingList.get(idx);
            boolean ok = controller.collectPaymentAndGenerateReceipt(target.getAppointmentID(), target.getServiceType());

            if (ok) {
                JOptionPane.showMessageDialog(this, "Receipt and ledger pipeline updated successfully!", "Transaction Cleared", JOptionPane.INFORMATION_MESSAGE);
                pendingList.remove(idx);
                comboAppointments.removeItemAt(idx);
                if (comboAppointments.getItemCount() == 0) {
                    comboAppointments.addItem("No accounts outstanding payment records.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Process pipeline broken. Check text registry database files formatting.", "IO Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnClose.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());

        footer.add(btnPay); footer.add(btnClose);
        return footer;
    }
}