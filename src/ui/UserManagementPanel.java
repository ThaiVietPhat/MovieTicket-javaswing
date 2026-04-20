package ui;

import dao.UserDAO;
import model.User;
import util.UIUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UserManagementPanel extends JPanel {

    private final UserDAO dao = new UserDAO();

    private JTable            table;
    private DefaultTableModel model;
    private JTextField        txtUsername;
    private JPasswordField    txtPassword;
    private JComboBox<String> cmbRole;
    private JButton           btnAdd, btnUpdate, btnDelete, btnClear;
    private int               selectedId = -1;

    public UserManagementPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setBackground(new Color(245, 246, 250));
        buildUI();
        refresh();
    }

    private void buildUI() {
        add(UIUtil.panelTitle("⚙️  Quản lý Tài khoản  (Admin only)"), BorderLayout.NORTH);

        String[] cols = {"ID", "Tên đăng nhập", "Quyền"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UIUtil.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(2).setMaxWidth(90);
        table.getSelectionModel().addListSelectionListener(e -> fillForm());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        add(scroll, BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(UIUtil.sectionBorder("Thông tin tài khoản"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        txtUsername = new JTextField(16);
        txtPassword = new JPasswordField(16);
        cmbRole     = new JComboBox<>(new String[]{"staff", "admin"});

        UIUtil.addFormRow(form, gc, 0, "Tên đăng nhập:", txtUsername);
        UIUtil.addFormRow(form, gc, 1, "Mật khẩu:",      txtPassword);
        UIUtil.addFormRow(form, gc, 2, "Quyền:",           cmbRole);

        btnAdd    = UIUtil.successBtn("＋  Thêm");
        btnUpdate = UIUtil.primaryBtn("✎  Sửa");
        btnDelete = UIUtil.dangerBtn ("✕  Xóa");
        btnClear  = UIUtil.secondaryBtn("↺  Xóa form");

        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2;
        form.add(UIUtil.actionBar(btnAdd, btnUpdate, btnDelete, btnClear), gc);
        add(form, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addUser());
        btnUpdate.addActionListener(e -> updateUser());
        btnDelete.addActionListener(e -> deleteUser());
        btnClear.addActionListener(e -> clearForm());
    }

    public void refresh() {
        model.setRowCount(0);
        try {
            for (User u : dao.findAll())
                model.addRow(new Object[]{u.getUserId(), u.getUsername(), u.getRole()});
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow(); if (row < 0) return;
        selectedId = (int) model.getValueAt(row, 0);
        txtUsername.setText((String) model.getValueAt(row, 1));
        txtPassword.setText("");
        cmbRole.setSelectedItem(model.getValueAt(row, 2));
    }

    private void addUser() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        if (username.isEmpty() || password.isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập đủ tên và mật khẩu."); return; }
        try {
            if (dao.existsUsername(username)) { JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại."); return; }
            dao.insert(new User(username, password, (String) cmbRole.getSelectedItem()));
            refresh(); clearForm();
            JOptionPane.showMessageDialog(this, "Tạo tài khoản thành công!");
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void updateUser() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Chọn tài khoản cần sửa."); return; }
        String password = new String(txtPassword.getPassword()).trim();
        if (password.isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập mật khẩu mới."); return; }
        try {
            dao.update(new User(selectedId, txtUsername.getText().trim(), password, (String) cmbRole.getSelectedItem()));
            refresh(); clearForm();
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void deleteUser() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Chọn tài khoản cần xóa."); return; }
        if (JOptionPane.showConfirmDialog(this, "Xóa tài khoản này?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { dao.delete(selectedId); refresh(); clearForm(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void clearForm() {
        txtUsername.setText(""); txtPassword.setText("");
        cmbRole.setSelectedIndex(0);
        selectedId = -1; table.clearSelection();
    }
}
