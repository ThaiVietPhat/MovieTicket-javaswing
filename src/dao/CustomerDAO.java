package dao;

import model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
            rs.getInt("customerId"),
            rs.getString("fullName"),
            rs.getString("phone"),
            rs.getString("email")
        );
    }

    // ── SELECT ALL ────────────────────────────────────────────────
    public List<Customer> findAll() throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM Customer ORDER BY fullName";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ── SELECT by ID ──────────────────────────────────────────────
    public Customer findById(int customerId) throws SQLException {
        String sql = "SELECT * FROM Customer WHERE customerId = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ── SELECT by SĐT (dùng trong luồng bán vé) ──────────────────
    public Customer findByPhone(String phone) throws SQLException {
        String sql = "SELECT * FROM Customer WHERE phone = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ── SEARCH theo tên hoặc SĐT ──────────────────────────────────
    public List<Customer> search(String keyword) throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM Customer WHERE fullName LIKE ? OR phone LIKE ? ORDER BY fullName";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── INSERT — trả về ID vừa tạo ───────────────────────────────
    public int insert(Customer c) throws SQLException {
        String sql = "INSERT INTO Customer (fullName, phone, email) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getPhone());
            ps.setString(3, c.getEmail());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    // ── UPDATE ────────────────────────────────────────────────────
    public boolean update(Customer c) throws SQLException {
        String sql = "UPDATE Customer SET fullName=?, phone=?, email=? WHERE customerId=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getPhone());
            ps.setString(3, c.getEmail());
            ps.setInt   (4, c.getCustomerId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ────────────────────────────────────────────────────
    public boolean delete(int customerId) throws SQLException {
        String sql = "DELETE FROM Customer WHERE customerId = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            return ps.executeUpdate() > 0;
        }
    }
}
