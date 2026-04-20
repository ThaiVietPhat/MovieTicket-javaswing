package dao;

import model.Ticket;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TicketDAO {

    private Ticket mapRow(ResultSet rs) throws SQLException {
        Ticket t = new Ticket(
            rs.getInt("ticketId"),
            rs.getInt("showId"),
            rs.getInt("customerId"),
            rs.getString("seatNumber"),
            rs.getBigDecimal("price"),
            rs.getString("status"),
            rs.getTimestamp("bookedAt") != null
                ? rs.getTimestamp("bookedAt").toLocalDateTime() : null
        );
        try { t.setMovieTitle   (rs.getString("movieTitle"));    } catch (SQLException ignored) {}
        try { t.setCustomerName (rs.getString("customerName"));  } catch (SQLException ignored) {}
        try { t.setShowDateTimeStr(rs.getString("showDateTime")); } catch (SQLException ignored) {}
        return t;
    }

    // ── SELECT ALL (kèm thông tin hiển thị) ──────────────────────
    public List<Ticket> findAll() throws SQLException {
        List<Ticket> list = new ArrayList<>();
        String sql = """
            SELECT t.*,
                   m.title AS movieTitle,
                   c.fullName AS customerName,
                   CONVERT(VARCHAR, s.showDate, 103) + ' ' + CONVERT(VARCHAR, s.showTime, 108) AS showDateTime
            FROM Ticket t
            JOIN ShowTime s  ON t.showId     = s.showId
            JOIN Movie    m  ON s.movieId    = m.movieId
            JOIN Customer c  ON t.customerId = c.customerId
            ORDER BY t.bookedAt DESC
            """;
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ── SELECT by khách hàng ──────────────────────────────────────
    public List<Ticket> findByCustomer(int customerId) throws SQLException {
        List<Ticket> list = new ArrayList<>();
        String sql = """
            SELECT t.*,
                   m.title AS movieTitle,
                   c.fullName AS customerName,
                   CONVERT(VARCHAR, s.showDate, 103) + ' ' + CONVERT(VARCHAR, s.showTime, 108) AS showDateTime
            FROM Ticket t
            JOIN ShowTime s  ON t.showId     = s.showId
            JOIN Movie    m  ON s.movieId    = m.movieId
            JOIN Customer c  ON t.customerId = c.customerId
            WHERE t.customerId = ?
            ORDER BY t.bookedAt DESC
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── SELECT by suất chiếu ──────────────────────────────────────
    public List<Ticket> findByShow(int showId) throws SQLException {
        List<Ticket> list = new ArrayList<>();
        String sql = """
            SELECT t.*,
                   m.title AS movieTitle,
                   c.fullName AS customerName,
                   CONVERT(VARCHAR, s.showDate, 103) + ' ' + CONVERT(VARCHAR, s.showTime, 108) AS showDateTime
            FROM Ticket t
            JOIN ShowTime s  ON t.showId     = s.showId
            JOIN Movie    m  ON s.movieId    = m.movieId
            JOIN Customer c  ON t.customerId = c.customerId
            WHERE t.showId = ?
            ORDER BY t.seatNumber
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, showId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── SELECT by ID ──────────────────────────────────────────────
    public Ticket findById(int ticketId) throws SQLException {
        String sql = """
            SELECT t.*,
                   m.title AS movieTitle,
                   c.fullName AS customerName,
                   CONVERT(VARCHAR, s.showDate, 103) + ' ' + CONVERT(VARCHAR, s.showTime, 108) AS showDateTime
            FROM Ticket t
            JOIN ShowTime s  ON t.showId     = s.showId
            JOIN Movie    m  ON s.movieId    = m.movieId
            JOIN Customer c  ON t.customerId = c.customerId
            WHERE t.ticketId = ?
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ── INSERT — trả về ticketId vừa tạo ─────────────────────────
    public int insert(Ticket t) throws SQLException {
        String sql = "INSERT INTO Ticket (showId, customerId, seatNumber, price, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt        (1, t.getShowId());
            ps.setInt        (2, t.getCustomerId());
            ps.setString     (3, t.getSeatNumber());
            ps.setBigDecimal (4, t.getPrice());
            ps.setString     (5, t.getStatus() != null ? t.getStatus() : "booked");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    // ── HỦY VÉ ───────────────────────────────────────────────────
    public boolean cancel(int ticketId) throws SQLException {
        String sql = "UPDATE Ticket SET status = 'cancelled' WHERE ticketId = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Kiểm tra ghế đã đặt chưa ─────────────────────────────────
    public boolean isSeatBooked(int showId, String seatNumber) throws SQLException {
        String sql = "SELECT 1 FROM Ticket WHERE showId = ? AND seatNumber = ? AND status = 'booked'";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt   (1, showId);
            ps.setString(2, seatNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ── Doanh thu theo ngày ───────────────────────────────────────
    public BigDecimal revenueByDate(java.time.LocalDate date) throws SQLException {
        String sql = """
            SELECT ISNULL(SUM(t.price), 0)
            FROM Ticket t
            JOIN ShowTime s ON t.showId = s.showId
            WHERE s.showDate = ? AND t.status = 'booked'
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }

    // ── Doanh thu theo tháng ──────────────────────────────────────
    public BigDecimal revenueByMonth(int year, int month) throws SQLException {
        String sql = """
            SELECT ISNULL(SUM(t.price), 0)
            FROM Ticket t
            JOIN ShowTime s ON t.showId = s.showId
            WHERE YEAR(s.showDate) = ? AND MONTH(s.showDate) = ? AND t.status = 'booked'
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }
}
