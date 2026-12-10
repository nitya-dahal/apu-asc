package ui;

import logic.CustomerController;
import model.Payment;
import model.User;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import static ui.CustomerDashboardFrame.*;
import static ui.CustomerAppointmentsPanel.styledBtn;

public class CustomerPaymentsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    public CustomerPaymentsPanel(CustomerDashboardFrame parent) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(720, 440));

        add(buildHeader(),        BorderLayout.NORTH);
        add(buildContent(),       BorderLayout.CENTER);
        add(buildFooter(parent),  BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Payment History");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("All payments made for your appointments");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(153, 230, 224));

        header.add(title, BorderLayout.NORTH);
        header.add(sub,   BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG);

        User user = Session.getLoggedInUser();
        ArrayList<Payment> payments =
            CustomerController.getPaymentsByCustomer(user.getUserID());
        double totalSpent = CustomerController.getTotalSpent(user.getUserID());

        // Table
        String[] cols = {"Payment ID", "Appointment ID", "Amount (RM)", "Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        if (payments.isEmpty()) {
            model.addRow(new Object[]{"—", "No payments found.", "—", "—"});
        } else {
            for (Payment p : payments) {
                model.addRow(new Object[]{
                    p.getPaymentID(),
                    p.getAppointmentID(),
                    String.format("%.2f", p.getAmount()),
                    p.getPaymentDate()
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

        int[] widths = {120, 160, 120, 140};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        // Total bar
        JPanel totalBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        totalBar.setBackground(CARD);
        totalBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JLabel totalLbl = new JLabel("Total Spent:");
        totalLbl.setFont(FONT_LABEL);
        totalLbl.setForeground(TEXT_MUTED);

        JLabel totalVal = new JLabel(String.format("RM %.2f", totalSpent));
        totalVal.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalVal.setForeground(ACCENT);

        totalBar.add(totalLbl);
        totalBar.add(totalVal);

        content.add(scroll,   BorderLayout.CENTER);
        content.add(totalBar, BorderLayout.SOUTH);
        return content;
    }

    private JPanel buildFooter(CustomerDashboardFrame parent) {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JLabel statusLbl = new JLabel(" ");
        statusLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JButton exportBtn = styledBtn("Export History", ACCENT);
        exportBtn.addActionListener(e -> {
            User user = Session.getLoggedInUser();
            boolean ok = CustomerController.exportHistoryToFile(
                user.getUserID(), user.getName());
            if (ok) {
                statusLbl.setText("✔  Exported to data/history_" + user.getUserID() + ".txt");
                statusLbl.setForeground(SUCCESS);
            } else {
                statusLbl.setText("Export failed. Please try again.");
                statusLbl.setForeground(ERR_CLR);
            }
        });

        JButton closeBtn = styledBtn("Close", TEXT_MUTED);
        closeBtn.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());

        footer.add(statusLbl);
        footer.add(exportBtn);
        footer.add(closeBtn);
        return footer;
    }
}