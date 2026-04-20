package ui;

import service.AuthService;
import util.UIUtil;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private CardLayout  cardLayout;
    private JPanel      cardPanel;

    private MoviePanel          moviePanel;
    private RoomPanel           roomPanel;
    private ShowTimePanel       showTimePanel;
    private SellTicketPanel     sellTicketPanel;
    private CustomerPanel       customerPanel;
    private ViewTicketPanel     viewTicketPanel;
    private ReportPanel         reportPanel;
    private UserManagementPanel userPanel;

    public MainFrame() {
        setTitle("🎬 Quản lý Rạp chiếu phim — " + AuthService.getCurrentUser());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 720);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // ── Sidebar ──────────────────────────────────────────────
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIUtil.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));

        JLabel logo = new JLabel("🎬  CINEMA", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        logo.setForeground(new Color(100, 180, 255));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setBorder(BorderFactory.createEmptyBorder(4, 0, 16, 0));
        sidebar.add(logo);

        sidebar.add(sidebarBtn("🎥  Quản lý phim",     "movie"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(sidebarBtn("📅  Lịch chiếu",        "showtime"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(sidebarBtn("🎫  Bán vé",             "sell"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(sidebarBtn("👥  Quản lý KH",         "customer"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(sidebarBtn("🏠  Quản lý phòng",      "room"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(sidebarBtn("🗂️  Vé đã đặt",          "viewticket"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(sidebarBtn("📊  Báo cáo",            "report"));

        if (AuthService.isAdmin()) {
            sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
            JSeparator sep = new JSeparator();
            sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            sep.setForeground(new Color(60, 65, 85));
            sidebar.add(sep);
            sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
            sidebar.add(sidebarBtn("⚙️  Tài khoản",      "user"));
        }

        sidebar.add(Box.createVerticalGlue());

        // Thông tin user
        JLabel userLbl = new JLabel("  👤 " + AuthService.getCurrentUser().getUsername()
                + "  [" + AuthService.getCurrentUser().getRole() + "]");
        userLbl.setForeground(new Color(160, 160, 180));
        userLbl.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(userLbl);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        JButton btnLogout = UIUtil.button("⏻  Đăng xuất", new Color(160, 50, 50));
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnLogout.addActionListener(e -> {
            AuthService.logout();
            dispose();
            new LoginFrame().setVisible(true);
        });
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);

        // ── Card panel ────────────────────────────────────────────
        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);
        cardPanel.setBackground(new Color(245, 246, 250));

        moviePanel      = new MoviePanel();
        showTimePanel   = new ShowTimePanel();
        sellTicketPanel = new SellTicketPanel();
        customerPanel   = new CustomerPanel();
        roomPanel       = new RoomPanel();
        viewTicketPanel = new ViewTicketPanel();
        reportPanel     = new ReportPanel();
        userPanel       = new UserManagementPanel();

        cardPanel.add(moviePanel,      "movie");
        cardPanel.add(showTimePanel,   "showtime");
        cardPanel.add(sellTicketPanel, "sell");
        cardPanel.add(customerPanel,   "customer");
        cardPanel.add(roomPanel,       "room");
        cardPanel.add(viewTicketPanel, "viewticket");
        cardPanel.add(reportPanel,     "report");
        cardPanel.add(userPanel,       "user");

        add(cardPanel, BorderLayout.CENTER);
        cardLayout.show(cardPanel, "sell");
    }

    private JButton sidebarBtn(String text, String card) {
        JButton btn = UIUtil.sidebarBtn(text);
        btn.addActionListener(e -> {
            cardLayout.show(cardPanel, card);
            switch (card) {
                case "movie"      -> moviePanel.refresh();
                case "showtime"   -> showTimePanel.refresh();
                case "sell"       -> sellTicketPanel.refresh();
                case "customer"   -> customerPanel.refresh();
                case "room"       -> roomPanel.refresh();
                case "viewticket" -> viewTicketPanel.refresh();
                case "user"       -> userPanel.refresh();
                default -> {}
            }
        });
        return btn;
    }
}
