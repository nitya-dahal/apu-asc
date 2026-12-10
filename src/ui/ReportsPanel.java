package ui;

import logic.ManagerController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import static ui.ManagerDashboardFrame.*;

public class ReportsPanel extends JPanel {
	
	private static final long serialVersionUID = 1L;
    private JTextArea reportArea;

    public ReportsPanel(ManagerDashboardFrame parent) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(600, 520));

        add(buildHeader(),       BorderLayout.NORTH);
        add(buildReportArea(),   BorderLayout.CENTER);
        add(buildFooter(parent), BorderLayout.SOUTH);

        loadReport();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Operational Report");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Live summary generated from all system data");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(180, 200, 230));

        header.add(title, BorderLayout.NORTH);
        header.add(sub,   BorderLayout.SOUTH);
        return header;
    }

    private JScrollPane buildReportArea() {
        reportArea = new JTextArea();
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        reportArea.setEditable(false);
        reportArea.setBackground(new Color(250, 251, 253));
        reportArea.setForeground(TEXT_DARK);
        reportArea.setBorder(new EmptyBorder(16, 20, 16, 20));
        reportArea.setLineWrap(false);

        JScrollPane scroll = new JScrollPane(reportArea);
        scroll.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 0, BORDER_CLR));
        return scroll;
    }

    private JPanel buildFooter(ManagerDashboardFrame parent) {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton refreshBtn = styledBtn("↻ Refresh",     ACCENT);
        JButton exportBtn  = styledBtn("⬇ Export .txt", new Color(39, 130, 80));
        JButton closeBtn   = styledBtn("Close",          TEXT_MUTED);

        refreshBtn.addActionListener(e -> loadReport());

        exportBtn.addActionListener(e -> {
            boolean ok = ManagerController.exportReportToFile();
            if (ok) {
                JOptionPane.showMessageDialog(this,
                    "Report exported to data/report_export.txt",
                    "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Export failed. Check file permissions.",
                    "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        closeBtn.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());

        footer.add(refreshBtn);
        footer.add(exportBtn);
        footer.add(Box.createHorizontalStrut(10));
        footer.add(closeBtn);
        return footer;
    }

    private void loadReport() {
        reportArea.setText(ManagerController.generateReport());
        reportArea.setCaretPosition(0);
    }

    private JButton styledBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }
}