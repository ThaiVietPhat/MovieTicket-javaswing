package util;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Factory cho các component Swing — đảm bảo màu sắc hiển thị đúng
 * trên mọi Look & Feel (Nimbus, Windows, Metal).
 */
public class UIUtil {

    // ── Màu chủ đạo ──────────────────────────────────────────────
    public static final Color PRIMARY   = new Color(52, 120, 200);
    public static final Color SUCCESS   = new Color(46, 139, 87);
    public static final Color DANGER    = new Color(192, 57, 43);
    public static final Color WARNING   = new Color(211, 84, 0);
    public static final Color SECONDARY = new Color(108, 117, 125);
    public static final Color DARK      = new Color(30, 30, 45);
    public static final Color SIDEBAR   = new Color(25, 28, 40);
    public static final Color SIDEBAR_BTN = new Color(45, 50, 68);
    public static final Color SIDEBAR_HOVER = new Color(52, 120, 200);

    // ── Button factory ────────────────────────────────────────────
    public static JButton button(String text, Color bg) {
        JButton btn = new JButton(text);
        styleButton(btn, bg, Color.WHITE);
        return btn;
    }

    public static JButton primaryBtn(String text)   { return button(text, PRIMARY); }
    public static JButton successBtn(String text)   { return button(text, SUCCESS); }
    public static JButton dangerBtn(String text)    { return button(text, DANGER); }
    public static JButton secondaryBtn(String text) { return button(text, SECONDARY); }

    public static void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
    }

    // ── Sidebar button ────────────────────────────────────────────
    public static JButton sidebarBtn(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(SIDEBAR_BTN);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 8));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(SIDEBAR_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(SIDEBAR_BTN);
            }
        });
        return btn;
    }

    // ── Label tiêu đề panel ───────────────────────────────────────
    public static JLabel panelTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        return lbl;
    }

    // ── Thanh button hành động (Thêm/Sửa/Xóa) ────────────────────
    public static JPanel actionBar(JButton... buttons) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setOpaque(false);
        for (JButton b : buttons) bar.add(b);
        return bar;
    }

    // ── Form row helper ───────────────────────────────────────────
    public static void addFormRow(JPanel panel, GridBagConstraints gc,
                                   int row, String label, JComponent field) {
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 1;
        gc.weightx = 0; gc.anchor = GridBagConstraints.WEST;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(lbl, gc);
        gc.gridx = 1; gc.weightx = 1;
        panel.add(field, gc);
    }

    // ── JTable mặc định ──────────────────────────────────────────
    public static void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(52, 73, 94));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(52, 120, 200, 80));
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
    }

    // ── Titled section border ─────────────────────────────────────
    public static Border sectionBorder(String title) {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            title,
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 12),
            new Color(60, 60, 60)
        );
    }
}
