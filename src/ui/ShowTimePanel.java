package ui;

import dao.MovieDAO;
import dao.RoomDAO;
import dao.ShowTimeDAO;
import model.Movie;
import model.Room;
import model.ShowTime;
import util.UIUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ShowTimePanel extends JPanel {

    private final ShowTimeDAO dao      = new ShowTimeDAO();
    private final MovieDAO    movieDAO = new MovieDAO();
    private final RoomDAO     roomDAO  = new RoomDAO();

    private JTable             table;
    private DefaultTableModel  model;
    private JComboBox<Movie>   cmbMovie;
    private JComboBox<Room>    cmbRoom;
    private JTextField         txtDate, txtTime;
    private JButton            btnAdd, btnDelete, btnClear;
    private int                selectedId = -1;

    public ShowTimePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setBackground(new Color(245, 246, 250));
        buildUI();
        refresh();
    }

    private void buildUI() {
        add(UIUtil.panelTitle("📅  Quản lý Lịch chiếu"), BorderLayout.NORTH);

        String[] cols = {"ID", "Phim", "Phòng", "Ngày chiếu", "Giờ chiếu"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UIUtil.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(3).setMaxWidth(120);
        table.getColumnModel().getColumn(4).setMaxWidth(100);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) selectedId = (int) model.getValueAt(row, 0);
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        add(scroll, BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(UIUtil.sectionBorder("Thêm suất chiếu"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        cmbMovie = new JComboBox<>();
        cmbRoom  = new JComboBox<>();
        txtDate  = new JTextField(10);
        txtTime  = new JTextField(8);
        txtDate.setToolTipText("Nhập ngày: dd/MM/yyyy");
        txtTime.setToolTipText("Nhập giờ: HH:mm");

        UIUtil.addFormRow(form, gc, 0, "Phim:",                      cmbMovie);
        UIUtil.addFormRow(form, gc, 1, "Phòng:",                     cmbRoom);
        UIUtil.addFormRow(form, gc, 2, "Ngày chiếu (dd/MM/yyyy):",   txtDate);
        UIUtil.addFormRow(form, gc, 3, "Giờ chiếu (HH:mm):",        txtTime);

        btnAdd    = UIUtil.successBtn("＋  Thêm suất");
        btnDelete = UIUtil.dangerBtn ("✕  Xóa suất");
        btnClear  = UIUtil.secondaryBtn("↺  Xóa form");

        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2;
        form.add(UIUtil.actionBar(btnAdd, btnDelete, btnClear), gc);
        add(form, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addShowTime());
        btnDelete.addActionListener(e -> deleteShowTime());
        btnClear.addActionListener(e -> clearForm());
    }

    public void refresh() {
        model.setRowCount(0);
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");
        try {
            for (ShowTime s : dao.findAll())
                model.addRow(new Object[]{
                    s.getShowId(), s.getMovieTitle(), s.getRoomName(),
                    s.getShowDate().format(dateFmt), s.getShowTime().format(timeFmt)
                });
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
        loadCombos();
    }

    private void loadCombos() {
        try {
            cmbMovie.removeAllItems();
            for (Movie m : movieDAO.findShowing()) cmbMovie.addItem(m);
            cmbRoom.removeAllItems();
            for (Room r : roomDAO.findAll()) cmbRoom.addItem(r);
        } catch (Exception ex) { /* ignore */ }
    }

    private void addShowTime() {
        try {
            Movie m = (Movie) cmbMovie.getSelectedItem();
            Room  r = (Room)  cmbRoom.getSelectedItem();
            if (m == null || r == null) { JOptionPane.showMessageDialog(this, "Chọn phim và phòng."); return; }
            LocalDate date = LocalDate.parse(txtDate.getText().trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            LocalTime time = LocalTime.parse(txtTime.getText().trim(), DateTimeFormatter.ofPattern("HH:mm"));
            dao.insert(new ShowTime(m.getMovieId(), r.getRoomId(), date, time));
            refresh(); clearForm();
            JOptionPane.showMessageDialog(this, "Thêm suất chiếu thành công!");
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Sai định dạng. Dùng dd/MM/yyyy và HH:mm", "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteShowTime() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Chọn suất chiếu cần xóa."); return; }
        if (JOptionPane.showConfirmDialog(this, "Xóa suất chiếu này?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { dao.delete(selectedId); refresh(); clearForm(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void clearForm() {
        txtDate.setText(""); txtTime.setText("");
        selectedId = -1; table.clearSelection();
    }
}
