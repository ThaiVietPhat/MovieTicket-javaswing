package ui;

import dao.MovieDAO;
import dao.ShowTimeDAO;
import dao.RoomDAO;
import model.*;
import service.TicketService;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Luồng bán vé 4 bước:
 *   Bước 1 — Chọn phim + suất chiếu
 *   Bước 2 — Sơ đồ ghế
 *   Bước 3 — Nhập thông tin khách hàng
 *   Bước 4 — Xác nhận + in vé
 */
public class SellTicketPanel extends JPanel {

    private final MovieDAO     movieDAO  = new MovieDAO();
    private final ShowTimeDAO  showDAO   = new ShowTimeDAO();
    private final RoomDAO      roomDAO   = new RoomDAO();
    private final TicketService service  = new TicketService();

    // State qua các bước
    private ShowTime selectedShow;
    private String   selectedSeat;
    private Room     selectedRoom;

    // CardLayout cho 4 bước
    private CardLayout stepLayout;
    private JPanel     stepPanel;

    // Bước 1
    private JComboBox<Movie>    cmbMovie;
    private JComboBox<ShowTime> cmbShow;

    // Bước 2
    private JPanel   seatMapPanel;
    private JLabel   lblSeatInfo;

    // Bước 3
    private JTextField txtName, txtPhone, txtEmail, txtPrice;

    // Bước 4
    private JTextArea txtConfirm;

    public SellTicketPanel() {
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        // ── Header ───────────────────────────────────────────────
        JLabel header = new JLabel("🎫  Bán vé", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setBorder(BorderFactory.createEmptyBorder(10, 0, 6, 0));
        add(header, BorderLayout.NORTH);

        // ── Steps ────────────────────────────────────────────────
        stepLayout = new CardLayout();
        stepPanel  = new JPanel(stepLayout);
        stepPanel.add(buildStep1(), "step1");
        stepPanel.add(buildStep2(), "step2");
        stepPanel.add(buildStep3(), "step3");
        stepPanel.add(buildStep4(), "step4");
        add(stepPanel, BorderLayout.CENTER);
    }

    // ════════════════════════════════════════════════════════════
    //  BƯỚC 1 — Chọn phim & suất chiếu
    // ════════════════════════════════════════════════════════════
    private JPanel buildStep1() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Bước 1 — Chọn phim & suất chiếu"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(10, 12, 10, 12);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        cmbMovie = new JComboBox<>();
        cmbShow  = new JComboBox<>();

        cmbMovie.addActionListener(e -> loadShowTimes());

        gc.gridx=0; gc.gridy=0; gc.weightx=0; p.add(new JLabel("Phim đang chiếu:"), gc);
        gc.gridx=1; gc.weightx=1; p.add(cmbMovie, gc);
        gc.gridx=0; gc.gridy=1; gc.weightx=0; p.add(new JLabel("Suất chiếu:"), gc);
        gc.gridx=1; gc.weightx=1; p.add(cmbShow, gc);

        JButton btnNext = nextBtn("Tiếp theo →");
        gc.gridx=1; gc.gridy=2; gc.anchor=GridBagConstraints.EAST;
        p.add(btnNext, gc);

        btnNext.addActionListener(e -> {
            selectedShow = (ShowTime) cmbShow.getSelectedItem();
            if (selectedShow == null) { JOptionPane.showMessageDialog(this, "Chọn suất chiếu."); return; }
            try {
                selectedRoom = roomDAO.findById(selectedShow.getRoomId());
                buildSeatMap();
                stepLayout.show(stepPanel, "step2");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
        return p;
    }

    // ════════════════════════════════════════════════════════════
    //  BƯỚC 2 — Sơ đồ ghế
    // ════════════════════════════════════════════════════════════
    private JPanel buildStep2() {
        JPanel wrapper = new JPanel(new BorderLayout(8, 8));
        wrapper.setBorder(BorderFactory.createTitledBorder("Bước 2 — Chọn ghế"));

        lblSeatInfo = new JLabel("Ghế đã chọn: —", SwingConstants.CENTER);
        lblSeatInfo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        wrapper.add(lblSeatInfo, BorderLayout.NORTH);

        seatMapPanel = new JPanel();
        JScrollPane sp = new JScrollPane(seatMapPanel);
        wrapper.add(sp, BorderLayout.CENTER);

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        legend.add(legendDot(new Color(60,179,113), "Trống"));
        legend.add(legendDot(new Color(220,80,80),  "Đã đặt"));
        legend.add(legendDot(new Color(70,130,180), "Đang chọn"));
        wrapper.add(legend, BorderLayout.SOUTH);

        // Nav buttons
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        nav.add(backBtn("← Quay lại", "step1"));
        JButton btnNext = nextBtn("Tiếp theo →");
        btnNext.addActionListener(e -> {
            if (selectedSeat == null) { JOptionPane.showMessageDialog(this, "Chọn 1 ghế."); return; }
            stepLayout.show(stepPanel, "step3");
        });
        nav.add(btnNext);
        wrapper.add(nav, BorderLayout.SOUTH);

        JPanel outer = new JPanel(new BorderLayout());
        outer.add(wrapper, BorderLayout.CENTER);
        outer.add(nav, BorderLayout.SOUTH);
        return outer;
    }

    private void buildSeatMap() {
        seatMapPanel.removeAll();
        selectedSeat = null;
        lblSeatInfo.setText("Ghế đã chọn: —");

        if (selectedRoom == null) return;
        int rows = selectedRoom.getRows();
        int cols = selectedRoom.getCols();
        seatMapPanel.setLayout(new GridLayout(rows + 1, cols + 1, 4, 4));

        List<String> booked;
        try { booked = showDAO.findBookedSeats(selectedShow.getShowId()); }
        catch (Exception e) { booked = List.of(); }
        final List<String> bookedSeats = booked;

        // Header cột
        seatMapPanel.add(new JLabel(""));
        for (int c = 1; c <= cols; c++) {
            JLabel lbl = new JLabel(String.valueOf(c), SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            seatMapPanel.add(lbl);
        }

        for (int r = 0; r < rows; r++) {
            char rowChar = (char) ('A' + r);
            JLabel rowLbl = new JLabel(String.valueOf(rowChar), SwingConstants.CENTER);
            rowLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            seatMapPanel.add(rowLbl);

            for (int c = 1; c <= cols; c++) {
                String seatCode = rowChar + String.valueOf(c);
                JButton btn = new JButton(seatCode);
                btn.setPreferredSize(new Dimension(48, 32));
                btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                btn.setFocusPainted(false);

                if (bookedSeats.contains(seatCode)) {
                    btn.setBackground(new Color(220, 80, 80));
                    btn.setForeground(Color.WHITE);
                    btn.setEnabled(false);
                } else {
                    btn.setBackground(new Color(60, 179, 113));
                    btn.setForeground(Color.WHITE);
                    btn.addActionListener(e -> selectSeat(seatCode, btn));
                }
                seatMapPanel.add(btn);
            }
        }
        seatMapPanel.revalidate();
        seatMapPanel.repaint();
    }

    private void selectSeat(String seatCode, JButton clicked) {
        // Reset màu tất cả ghế trống
        for (Component comp : seatMapPanel.getComponents()) {
            if (comp instanceof JButton b && b.isEnabled()) {
                b.setBackground(new Color(60, 179, 113));
            }
        }
        clicked.setBackground(new Color(70, 130, 180));
        selectedSeat = seatCode;
        lblSeatInfo.setText("Ghế đã chọn: " + seatCode);
    }

    // ════════════════════════════════════════════════════════════
    //  BƯỚC 3 — Thông tin khách hàng
    // ════════════════════════════════════════════════════════════
    private JPanel buildStep3() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createTitledBorder("Bước 3 — Thông tin khách hàng"));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 12, 8, 12);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        txtPhone = new JTextField(14);
        txtName  = new JTextField(18);
        txtEmail = new JTextField(18);
        txtPrice = new JTextField("85000", 10);

        // Tìm KH theo SĐT
        JButton btnFind = new JButton("Tìm KH");
        btnFind.setBackground(new Color(70,130,180)); btnFind.setForeground(Color.WHITE); btnFind.setFocusPainted(false);
        btnFind.addActionListener(e -> findCustomerByPhone());

        gc.gridx=0; gc.gridy=0; gc.weightx=0; form.add(new JLabel("Số điện thoại:"), gc);
        gc.gridx=1; gc.weightx=1; form.add(txtPhone, gc);
        gc.gridx=2; gc.weightx=0; form.add(btnFind, gc);

        gc.gridx=0; gc.gridy=1; gc.gridwidth=1; gc.weightx=0; form.add(new JLabel("Họ tên:"), gc);
        gc.gridx=1; gc.gridwidth=2; gc.weightx=1; form.add(txtName, gc);

        gc.gridx=0; gc.gridy=2; gc.gridwidth=1; gc.weightx=0; form.add(new JLabel("Email:"), gc);
        gc.gridx=1; gc.gridwidth=2; gc.weightx=1; form.add(txtEmail, gc);

        gc.gridx=0; gc.gridy=3; gc.gridwidth=1; gc.weightx=0; form.add(new JLabel("Giá vé (đ):"), gc);
        gc.gridx=1; gc.gridwidth=2; gc.weightx=1; form.add(txtPrice, gc);

        p.add(form, BorderLayout.CENTER);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        nav.add(backBtn("← Quay lại", "step2"));
        JButton btnNext = nextBtn("Xác nhận →");
        btnNext.addActionListener(e -> goToConfirm());
        nav.add(btnNext);
        p.add(nav, BorderLayout.SOUTH);
        return p;
    }

    private void findCustomerByPhone() {
        String phone = txtPhone.getText().trim();
        if (phone.isEmpty()) return;
        try {
            dao.CustomerDAO cdao = new dao.CustomerDAO();
            Customer c = cdao.findByPhone(phone);
            if (c != null) {
                txtName.setText(c.getFullName());
                txtEmail.setText(c.getEmail() != null ? c.getEmail() : "");
                JOptionPane.showMessageDialog(this, "Tìm thấy: " + c.getFullName());
            } else {
                JOptionPane.showMessageDialog(this, "Khách hàng mới — nhập thông tin bên dưới.");
                txtName.setText(""); txtEmail.setText("");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ════════════════════════════════════════════════════════════
    //  BƯỚC 4 — Xác nhận + in vé
    // ════════════════════════════════════════════════════════════
    private JPanel buildStep4() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createTitledBorder("Bước 4 — Xác nhận & In vé"));

        txtConfirm = new JTextArea();
        txtConfirm.setEditable(false);
        txtConfirm.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtConfirm.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        p.add(new JScrollPane(txtConfirm), BorderLayout.CENTER);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        nav.add(backBtn("← Quay lại", "step3"));

        JButton btnBook = new JButton("✔  Xác nhận đặt vé");
        btnBook.setBackground(new Color(46,139,87)); btnBook.setForeground(Color.WHITE);
        btnBook.setFont(new Font("Segoe UI", Font.BOLD, 13)); btnBook.setFocusPainted(false);
        btnBook.addActionListener(e -> confirmBooking());

        JButton btnReset = new JButton("Đặt vé mới");
        btnReset.setFocusPainted(false);
        btnReset.addActionListener(e -> resetFlow());

        nav.add(btnBook); nav.add(btnReset);
        p.add(nav, BorderLayout.SOUTH);
        return p;
    }

    private void goToConfirm() {
        String phone = txtPhone.getText().trim();
        String name  = txtName.getText().trim();
        if (phone.isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập số điện thoại."); return; }
        if (name.isEmpty())  { JOptionPane.showMessageDialog(this, "Nhập họ tên."); return; }
        BigDecimal price;
        try { price = new BigDecimal(txtPrice.getText().trim()); }
        catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Giá vé không hợp lệ."); return; }

        txtConfirm.setText(
            "══════════════════════════════════\n" +
            "           PHIẾU ĐẶT VÉ\n" +
            "══════════════════════════════════\n" +
            "Phim      : " + (selectedShow.getMovieTitle() != null ? selectedShow.getMovieTitle() : "N/A") + "\n" +
            "Suất chiếu: " + selectedShow + "\n" +
            "Phòng     : " + (selectedRoom != null ? selectedRoom.getRoomName() : "N/A") + "\n" +
            "Ghế       : " + selectedSeat + "\n" +
            "──────────────────────────────────\n" +
            "Khách hàng: " + name + "\n" +
            "SĐT       : " + phone + "\n" +
            "──────────────────────────────────\n" +
            "Giá vé    : " + String.format("%,.0f đ", price) + "\n" +
            "══════════════════════════════════\n"
        );
        stepLayout.show(stepPanel, "step4");
    }

    private void confirmBooking() {
        String phone = txtPhone.getText().trim();
        String name  = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        BigDecimal price;
        try { price = new BigDecimal(txtPrice.getText().trim()); }
        catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Giá vé không hợp lệ."); return; }

        Customer customer = new Customer(name, phone, email.isEmpty() ? null : email);
        try {
            int ticketId = service.bookTicket(selectedShow.getShowId(), selectedSeat, customer, price);
            txtConfirm.append("\n✔ Đặt vé thành công! Mã vé: #" + ticketId);
            JOptionPane.showMessageDialog(this,
                "Đặt vé thành công!\nMã vé: #" + ticketId + "\nGhế: " + selectedSeat,
                "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Ghế đã đặt", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetFlow() {
        selectedShow = null; selectedSeat = null; selectedRoom = null;
        txtName.setText(""); txtPhone.setText(""); txtEmail.setText(""); txtPrice.setText("85000");
        stepLayout.show(stepPanel, "step1");
        loadMovies();
    }

    public void refresh() { loadMovies(); }

    private void loadMovies() {
        cmbMovie.removeAllItems();
        try {
            for (Movie m : movieDAO.findShowing()) cmbMovie.addItem(m);
        } catch (Exception ex) { /* ignore */ }
    }

    private void loadShowTimes() {
        cmbShow.removeAllItems();
        Movie m = (Movie) cmbMovie.getSelectedItem();
        if (m == null) return;
        try {
            for (ShowTime s : showDAO.findByMovie(m.getMovieId())) cmbShow.addItem(s);
        } catch (Exception ex) { /* ignore */ }
    }

    // ── Helpers ───────────────────────────────────────────────────
    private JButton nextBtn(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(70,130,180)); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13)); b.setFocusPainted(false);
        return b;
    }

    private JButton backBtn(String text, String card) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.addActionListener(e -> stepLayout.show(stepPanel, card));
        return b;
    }

    private JPanel legendDot(Color color, String label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        JLabel dot = new JLabel("  ");
        dot.setOpaque(true); dot.setBackground(color);
        p.add(dot); p.add(new JLabel(label));
        return p;
    }
}
