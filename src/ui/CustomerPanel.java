package ui;

import dao.CustomerDAO;
import model.Customer;
import util.UIUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CustomerPanel extends JPanel {

    private final CustomerDAO dao = new CustomerDAO();

    private JTable            table;
    private DefaultTableModel model;
    private JTextField        txtName, txtPhone, txtEmail, txtSearch;
    private JButton           btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnShowAll;
    private int               selectedId = -1;

    public CustomerPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setBackground(new Color(245, 246, 250));
        buildUI();
        refresh();
    }

    private void buildUI() {
        // ── Header + Search ───────────────────────────────────────
        JPanel north = new JPanel(new BorderLayout(0, 6));
        north.setOpaque(false);
        north.add(UIUtil.panelTitle("👥  Quản lý Khách hàng"), BorderLayout.NORTH);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        searchBar.setOpaque(false);
        JLabel searchLbl = new JLabel("Tìm kiếm (tên / SĐT):");
        searchLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch  = new JTextField(22);
        btnSearch  = UIUtil.primaryBtn("🔍  Tìm");
        btnShowAll = UIUtil.secondaryBtn("Tất cả");
        searchBar.add(searchLbl); searchBar.add(txtSearch);
        searchBar.add(btnSearch); searchBar.add(btnShowAll);
        north.add(searchBar, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        // ── Bảng ─────────────────────────────────────────────────
        String[] cols = {"ID", "Họ tên", "Số điện thoại", "Email"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UIUtil.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(2).setMaxWidth(140);
        table.getSelectionModel().addListSelectionListener(e -> fillForm());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        add(scroll, BorderLayout.CENTER);

        // ── Form ─────────────────────────────────────────────────
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(UIUtil.sectionBorder("Thông tin khách hàng"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        txtName  = new JTextField(20);
        txtPhone = new JTextField(14);
        txtEmail = new JTextField(20);

        UIUtil.addFormRow(form, gc, 0, "Họ tên:",         txtName);
        UIUtil.addFormRow(form, gc, 1, "Số điện thoại:",  txtPhone);
        UIUtil.addFormRow(form, gc, 2, "Email:",           txtEmail);

        btnAdd    = UIUtil.successBtn("＋  Thêm");
        btnUpdate = UIUtil.primaryBtn("✎  Sửa");
        btnDelete = UIUtil.dangerBtn ("✕  Xóa");
        btnClear  = UIUtil.secondaryBtn("↺  Xóa form");

        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2;
        form.add(UIUtil.actionBar(btnAdd, btnUpdate, btnDelete, btnClear), gc);
        add(form, BorderLayout.SOUTH);

        // ── Events ───────────────────────────────────────────────
        btnSearch.addActionListener(e -> search());
        txtSearch.addActionListener(e -> search());
        btnShowAll.addActionListener(e -> refresh());
        btnAdd.addActionListener(e -> addCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnClear.addActionListener(e -> clearForm());
    }

    public void refresh() {
        model.setRowCount(0);
        try {
            for (Customer c : dao.findAll())
                model.addRow(new Object[]{c.getCustomerId(), c.getFullName(), c.getPhone(), c.getEmail()});
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void search() {
        String kw = txtSearch.getText().trim();
        if (kw.isEmpty()) { refresh(); return; }
        model.setRowCount(0);
        try {
            for (Customer c : dao.search(kw))
                model.addRow(new Object[]{c.getCustomerId(), c.getFullName(), c.getPhone(), c.getEmail()});
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow(); if (row < 0) return;
        selectedId = (int) model.getValueAt(row, 0);
        txtName.setText((String) model.getValueAt(row, 1));
        txtPhone.setText((String) model.getValueAt(row, 2));
        Object email = model.getValueAt(row, 3);
        txtEmail.setText(email != null ? email.toString() : "");
    }

    private void addCustomer() {
        Customer c = readForm(); if (c == null) return;
        try { dao.insert(c); refresh(); clearForm(); JOptionPane.showMessageDialog(this, "Thêm khách hàng thành công!"); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void updateCustomer() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Chọn khách hàng cần sửa."); return; }
        Customer c = readForm(); if (c == null) return;
        c.setCustomerId(selectedId);
        try { dao.update(c); refresh(); clearForm(); JOptionPane.showMessageDialog(this, "Cập nhật thành công!"); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void deleteCustomer() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Chọn khách hàng cần xóa."); return; }
        if (JOptionPane.showConfirmDialog(this, "Xóa khách hàng này?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { dao.delete(selectedId); refresh(); clearForm(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private Customer readForm() {
        String name  = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        if (name.isEmpty())  { JOptionPane.showMessageDialog(this, "Nhập họ tên."); return null; }
        if (phone.isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập số điện thoại."); return null; }
        return new Customer(name, phone, txtEmail.getText().trim());
    }

    private void clearForm() {
        txtName.setText(""); txtPhone.setText(""); txtEmail.setText("");
        selectedId = -1; table.clearSelection();
    }
}
