package service;

import dao.UserDAO;
import model.User;

import java.sql.SQLException;

/**
 * Quản lý phiên đăng nhập.
 * Giữ user hiện tại trong bộ nhớ suốt vòng đời ứng dụng.
 */
public class AuthService {

    private static User currentUser = null;
    private static final UserDAO userDAO = new UserDAO();

    /** Đăng nhập — trả về User nếu thành công, null nếu sai */
    public static User login(String username, String password) throws SQLException {
        User user = userDAO.login(username, password);
        if (user != null) currentUser = user;
        return user;
    }

    /** Lấy user đang đăng nhập */
    public static User getCurrentUser() { return currentUser; }

    /** Kiểm tra đã đăng nhập chưa */
    public static boolean isLoggedIn() { return currentUser != null; }

    /** Kiểm tra quyền admin */
    public static boolean isAdmin() { return currentUser != null && currentUser.isAdmin(); }

    /** Đăng xuất */
    public static void logout() { currentUser = null; }
}
