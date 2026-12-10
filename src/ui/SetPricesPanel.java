package ui;

import logic.ManagerController;
import model.ServicePricing;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import static ui.ManagerDashboardFrame.*;

public class SetPricesPanel extends JPanel {

	private static final long serialVersionUID = 1L;
    private JTextField normalField;
    private JTextField majorField;
    private JLabel statusLabel;

    public SetPricesPanel(ManagerDashboardFrame parent) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(440, 320));

        add(buildHeader(),   BorderLayout.NORTH);
        add(buildForm(),     BorderLayout.CENTER);
        add(buildFooter(parent), BorderLayout.SOUTH);

        loadCurrentPrices();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("Set Service Prices");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Normal service: 1 hour  |  Major service: 3 hours");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(180, 200, 230));

        header.add(title, BorderLayout.NORTH);
        header.add(sub,   BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(24, 28, 24, 28));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(10, 8, 10, 8);
        gc.anchor  = GridBagConstraints.WEST;
        gc.fill    = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        JLabel normLabel = new JLabel("Normal Service Price (RM):");
        normLabel.setFont(FONT_LABEL);
        form.add(normLabel, gc);

        gc.gridx = 1; gc.weightx = 1;
        normalField = priceField();
        form.add(normalField, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        JLabel majorLabel = new JLabel("Major Service Price (RM):");
        majorLabel.setFont(FONT_LABEL);
        form.add(majorLabel, gc);

        gc.gridx = 1; gc.weightx = 1;
        majorField = priceField();
        form.add(majorField, gc);

        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2;
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        form.add(statusLabel, gc);

        return form;
    }

    private JPanel buildFooter(ManagerDashboardFrame parent) {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton saveBtn  = styledBtn("Save Prices", PRIMARY);
        JButton closeBtn = styledBtn("Close", TEXT_MUTED);

        saveBtn.addActionListener(e -> doSave());
        closeBtn.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());

        footer.add(saveBtn);
        footer.add(closeBtn);
        return footer;
    }

    private void loadCurrentPrices() {
        ServicePricing pricing = ManagerController.getServicePrices();
        normalField.setText(String.valueOf(pricing.getNormalServicePrice()));
        majorField.setText(String.valueOf(pricing.getMajorServicePrice()));
    }

    private void doSave() {
        String normStr  = normalField.getText().trim();
        String majorStr = majorField.getText().trim();

        double normalPrice, majorPrice;

        try {
            normalPrice = Double.parseDouble(normStr);
            majorPrice  = Double.parseDouble(majorStr);
        } catch (NumberFormatException ex) {
            showStatus("Please enter valid numbers.", new Color(200, 60, 60));
            return;
        }

        if (!ManagerController.isValidPrices(normalPrice, majorPrice)) {
            showStatus("Prices must be greater than 0.", new Color(200, 60, 60));
            return;
        }

        if (!ManagerController.isMajorPriceHigher(normalPrice, majorPrice)) {
            showStatus("Major service price must be higher than normal service price.", new Color(200, 60, 60));
            return;
        }

        ManagerController.setServicePrices(normalPrice, majorPrice);
        showStatus("✔  Prices saved successfully.", new Color(39, 174, 96));
    }

    private void showStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    private JTextField priceField() {
        JTextField f = new JTextField(10);
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(5, 10, 5, 10)
        ));
        return f;
    }

    private JButton styledBtn(String text, Color bg) {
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