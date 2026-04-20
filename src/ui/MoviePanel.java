package ui;

import dao.MovieDAO;
import model.Movie;
import util.UIUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MoviePanel extends JPanel {

    private final MovieDAO dao = new MovieDAO();

    private JTable            table;
    private DefaultTableModel model;
    private JTextField        txtTitle, txtGenre, txtDuration;
    private JComboBox<String> cmbStatus;
    private JButton           btnAdd, btnUpdate, btnDelete, btnClear;
    private int               selectedId = -1;

    public MoviePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setBackground(new Color(245, 246, 250));
        buildUI();
        refresh();
    }

    private void buildUI() {
        add(UIUtil.panelTitle("🎥  Quản lý Phim"), BorderLayout.NORTH);

        // ── Bảng ─────────────────────────────────────────────────
        String[] cols = {"ID", "Tên phim", "Thể loại", "Thời lượng (phút)", "Trạng thái"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UIUtil.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(3).setMaxWidth(150);
        table.getColumnModel().getColumn(4).setMaxWidth(110);
        table.getSelectionModel().addListSelectionListener(e -> fillForm());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        add(scroll, BorderLayout.CENTER);

        // ── Form ─────────────────────────────────────────────────
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(UIUtil.sectionBorder("Thông tin phim"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        txtTitle    = new JTextField(22);
        txtGenre    = new JTextField(14);
        txtDuration = new JTextField(8);
        cmbStatus   = new JComboBox<>(new String[]{"showing", "ended"});

        UIUtil.addFormRow(form, gc, 0, "Tên phim:",        txtTitle);
        UIUtil.addFormRow(form, gc, 1, "Thể loại:",         txtGenre);
        UIUtil.addFormRow(form, gc, 2, "Thời lượng (ph):", txtDuration);
        UIUtil.addFormRow(form, gc, 3, "Trạng thái:",       cmbStatus);

        btnAdd    = UIUtil.successBtn("＋  Thêm");
        btnUpdate = UIUtil.primaryBtn("✎  Sửa");
        btnDelete = UIUtil.dangerBtn ("✕  Xóa");
        btnClear  = UIUtil.secondaryBtn("↺  Xóa form");

        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2;
        form.add(UIUtil.actionBar(btnAdd, btnUpdate, btnDelete, btnClear), gc);

        add(form, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addMovie());
        btnUpdate.addActionListener(e -> updateMovie());
        btnDelete.addActionListener(e -> deleteMovie());
        btnClear.addActionListener(e -> clearForm());
    }

    public void refresh() {
        model.setRowCount(0);
        try {
            for (Movie m : dao.findAll())
                model.addRow(new Object[]{m.getMovieId(), m.getTitle(), m.getGenre(), m.getDuration(), m.getStatus()});
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow(); if (row < 0) return;
        selectedId = (int) model.getValueAt(row, 0);
        txtTitle.setText((String) model.getValueAt(row, 1));
        txtGenre.setText((String) model.getValueAt(row, 2));
        txtDuration.setText(String.valueOf(model.getValueAt(row, 3)));
        cmbStatus.setSelectedItem(model.getValueAt(row, 4));
    }

    private void addMovie() {
        Movie m = readForm(); if (m == null) return;
        try { dao.insert(m); refresh(); clearForm(); JOptionPane.showMessageDialog(this, "Thêm phim thành công!"); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void updateMovie() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Chọn phim cần sửa."); return; }
        Movie m = readForm(); if (m == null) return;
        m.setMovieId(selectedId);
        try { dao.update(m); refresh(); clearForm(); JOptionPane.showMessageDialog(this, "Cập nhật thành công!"); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void deleteMovie() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Chọn phim cần xóa."); return; }
        if (JOptionPane.showConfirmDialog(this, "Xóa phim này?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { dao.delete(selectedId); refresh(); clearForm(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private Movie readForm() {
        String title = txtTitle.getText().trim();
        if (title.isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập tên phim."); return null; }
        int dur;
        try { dur = Integer.parseInt(txtDuration.getText().trim()); }
        catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Thời lượng phải là số."); return null; }
        return new Movie(title, txtGenre.getText().trim(), dur, (String) cmbStatus.getSelectedItem());
    }

    private void clearForm() {
        txtTitle.setText(""); txtGenre.setText(""); txtDuration.setText("");
        cmbStatus.setSelectedIndex(0);
        selectedId = -1; table.clearSelection();
    }
}
