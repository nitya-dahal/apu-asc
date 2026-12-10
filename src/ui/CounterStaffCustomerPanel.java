package ui;

import logic.CounterStaffContoller;
import model.Customer;

import javax.swing.JPanel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import static ui.CounterStaffDashboardFrame.*;

public class CounterStaffCustomerPanel extends JPanel {
	private static final long serialVersionUID = 1L;
    private final CounterStaffContoller controller = new CounterStaffContoller();
    private JTable customerTable;
    private DefaultTableModel tableModel;

    private JTextField txtName, txtUsername, txtPassword, txtCarPlate;

    public CounterStaffCustomerPanel(CounterStaffDashboardFrame dashboard) {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(800, 500));

        add(buildHeader(), BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildLeftForm(), buildRightTable());
        splitPane.setDividerLocation(300);
        splitPane.setEnabled(false);
        add(splitPane, BorderLayout.CENTER);

        add(buildFooter(), BorderLayout.SOUTH);
        loadCustomerData();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel title = new JLabel("Customer Account Management System");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        return header;
    }

    private JPanel buildLeftForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(16, 16, 16, 16));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        gc.gridy = 0; form.add(new JLabel("Name:"), gc);
        txtName = new JTextField(); gc.gridy = 1; form.add(txtName, gc);

        gc.gridy = 2; form.add(new JLabel("Username:"), gc);
        txtUsername = new JTextField(); gc.gridy = 3; form.add(txtUsername, gc);

        gc.gridy = 4; form.add(new JLabel("Password:"), gc);
        txtPassword = new JTextField(); gc.gridy = 5; form.add(txtPassword, gc);

        gc.gridy = 6; form.add(new JLabel("Car Plate Number:"), gc);
        txtCarPlate = new JTextField(); gc.gridy = 7; form.add(txtCarPlate, gc);

        return form;
    }

    private JPanel buildRightTable() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(BG);
        container.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID", "Full Name", "Username", "Car Plate"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        customerTable = new JTable(tableModel);
        customerTable.getSelectionModel().addListSelectionListener(e -> populateFieldsFromSelection());

        JScrollPane scroll = new JScrollPane(customerTable);
        container.add(scroll, BorderLayout.CENTER);
        return container;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JButton btnAdd = styledBtn("Register New", SUCCESS);
        JButton btnUpdate = styledBtn("Update Selected", ACCENT);
        JButton btnDelete = styledBtn("Delete Selected", ERR_CLR);
        JButton btnClose = styledBtn("Close Desk", TEXT_MUTED);

        btnAdd.addActionListener(e -> {
            String pw = txtPassword.getText().trim();
            if (pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Password cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (pw.length() < 8) {
                JOptionPane.showMessageDialog(this, "Password must be at least 8 characters.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            boolean success = controller.registerNewCustomer(txtName.getText(), txtUsername.getText(), pw, txtCarPlate.getText());
            handleResponse(success, "Customer account appended successfully!");
        });

        btnUpdate.addActionListener(e -> {
            int row = customerTable.getSelectedRow();
            if (row == -1) return;
            String cid = tableModel.getValueAt(row, 0).toString();
            String pw = txtPassword.getText().trim();
            // If password is provided, validate its length
            if (!pw.isEmpty() && pw.length() < 8) {
                JOptionPane.showMessageDialog(this, "New password must be at least 8 characters (or leave blank to keep existing).", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            boolean success = controller.updateCustomerProfile(cid, txtName.getText(), txtUsername.getText(), pw, txtCarPlate.getText());
            handleResponse(success, "Customer credentials updated safely.");
        });

        btnDelete.addActionListener(e -> {
            int row = customerTable.getSelectedRow();
            if (row == -1) return;
            String cid = tableModel.getValueAt(row, 0).toString();
            int confirm = JOptionPane.showConfirmDialog(this, "Purge customer record " + cid + "?", "Delete Guard", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = controller.deleteCustomerAccount(cid);
                handleResponse(success, "Record purged from database.");
            }
        });

        btnClose.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());

        footer.add(btnAdd); footer.add(btnUpdate); footer.add(btnDelete); footer.add(btnClose);
        return footer;
    }

    private void loadCustomerData() {
        tableModel.setRowCount(0);
        ArrayList<Customer> list = controller.getAllCustomers();
        for (Customer c : list) {
            tableModel.addRow(new Object[]{c.getUserID(), c.getName(), c.getUsername(), c.getCarPlateNumber()});
        }
    }

    private void populateFieldsFromSelection() {
        int row = customerTable.getSelectedRow();
        if (row != -1) {
            txtName.setText(tableModel.getValueAt(row, 1).toString());
            txtUsername.setText(tableModel.getValueAt(row, 2).toString());
            txtCarPlate.setText(tableModel.getValueAt(row, 3).toString());
            txtPassword.setText(""); 
        }
    }

    private void handleResponse(boolean success, String msg) {
        if (success) {
            JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
            loadCustomerData();
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Operation rejected. Please inspect fields or error log trace.", "Execution Fault", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        txtName.setText(""); txtUsername.setText(""); txtPassword.setText(""); txtCarPlate.setText("");
        customerTable.clearSelection();
    }
}