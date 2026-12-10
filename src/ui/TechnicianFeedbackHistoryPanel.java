package ui;

import logic.TechnicianController;
import model.Feedback;
import model.User;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import static ui.TechnicianDashboardFrame.*;
import static ui.TechnicianAppointmentsPanel.styledBtn;

public class TechnicianFeedbackHistoryPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    public TechnicianFeedbackHistoryPanel(TechnicianDashboardFrame dashboard) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(700, 420));

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildTable(),   BorderLayout.CENTER);
        add(buildFooter(),  BorderLayout.SOUTH);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Feedback History");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("All feedback you have previously submitted");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(253, 230, 138));

        header.add(title, BorderLayout.NORTH);
        header.add(sub,   BorderLayout.SOUTH);
        return header;
    }

    // ── Table ─────────────────────────────────────────────────────────────────
    private JScrollPane buildTable() {
        String[] cols = {"Feedback ID", "Appointment ID", "Notes"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        User user = Session.getLoggedInUser();
        ArrayList<Feedback> feedbacks =
            TechnicianController.getFeedbackByTechnician(user.getUserID());

        if (feedbacks.isEmpty()) {
            model.addRow(new Object[]{"—", "—", "No feedback submitted yet."});
        } else {
            for (Feedback f : feedbacks) {
                model.addRow(new Object[]{
                    f.getFeedbackID(),
                    f.getAppointmentID(),
                    f.getMessage()
                });
            }
        }

        JTable table = new JTable(model);
        table.setFont(FONT_BODY);
        table.setRowHeight(30);
        table.getTableHeader().setFont(FONT_LABEL);
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(254, 243, 199));
        table.setSelectionForeground(TEXT_DARK);
        table.setGridColor(BORDER_CLR);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        // Let the Notes column wrap by giving it most of the width
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(440);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        return scroll;
    }

    // ── Footer ────────────────────────────────────────────────────────────────
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton closeBtn = styledBtn("Close", TEXT_MUTED);
        closeBtn.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());
        footer.add(closeBtn);
        return footer;
    }
}
