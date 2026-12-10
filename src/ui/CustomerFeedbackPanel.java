package ui;

import logic.CustomerController;
import model.Comment;
import model.Feedback;
import model.User;
import util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import static ui.CustomerDashboardFrame.*;
import static ui.CustomerAppointmentsPanel.styledBtn;

public class CustomerFeedbackPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    public CustomerFeedbackPanel(CustomerDashboardFrame parent) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(820, 480));

        add(buildHeader(),        BorderLayout.NORTH);
        add(buildTabs(),          BorderLayout.CENTER);
        add(buildFooter(parent),  BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Feedbacks & My Comments");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Technician feedback on your appointments, and comments you have left");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(153, 230, 224));

        header.add(title, BorderLayout.NORTH);
        header.add(sub,   BorderLayout.SOUTH);
        return header;
    }

    private JTabbedPane buildTabs() {
        User user = Session.getLoggedInUser();
        String cid = user.getUserID();

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT_LABEL);
        tabs.setBackground(CARD);

        ArrayList<Feedback> feedbacks = CustomerController.getFeedbacksByCustomer(cid);
        ArrayList<Comment>  comments  = CustomerController.getCommentsByCustomer(cid);

        tabs.addTab("Technician Feedbacks (" + feedbacks.size() + ")", buildFeedbackTab(feedbacks));
        tabs.addTab("My Comments (" + comments.size() + ")",           buildCommentsTab(comments));

        return tabs;
    }

    private JScrollPane buildFeedbackTab(ArrayList<Feedback> feedbacks) {
        String[] cols = {"Feedback ID", "Appointment ID", "Technician ID", "Message"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        if (feedbacks.isEmpty()) {
            model.addRow(new Object[]{"—", "—", "—", "No technician feedbacks yet."});
        } else {
            for (Feedback f : feedbacks) {
                model.addRow(new Object[]{
                    f.getFeedbackID(), f.getAppointmentID(),
                    f.getTechnicianID(), f.getMessage()
                });
            }
        }

        return wrapTable(model, new int[]{100, 120, 120, 360});
    }

    private JScrollPane buildCommentsTab(ArrayList<Comment> comments) {
        String[] cols = {"Comment ID", "Appointment ID", "Target Role", "Target ID", "Message", "Rating"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        if (comments.isEmpty()) {
            model.addRow(new Object[]{"—", "—", "—", "—", "You have not left any comments yet.", "—"});
        } else {
            for (Comment c : comments) {
                String ratingStr = c.getRating() > 0 ? c.getRating() + "/5" : "—";
                model.addRow(new Object[]{
                    c.getCommentID(), c.getAppointmentID(),
                    c.getTargetRole(), c.getTargetUserID(),
                    c.getMessage(), ratingStr
                });
            }
        }

        return wrapTable(model, new int[]{90, 110, 110, 90, 240, 60});
    }

    private JScrollPane wrapTable(DefaultTableModel model, int[] widths) {
        JTable table = new JTable(model);
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.getTableHeader().setFont(FONT_LABEL);
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(209, 250, 229));
        table.setGridColor(BORDER_CLR);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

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
}