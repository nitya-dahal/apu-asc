package ui;

import logic.CustomerController;
import model.Appointment;
import model.User;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import static ui.CustomerDashboardFrame.*;

public class CustomerAppointmentsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    public CustomerAppointmentsPanel(CustomerDashboardFrame parent) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(820, 480));

        add(buildHeader(),        BorderLayout.NORTH);
        add(buildTable(),         BorderLayout.CENTER);
        add(buildFooter(parent),  BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("My Appointments");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Your full service appointment history");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(153, 230, 224));

        header.add(title, BorderLayout.NORTH);
        header.add(sub,   BorderLayout.SOUTH);
        return header;
    }

    private JScrollPane buildTable() {
        String[] cols = {"Appointment ID", "Service Type", "Date", "Time", "Technician ID", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        User user = Session.getLoggedInUser();
        ArrayList<Appointment> appts =
            CustomerController.getAppointmentsByCustomer(user.getUserID());

        if (appts.isEmpty()) {
            model.addRow(new Object[]{"—", "No appointments found.", "—", "—", "—", "—"});
        } else {
            for (Appointment a : appts) {
                model.addRow(new Object[]{
                    a.getAppointmentID(),
                    a.getServiceType(),
                    a.getAppointmentDate(),
                    a.getAppointmentTime(),
                    a.getTechnicianID(),
                    a.getStatus()
                });
            }
        }

        JTable table = new JTable(model);
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.getTableHeader().setFont(FONT_LABEL);
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(209, 250, 229));
        table.setSelectionForeground(TEXT_DARK);
        table.setGridColor(BORDER_CLR);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        // Colour-code status column
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String status = val != null ? val.toString() : "";
                if (status.equalsIgnoreCase("Completed")) {
                    setForeground(SUCCESS);
                } else if (status.equalsIgnoreCase("Pending") || status.equalsIgnoreCase("Assigned")) {
                    setForeground(WARNING);
                } else {
                    setForeground(TEXT_MUTED);
                }
                setFont(FONT_LABEL);
                return this;
            }
        });

        int[] widths = {120, 150, 100, 80, 120, 100};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        return scroll;
    }

    private JPanel buildFooter(CustomerDashboardFrame parent) {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton closeBtn = styledBtn("Close", TEXT_MUTED);
        closeBtn.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());
        footer.add(closeBtn);
        return footer;
    }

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