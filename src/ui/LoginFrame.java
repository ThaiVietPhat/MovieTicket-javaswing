package ui;

import model.User;
import service.AuthService;
import util.UIUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {

    private JTextField     txtUsername;
    private JPasswordField txtPassword;
    private JButton        btnLogin;
    private JLabel         lblError;

    public LoginFrame() {
        setTitle("Đăng nhập — Rạp chiếu phim");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 280);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIUtil.DARK);

        // ── Header ───────────────────────────────────────────────
        JLabel title = new JLabel("🎬  TICKET MOVIE SWING", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(100, 180, 255));
        title.setBorder(BorderFactory.createEmptyBorder(24, 0, 12, 0));
        root.add(title, BorderLayout.NORTH);

        // ── Form ─────────────────────────────────────────────────
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(0, 44, 0, 44));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 4, 7, 4);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        txtUsername = new JTextField(16);
        txtPassword = new JPasswordField(16);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        form.add(fieldLabel("Tài khoản:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        form.add(txtUsername, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        form.add(fieldLabel("Mật khẩu:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        form.add(txtPassword, gc);

        btnLogin = UIUtil.button("Đăng nhập", UIUtil.PRIMARY);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2;
        form.add(btnLogin, gc);

        lblError = new JLabel("", SwingConstants.CENTER);
        lblError.setForeground(new Color(255, 100, 100));
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gc.gridy = 3;
        form.add(lblError, gc);

        root.add(form, BorderLayout.CENTER);
        setContentPane(root);

        // ── Events ───────────────────────────────────────────────
        ActionListener doLogin = e -> performLogin();
        btnLogin.addActionListener(doLogin);
        txtPassword.addActionListener(doLogin);
        txtUsername.addActionListener(e -> txtPassword.requestFocus());
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.LIGHT_GRAY);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return lbl;
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Vui lòng nhập đầy đủ thông tin."); return;
        }
        try {
            User user = AuthService.login(username, password);
            if (user != null) {
                dispose();
                new MainFrame().setVisible(true);
            } else {
                lblError.setText("Sai tài khoản hoặc mật khẩu.");
                txtPassword.setText("");
            }
        } catch (Exception ex) {
            lblError.setText("Lỗi kết nối DB.");
        }
    }
}
