package ui;

import logic.ManagerController;
import model.Comment;
import model.Feedback;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import static ui.ManagerDashboardFrame.*;

public class ViewFeedbackPanel extends JPanel {

	private static final long serialVersionUID = 1L;
    public ViewFeedbackPanel(ManagerDashboardFrame parent) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(820, 500));

        add(buildHeader(),        BorderLayout.NORTH);
        add(buildTabbedContent(), BorderLayout.CENTER);
        add(buildFooter(parent),  BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Feedbacks & Comments");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Read-only view of all technician feedbacks and customer comments");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(180, 200, 230));

        header.add(title, BorderLayout.NORTH);
        header.add(sub,   BorderLayout.SOUTH);
        return header;
    }

    private JTabbedPane buildTabbedContent() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT_LABEL);
        tabs.setBackground(CARD);

        tabs.addTab("Technician Feedbacks (" + ManagerController.getAllFeedbacks().size() + ")",
            buildFeedbackTab());
        tabs.addTab("Customer Comments (" + ManagerController.getAllComments().size() + ")",
            buildCommentsTab());

        return tabs;
    }

    private JScrollPane buildFeedbackTab() {
        String[] cols = {"Feedback ID", "Appointment ID", "Technician ID", "Message"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        ArrayList<Feedback> feedbacks = ManagerController.getAllFeedbacks();
        if (feedbacks.isEmpty()) {
            model.addRow(new Object[]{"—", "—", "—", "No feedbacks yet."});
        } else {
            for (Feedback f : feedbacks) {
                model.addRow(new Object[]{
                    f.getFeedbackID(), f.getAppointmentID(), f.getTechnicianID(), f.getMessage()
                });
            }
        }

        return wrapInScrollPane(model, new int[]{100, 120, 120, 340});
    }

    private JScrollPane buildCommentsTab() {
        String[] cols = {"Comment ID", "Appointment ID", "Customer ID", "Target Role", "Target ID", "Message", "Rating"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        ArrayList<Comment> comments = ManagerController.getAllComments();
        if (comments.isEmpty()) {
            model.addRow(new Object[]{"—", "—", "—", "—", "—", "No comments yet.", "—"});
        } else {
            for (Comment c : comments) {
                String ratingDisplay = c.getRating() > 0 ? c.getRating() + "/5" : "—";
                model.addRow(new Object[]{
                    c.getCommentID(), c.getAppointmentID(), c.getCustomerID(),
                    c.getTargetRole(), c.getTargetUserID(), c.getMessage(), ratingDisplay
                });
            }
        }

        return wrapInScrollPane(model, new int[]{90, 110, 100, 100, 90, 200, 60});
    }

    private JScrollPane wrapInScrollPane(DefaultTableModel model, int[] colWidths) {
        JTable table = new JTable(model);
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.getTableHeader().setFont(FONT_LABEL);
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(210, 225, 245));
        table.setGridColor(BORDER_CLR);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        for (int i = 0; i < colWidths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        return scroll;
    }

    private JPanel buildFooter(ManagerDashboardFrame parent) {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton closeBtn = new JButton("Close");
        closeBtn.setFont(FONT_BTN);
        closeBtn.setBackground(TEXT_MUTED);
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setBorder(new EmptyBorder(8, 18, 8, 18));
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());

        footer.add(closeBtn);
        return footer;
    }
}