package dao;

import model.ShowTime;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ShowTimeDAO {

    private ShowTime mapRow(ResultSet rs) throws SQLException {
        ShowTime s = new ShowTime(
            rs.getInt("showId"),
            rs.getInt("movieId"),
            rs.getInt("roomId"),
            rs.getDate("showDate").toLocalDate(),
            rs.getTime("showTime").toLocalTime()
        );
        // Các cột join (có thể null nếu query không JOIN)
        try { s.setMovieTitle(rs.getString("movieTitle")); } catch (SQLException ignored) {}
        try { s.setRoomName  (rs.getString("roomName"));   } catch (SQLException ignored) {}
        return s;
    }

    // ── SELECT ALL (kèm tên phim + phòng) ────────────────────────
    public List<ShowTime> findAll() throws SQLException {
        List<ShowTime> list = new ArrayList<>();
        String sql = """
            SELECT s.*, m.title AS movieTitle, r.roomName
            FROM ShowTime s
            JOIN Movie m ON s.movieId = m.movieId
            JOIN Room  r ON s.roomId  = r.roomId
            ORDER BY s.showDate DESC, s.showTime
            """;
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ── SELECT by Movie (dùng trong luồng bán vé) ─────────────────
    public List<ShowTime> findByMovie(int movieId) throws SQLException {
        List<ShowTime> list = new ArrayList<>();
        String sql = """
            SELECT s.*, m.title AS movieTitle, r.roomName
            FROM ShowTime s
            JOIN Movie m ON s.movieId = m.movieId
            JOIN Room  r ON s.roomId  = r.roomId
            WHERE s.movieId = ? AND s.showDate >= CAST(GETDATE() AS DATE)
            ORDER BY s.showDate, s.showTime
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── SELECT by ID ──────────────────────────────────────────────
    public ShowTime findById(int showId) throws SQLException {
        String sql = """
            SELECT s.*, m.title AS movieTitle, r.roomName
            FROM ShowTime s
            JOIN Movie m ON s.movieId = m.movieId
            JOIN Room  r ON s.roomId  = r.roomId
            WHERE s.showId = ?
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, showId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ── INSERT ────────────────────────────────────────────────────
    public boolean insert(ShowTime s) throws SQLException {
        String sql = "INSERT INTO ShowTime (movieId, roomId, showDate, showTime) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt (1, s.getMovieId());
            ps.setInt (2, s.getRoomId());
            ps.setDate(3, Date.valueOf(s.getShowDate()));
            ps.setTime(4, Time.valueOf(s.getShowTime()));
            return ps.executeUpdate() > 0;
        }
    }

    // ── UPDATE ────────────────────────────────────────────────────
    public boolean update(ShowTime s) throws SQLException {
        String sql = "UPDATE ShowTime SET movieId=?, roomId=?, showDate=?, showTime=? WHERE showId=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt (1, s.getMovieId());
            ps.setInt (2, s.getRoomId());
            ps.setDate(3, Date.valueOf(s.getShowDate()));
            ps.setTime(4, Time.valueOf(s.getShowTime()));
            ps.setInt (5, s.getShowId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ────────────────────────────────────────────────────
    public boolean delete(int showId) throws SQLException {
        String sql = "DELETE FROM ShowTime WHERE showId = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, showId);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Lấy danh sách ghế đã đặt của 1 suất chiếu ───────────────
    public List<String> findBookedSeats(int showId) throws SQLException {
        List<String> seats = new ArrayList<>();
        String sql = "SELECT seatNumber FROM Ticket WHERE showId = ? AND status = 'booked'";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, showId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) seats.add(rs.getString("seatNumber"));
            }
        }
        return seats;
    }
}
