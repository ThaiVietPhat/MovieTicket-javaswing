package dao;

import model.Room;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    private Room mapRow(ResultSet rs) throws SQLException {
        return new Room(
            rs.getInt("roomId"),
            rs.getString("roomName"),
            rs.getInt("totalSeats"),
            rs.getString("seatLayout")
        );
    }

    // ── SELECT ALL ────────────────────────────────────────────────
    public List<Room> findAll() throws SQLException {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM Room ORDER BY roomName";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ── SELECT by ID ──────────────────────────────────────────────
    public Room findById(int roomId) throws SQLException {
        String sql = "SELECT * FROM Room WHERE roomId = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ── INSERT ────────────────────────────────────────────────────
    public boolean insert(Room r) throws SQLException {
        String sql = "INSERT INTO Room (roomName, totalSeats, seatLayout) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, r.getRoomName());
            ps.setInt   (2, r.getTotalSeats());
            ps.setString(3, r.getSeatLayout());
            return ps.executeUpdate() > 0;
        }
    }

    // ── UPDATE ────────────────────────────────────────────────────
    public boolean update(Room r) throws SQLException {
        String sql = "UPDATE Room SET roomName=?, totalSeats=?, seatLayout=? WHERE roomId=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, r.getRoomName());
            ps.setInt   (2, r.getTotalSeats());
            ps.setString(3, r.getSeatLayout());
            ps.setInt   (4, r.getRoomId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ────────────────────────────────────────────────────
    public boolean delete(int roomId) throws SQLException {
        String sql = "DELETE FROM Room WHERE roomId = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, roomId);
            return ps.executeUpdate() > 0;
        }
    }
}
