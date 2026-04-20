package ui;

import dao.RoomDAO;
import model.Room;
import util.UIUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RoomPanel extends JPanel {

    private final RoomDAO dao = new RoomDAO();

    private JTable            table;
    private DefaultTableModel model;
    private JTextField        txtName, txtSeats, txtLayout;
    private JButton           btnAdd, btnUpdate, btnDelete, btnClear;
    private int               selectedId = -1;

    public RoomPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setBackground(new Color(245, 246, 250));
        buildUI();
        refresh();
    }

    private void buildUI() {
        add(UIUtil.panelTitle("🏠  Quản lý Phòng chiếu"), BorderLayout.NORTH);

        String[] cols = {"ID", "Tên phòng", "Tổng ghế", "Sơ đồ (RxC)"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UIUtil.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(2).setMaxWidth(100);
        table.getColumnModel().getColumn(3).setMaxWidth(120);
        table.getSelectionModel().addListSelectionListener(e -> fillForm());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        add(scroll, BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(UIUtil.sectionBorder("Thông tin phòng"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        txtName   = new JTextField(18);
        txtSeats  = new JTextField(8);
        txtLayout = new JTextField(8);

        UIUtil.addFormRow(form, gc, 0, "Tên phòng:",        txtName);
        UIUtil.addFormRow(form, gc, 1, "Tổng ghế:",         txtSeats);
        UIUtil.addFormRow(form, gc, 2, "Layout (vd 8x10):", txtLayout);

        btnAdd    = UIUtil.successBtn("＋  Thêm");
        btnUpdate = UIUtil.primaryBtn("✎  Sửa");
        btnDelete = UIUtil.dangerBtn ("✕  Xóa");
        btnClear  = UIUtil.secondaryBtn("↺  Xóa form");

        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2;
        form.add(UIUtil.actionBar(btnAdd, btnUpdate, btnDelete, btnClear), gc);
        add(form, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addRoom());
        btnUpdate.addActionListener(e -> updateRoom());
        btnDelete.addActionListener(e -> deleteRoom());
        btnClear.addActionListener(e -> clearForm());
    }

    public void refresh() {
        model.setRowCount(0);
        try {
            for (Room r : dao.findAll())
                model.addRow(new Object[]{r.getRoomId(), r.getRoomName(), r.getTotalSeats(), r.getSeatLayout()});
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow(); if (row < 0) return;
        selectedId = (int) model.getValueAt(row, 0);
        txtName.setText((String) model.getValueAt(row, 1));
        txtSeats.setText(String.valueOf(model.getValueAt(row, 2)));
        txtLayout.setText((String) model.getValueAt(row, 3));
    }

    private void addRoom() {
        Room r = readForm(); if (r == null) return;
        try { dao.insert(r); refresh(); clearForm(); JOptionPane.showMessageDialog(this, "Thêm phòng thành công!"); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void updateRoom() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Chọn phòng cần sửa."); return; }
        Room r = readForm(); if (r == null) return;
        r.setRoomId(selectedId);
        try { dao.update(r); refresh(); clearForm(); JOptionPane.showMessageDialog(this, "Cập nhật thành công!"); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void deleteRoom() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Chọn phòng cần xóa."); return; }
        if (JOptionPane.showConfirmDialog(this, "Xóa phòng này?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { dao.delete(selectedId); refresh(); clearForm(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private Room readForm() {
        String name   = txtName.getText().trim();
        String layout = txtLayout.getText().trim();
        if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập tên phòng."); return null; }
        if (!layout.matches("\\d+x\\d+")) { JOptionPane.showMessageDialog(this, "Layout phải dạng 8x10."); return null; }
        int seats;
        try { seats = Integer.parseInt(txtSeats.getText().trim()); }
        catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Tổng ghế phải là số."); return null; }
        return new Room(name, seats, layout);
    }

    private void clearForm() {
        txtName.setText(""); txtSeats.setText(""); txtLayout.setText("");
        selectedId = -1; table.clearSelection();
    }
}
