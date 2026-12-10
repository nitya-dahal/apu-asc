package ui;

import logic.ManagerController;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import static ui.ManagerDashboardFrame.*;

public class ManageStaffPanel extends JPanel {

	private static final long serialVersionUID = 1L;
    @SuppressWarnings("unused")
	private final ManagerDashboardFrame parent;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JComboBox<String> roleFilter;

    private static final String[] COLUMNS = {"ID", "Name", "Username", "Password", "Role", "Extra Field"};

    public ManageStaffPanel(ManagerDashboardFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout(0, 0));
        setBackground(BG);
        setPreferredSize(new Dimension(860, 560));

        add(buildToolbar(), BorderLayout.NORTH);
        add(buildTable(),   BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);

        loadTable("All", "");
    }

    // Toolbar
    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bar.setBackground(CARD);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));

        JLabel title = new JLabel("Manage Staff");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(PRIMARY);

        searchField = new JTextField(18);
        searchField.setFont(FONT_BODY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(4, 8, 4, 8)
        ));

        roleFilter = new JComboBox<>(new String[]{"All", "Manager", "Counter Staff", "Technician"});
        roleFilter.setFont(FONT_BODY);

        JButton searchBtn = actionButton("Search", ACCENT);
        searchBtn.addActionListener(e -> loadTable(
            (String) roleFilter.getSelectedItem(), searchField.getText().trim()));

        JButton clearBtn = actionButton("Clear", TEXT_MUTED);
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            roleFilter.setSelectedIndex(0);
            loadTable("All", "");
        });

        bar.add(title);
        bar.add(Box.createHorizontalStrut(20));
        bar.add(new JLabel("Search:"));
        bar.add(searchField);
        bar.add(new JLabel("Role:"));
        bar.add(roleFilter);
        bar.add(searchBtn);
        bar.add(clearBtn);

        return bar;
    }

    // Staff table 
    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.getTableHeader().setFont(FONT_LABEL);
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(210, 225, 245));
        table.setSelectionForeground(TEXT_DARK);
        table.setGridColor(BORDER_CLR);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        // Column widths
        int[] widths = {70, 150, 120, 100, 110, 150};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(CARD);
        return scroll;
    }

    // Action buttons row
    private JPanel buildButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton addBtn    = actionButton("+ Add Staff",   PRIMARY);
        JButton editBtn   = actionButton("✎ Edit",        ACCENT);
        JButton deleteBtn = actionButton("✕ Delete",      new Color(190, 50, 50));
        JButton closeBtn  = actionButton("Close",         TEXT_MUTED);

        addBtn.addActionListener(e    -> showAddDialog());
        editBtn.addActionListener(e   -> showEditDialog());
        deleteBtn.addActionListener(e -> doDelete());
        closeBtn.addActionListener(e  -> SwingUtilities.getWindowAncestor(this).dispose());

        panel.add(addBtn);
        panel.add(editBtn);
        panel.add(deleteBtn);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(closeBtn);

        return panel;
    }

    // Load / refresh table
    private void loadTable(String role, String keyword) {
        tableModel.setRowCount(0);

        ArrayList<User> list;
        if (!keyword.isEmpty()) {
            list = ManagerController.searchStaffByName(keyword);
        } else if (role.equals("All")) {
            list = ManagerController.getAllStaff();
        } else {
            list = ManagerController.getStaffByRole(role);
        }

        for (User u : list) {
            String extra = "";
            if (u instanceof model.Manager)      extra = ((model.Manager) u).getDepartment();
            else if (u instanceof model.CounterStaff) extra = ((model.CounterStaff) u).getPhoneNumber();
            else if (u instanceof model.Technician)   extra = ((model.Technician) u).getSpecialty();

            tableModel.addRow(new Object[]{
                u.getUserID(), u.getName(), u.getUsername(), u.getPassword(), u.getRole(), extra
            });
        }
    }

    // Add dialog 
    private void showAddDialog() {
        JTextField nameF  = new JTextField(18);
        JTextField userF  = new JTextField(18);
        JTextField passF  = new JTextField(18);
        JTextField extraF = new JTextField(18);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Manager", "Counter Staff", "Technician"});

        JPanel form = buildForm(new String[]{"Name", "Username", "Password", "Extra Field", "Role"},
                                new JComponent[]{nameF, userF, passF, extraF, roleBox});

        int result = JOptionPane.showConfirmDialog(this, form, "Add New Staff",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;

        String name  = nameF.getText().trim();
        String user  = userF.getText().trim();
        String pass  = passF.getText().trim();
        String extra = extraF.getText().trim();
        String role  = (String) roleBox.getSelectedItem();

        if (!ManagerController.isValidStaffInput(name, user, pass, extra)) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ManagerController.isValidPassword(pass)) {
            JOptionPane.showMessageDialog(this, ManagerController.getPasswordRequirements(), "Weak Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ManagerController.isUsernameTaken(user, null)) {
            JOptionPane.showMessageDialog(this, "Username already exists.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ManagerController.addStaff(name, user, pass, role, extra);
        loadTable("All", "");
        JOptionPane.showMessageDialog(this, "Staff added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // Edit dialog
    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a staff member to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id    = (String) tableModel.getValueAt(row, 0);
        String name  = (String) tableModel.getValueAt(row, 1);
        String uname = (String) tableModel.getValueAt(row, 2);
        String extra = (String) tableModel.getValueAt(row, 5);

        JTextField nameF  = new JTextField(name,  18);
        JTextField userF  = new JTextField(uname, 18);
        JTextField passF  = new JTextField(18);
        JTextField extraF = new JTextField(extra, 18);

        passF.setToolTipText("Leave blank to keep current password");

        JPanel form = buildForm(
            new String[]{"Name", "Username", "New Password (leave blank to keep)", "Extra Field"},
            new JComponent[]{nameF, userF, passF, extraF}
        );

        int result = JOptionPane.showConfirmDialog(this, form, "Edit Staff — " + id,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;

        String newName  = nameF.getText().trim();
        String newUser  = userF.getText().trim();
        String newPass  = passF.getText().trim();
        String newExtra = extraF.getText().trim();

        // Keep old password if blank
        if (newPass.isEmpty()) {
            ArrayList<User> all = ManagerController.getAllStaff();
            for (User u : all) {
                if (u.getUserID().equals(id)) { newPass = u.getPassword(); break; }
            }
        } else if (!ManagerController.isValidPassword(newPass)) {
            JOptionPane.showMessageDialog(this, ManagerController.getPasswordRequirements(), "Weak Password", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!ManagerController.isValidStaffInput(newName, newUser, newPass, newExtra)) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!newUser.equals(uname) && ManagerController.isUsernameTaken(newUser, id)) {
            JOptionPane.showMessageDialog(this, "Username already taken.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ManagerController.updateStaff(id, newName, newUser, newPass, newExtra);
        loadTable("All", "");
        JOptionPane.showMessageDialog(this, "Staff updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // Delete
    private void doDelete() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a staff member to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id   = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete " + name + " (" + id + ")? This cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            ManagerController.deleteStaff(id);
            loadTable("All", "");
            JOptionPane.showMessageDialog(this, "Staff deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Helpers 
    private JPanel buildForm(String[] labels, JComponent[] fields) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.anchor = GridBagConstraints.WEST;

        for (int i = 0; i < labels.length; i++) {
            gc.gridx = 0; gc.gridy = i; gc.weightx = 0;
            JLabel lbl = new JLabel(labels[i] + ":");
            lbl.setFont(FONT_LABEL);
            form.add(lbl, gc);

            gc.gridx = 1; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL;
            form.add(fields[i], gc);
        }

        return form;
    }

    private JButton actionButton(String text, Color bg) {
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