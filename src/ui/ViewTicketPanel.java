package ui;

import dao.TicketDAO;
import model.Ticket;
import service.TicketService;
import util.UIUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ViewTicketPanel extends JPanel {

    private final TicketDAO     ticketDAO     = new TicketDAO();
    private final TicketService ticketService = new TicketService();

    private JTable            table;
    private DefaultTableModel model;
    private JTextField        txtSearch;
    private JButton           btnSearch, btnShowAll, btnCancel;

    public ViewTicketPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setBackground(new Color(245, 246, 250));
        buildUI();
        refresh();
    }

    private void buildUI() {
        JPanel north = new JPanel(new BorderLayout(0, 6));
        north.setOpaque(false);
        north.add(UIUtil.panelTitle("🗂️  Vé đã đặt"), BorderLayout.NORTH);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        searchBar.setOpaque(false);
        JLabel lbl = new JLabel("Tìm theo tên KH / tên phim:");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch  = new JTextField(22);
        btnSearch  = UIUtil.primaryBtn("🔍  Tìm");
        btnShowAll = UIUtil.secondaryBtn("Tất cả");
        searchBar.add(lbl); searchBar.add(txtSearch); searchBar.add(btnSearch); searchBar.add(btnShowAll);
        north.add(searchBar, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        String[] cols = {"ID", "Phim", "Suất chiếu", "Khách hàng", "Ghế", "Giá", "Trạng thái", "Đặt lúc"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UIUtil.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(4).setMaxWidth(65);
        table.getColumnModel().getColumn(5).setMaxWidth(100);
        table.getColumnModel().getColumn(6).setMaxWidth(100);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        south.setOpaque(false);
        btnCancel = UIUtil.dangerBtn("❌  Hủy vé đã chọn");
        south.add(btnCancel);
        add(south, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> search());
        txtSearch.addActionListener(e -> search());
        btnShowAll.addActionListener(e -> refresh());
        btnCancel.addActionListener(e -> cancelTicket());
    }

    public void refresh() {
        model.setRowCount(0);
        try {
            for (Ticket t : ticketDAO.findAll()) addRow(t);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void search() {
        String kw = txtSearch.getText().trim().toLowerCase();
        if (kw.isEmpty()) { refresh(); return; }
        model.setRowCount(0);
        try {
            for (Ticket t : ticketDAO.findAll()) {
                String movie = t.getMovieTitle()   != null ? t.getMovieTitle().toLowerCase()   : "";
                String cust  = t.getCustomerName() != null ? t.getCustomerName().toLowerCase() : "";
                if (movie.contains(kw) || cust.contains(kw)) addRow(t);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addRow(Ticket t) {
        model.addRow(new Object[]{
            t.getTicketId(),
            t.getMovieTitle(),
            t.getShowDateTimeStr(),
            t.getCustomerName(),
            t.getSeatNumber(),
            String.format("%,.0f đ", t.getPrice()),
            t.getStatus(),
            t.getBookedAt() != null ? t.getBookedAt().toString().substring(0, 16) : ""
        });
    }

    private void cancelTicket() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Chọn vé cần hủy."); return; }
        if ("cancelled".equals(model.getValueAt(row, 6))) { JOptionPane.showMessageDialog(this, "Vé này đã bị hủy rồi."); return; }
        int ticketId = (int) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Hủy vé #" + ticketId + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            ticketService.cancelTicket(ticketId);
            refresh();
            JOptionPane.showMessageDialog(this, "Đã hủy vé #" + ticketId);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
