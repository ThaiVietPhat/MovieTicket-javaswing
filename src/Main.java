import ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Nimbus: đẹp hơn Windows L&F, màu button hiển thị đúng
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // fallback Metal
        }

        // Font mặc định tiếng Việt
        UIManager.put("defaultFont", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
