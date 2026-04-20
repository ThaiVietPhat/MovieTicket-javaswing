package dao;

import model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("userId"),
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("role")
        );
    }

    // ── LOGIN ─────────────────────────────────────────────────────
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM [User] WHERE username = ? AND password = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ── SELECT ALL ────────────────────────────────────────────────
    public List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM [User] ORDER BY username";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ── SELECT by ID ──────────────────────────────────────────────
    public User findById(int userId) throws SQLException {
        String sql = "SELECT * FROM [User] WHERE userId = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ── Kiểm tra username đã tồn tại chưa ────────────────────────
    public boolean existsUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM [User] WHERE username = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ── INSERT ────────────────────────────────────────────────────
    public boolean insert(User u) throws SQLException {
        String sql = "INSERT INTO [User] (username, password, role) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getRole());
            return ps.executeUpdate() > 0;
        }
    }

    // ── UPDATE (đổi role hoặc password) ──────────────────────────
    public boolean update(User u) throws SQLException {
        String sql = "UPDATE [User] SET password=?, role=? WHERE userId=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, u.getPassword());
            ps.setString(2, u.getRole());
            ps.setInt   (3, u.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ────────────────────────────────────────────────────
    public boolean delete(int userId) throws SQLException {
        String sql = "DELETE FROM [User] WHERE userId = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Đổi mật khẩu ─────────────────────────────────────────────
    public boolean changePassword(int userId, String oldPassword, String newPassword) throws SQLException {
        String sql = "UPDATE [User] SET password=? WHERE userId=? AND password=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt   (2, userId);
            ps.setString(3, oldPassword);
            return ps.executeUpdate() > 0;
        }
    }
}
