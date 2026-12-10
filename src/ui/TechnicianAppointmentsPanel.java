package ui;

import logic.TechnicianController;
import model.Appointment;
import model.User;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import static ui.TechnicianDashboardFrame.*;

public class TechnicianAppointmentsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private DefaultTableModel tableModel;
    private JTable table;
    private JComboBox<String> filterBox;
    private JLabel statusLabel;

    public TechnicianAppointmentsPanel(TechnicianDashboardFrame dashboard) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(860, 500));

        add(buildHeader(),           BorderLayout.NORTH);
        add(buildTableArea(),        BorderLayout.CENTER);
        add(buildFooter(dashboard),  BorderLayout.SOUTH);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("My Appointments");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("View assigned jobs and mark them as completed");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(253, 230, 138));

        // Filter dropdown (extra feature)
        filterBox = new JComboBox<>(new String[]{"All", "Assigned", "Completed"});
        filterBox.setFont(FONT_BODY);
        filterBox.setPreferredSize(new Dimension(130, 26));
        filterBox.addActionListener(e -> refreshTable());

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topRight.setOpaque(false);
        JLabel filterLabel = new JLabel("Filter:");
        filterLabel.setForeground(new Color(253, 230, 138));
        filterLabel.setFont(FONT_BODY);
        topRight.add(filterLabel);
        topRight.add(filterBox);

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);
        textCol.add(title);
        textCol.add(Box.createVerticalStrut(3));
        textCol.add(sub);

        header.add(textCol,   BorderLayout.WEST);
        header.add(topRight,  BorderLayout.EAST);
        return header;
    }

    // ── Table ─────────────────────────────────────────────────────────────────
    private JScrollPane buildTableArea() {
        String[] cols = {"Appt ID", "Customer ID", "Service Type", "Date", "Time", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.getTableHeader().setFont(FONT_LABEL);
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(254, 243, 199));
        table.setSelectionForeground(TEXT_DARK);
        table.setGridColor(BORDER_CLR);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        // Colour-code status column
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String s = val != null ? val.toString() : "";
                if (s.equalsIgnoreCase("Completed")) setForeground(SUCCESS);
                else setForeground(WARNING);
                setFont(FONT_LABEL);
                return this;
            }
        });

        int[] widths = {90, 100, 150, 110, 80, 100};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        refreshTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        return scroll;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        User user = Session.getLoggedInUser();
        ArrayList<Appointment> appts =
            TechnicianController.getAppointmentsByTechnician(user.getUserID());

        String filter = filterBox != null ? (String) filterBox.getSelectedItem() : "All";

        boolean any = false;
        for (Appointment a : appts) {
            if (!filter.equals("All") && !a.getStatus().equalsIgnoreCase(filter)) continue;
            tableModel.addRow(new Object[]{
                a.getAppointmentID(),
                a.getCustomerID(),
                a.getServiceType(),
                a.getAppointmentDate(),
                a.getAppointmentTime(),
                a.getStatus()
            });
            any = true;
        }

        if (!any) {
            tableModel.addRow(new Object[]{"—", "—", "No appointments found.", "—", "—", "—"});
        }
    }

    // ── Footer ────────────────────────────────────────────────────────────────
    private JPanel buildFooter(TechnicianDashboardFrame dashboard) {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR),
            new EmptyBorder(8, 14, 8, 14)
        ));

        statusLabel = new JLabel(" ");
        statusLabel.setFont(FONT_BODY);
        statusLabel.setMinimumSize(new Dimension(300, 18));
        statusLabel.setPreferredSize(new Dimension(300, 18));

        JButton markDoneBtn = styledBtn("✔  Mark as Completed", SUCCESS);
        markDoneBtn.addActionListener(e -> doMarkCompleted());

        JButton closeBtn = styledBtn("Close", TEXT_MUTED);
        closeBtn.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(markDoneBtn);
        buttons.add(closeBtn);

        footer.add(statusLabel, BorderLayout.WEST);
        footer.add(buttons,     BorderLayout.EAST);
        return footer;
    }

    // ── Mark completed logic ──────────────────────────────────────────────────
    private void doMarkCompleted() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showStatus("Please select an appointment first.", ERR_CLR);
            return;
        }

        if (tableModel.getRowCount() == 0) {
            showStatus("No appointments to update.", ERR_CLR);
            return;
        }

        Object apptVal = tableModel.getValueAt(row, 0);
        Object statVal = tableModel.getValueAt(row, 5);

        if (apptVal == null || statVal == null) {
            showStatus("No valid appointment selected.", ERR_CLR);
            return;
        }

        String apptID = apptVal.toString();
        String status = statVal.toString();

        if (apptID.equals("—")) {
            showStatus("No valid appointment selected.", ERR_CLR);
            return;
        }

        if (status.equalsIgnoreCase("Completed")) {
            showStatus("This appointment is already completed.", WARNING);
            return;
        }

        // Confirmation dialog (extra feature)
        int confirm = JOptionPane.showConfirmDialog(this,
            "Mark appointment " + apptID + " as Completed?\n\nThis action cannot be undone.",
            "Confirm Completion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        boolean ok = TechnicianController.markCompleted(apptID);
        if (ok) {
            showStatus("✔  Appointment " + apptID + " marked as Completed.", SUCCESS);
            refreshTable();
        } else {
            showStatus("Update failed. Please try again.", ERR_CLR);
        }
    }

    private void showStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    // ── Shared button helper ──────────────────────────────────────────────────
    static JButton styledBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        return btn;
    }
}
