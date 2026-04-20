package ui;

import service.ReportService;
import util.UIUtil;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ReportPanel extends JPanel {

    private final ReportService service = new ReportService();

    private JTextField txtDate, txtYear, txtMonth;
    private JTextArea  txtResult;

    public ReportPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setBackground(new Color(245, 246, 250));
        buildUI();
    }

    private void buildUI() {
        add(UIUtil.panelTitle("📊  Báo cáo Doanh thu"), BorderLayout.NORTH);

        JPanel controls = new JPanel(new GridLayout(2, 1, 8, 10));
        controls.setOpaque(false);

        // ── Theo ngày ─────────────────────────────────────────────
        JPanel byDay = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        byDay.setBackground(Color.WHITE);
        byDay.setBorder(UIUtil.sectionBorder("Doanh thu theo ngày"));
        JLabel lblDate = new JLabel("Ngày (dd/MM/yyyy):");
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDate = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), 12);
        JButton btnDay = UIUtil.primaryBtn("📈  Xem");
        byDay.add(lblDate); byDay.add(txtDate); byDay.add(btnDay);
        btnDay.addActionListener(e -> reportByDay());

        // ── Theo tháng ────────────────────────────────────────────
        JPanel byMonth = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        byMonth.setBackground(Color.WHITE);
        byMonth.setBorder(UIUtil.sectionBorder("Doanh thu theo tháng"));
        JLabel lblYear  = new JLabel("Năm:");  lblYear.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JLabel lblMonth = new JLabel("Tháng:"); lblMonth.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtYear  = new JTextField(String.valueOf(LocalDate.now().getYear()), 6);
        txtMonth = new JTextField(String.valueOf(LocalDate.now().getMonthValue()), 4);
        JButton btnMonth = UIUtil.primaryBtn("📈  Xem");
        byMonth.add(lblYear); byMonth.add(txtYear);
        byMonth.add(lblMonth); byMonth.add(txtMonth);
        byMonth.add(btnMonth);
        btnMonth.addActionListener(e -> reportByMonth());

        controls.add(byDay);
        controls.add(byMonth);
        add(controls, BorderLayout.CENTER);

        // ── Kết quả ───────────────────────────────────────────────
        txtResult = new JTextArea(7, 42);
        txtResult.setEditable(false);
        txtResult.setFont(new Font("Consolas", Font.PLAIN, 14));
        txtResult.setBackground(new Color(30, 30, 45));
        txtResult.setForeground(new Color(100, 220, 130));
        txtResult.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane sp = new JScrollPane(txtResult);
        sp.setBorder(UIUtil.sectionBorder("Kết quả"));
        add(sp, BorderLayout.SOUTH);
    }

    private void reportByDay() {
        try {
            LocalDate date = LocalDate.parse(txtDate.getText().trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            BigDecimal rev = service.revenueByDate(date);
            txtResult.setText(
                "══════════════════════════════════\n" +
                "  Doanh thu ngày " + date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "\n" +
                "══════════════════════════════════\n" +
                "  Tổng doanh thu: " + String.format("%,.0f đ", rev) + "\n" +
                "══════════════════════════════════\n"
            );
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Sai định dạng ngày. Dùng dd/MM/yyyy", "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reportByMonth() {
        try {
            int year  = Integer.parseInt(txtYear.getText().trim());
            int month = Integer.parseInt(txtMonth.getText().trim());
            if (month < 1 || month > 12) { JOptionPane.showMessageDialog(this, "Tháng từ 1–12."); return; }
            BigDecimal rev = service.revenueByMonth(year, month);
            txtResult.setText(
                "══════════════════════════════════\n" +
                "  Doanh thu tháng " + month + "/" + year + "\n" +
                "══════════════════════════════════\n" +
                "  Tổng doanh thu: " + String.format("%,.0f đ", rev) + "\n" +
                "══════════════════════════════════\n"
            );
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Năm và tháng phải là số.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
