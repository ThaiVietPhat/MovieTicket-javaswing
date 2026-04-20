package dao;

import model.Movie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovieDAO {

    // ── Map ResultSet → Movie ─────────────────────────────────────
    private Movie mapRow(ResultSet rs) throws SQLException {
        return new Movie(
            rs.getInt("movieId"),
            rs.getString("title"),
            rs.getString("genre"),
            rs.getInt("duration"),
            rs.getString("status")
        );
    }

    // ── SELECT ALL ────────────────────────────────────────────────
    public List<Movie> findAll() throws SQLException {
        List<Movie> list = new ArrayList<>();
        String sql = "SELECT * FROM Movie ORDER BY title";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ── SELECT đang chiếu ─────────────────────────────────────────
    public List<Movie> findShowing() throws SQLException {
        List<Movie> list = new ArrayList<>();
        String sql = "SELECT * FROM Movie WHERE status = 'showing' ORDER BY title";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ── SELECT by ID ──────────────────────────────────────────────
    public Movie findById(int movieId) throws SQLException {
        String sql = "SELECT * FROM Movie WHERE movieId = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ── INSERT ────────────────────────────────────────────────────
    public boolean insert(Movie m) throws SQLException {
        String sql = "INSERT INTO Movie (title, genre, duration, status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, m.getTitle());
            ps.setString(2, m.getGenre());
            ps.setInt   (3, m.getDuration());
            ps.setString(4, m.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    // ── UPDATE ────────────────────────────────────────────────────
    public boolean update(Movie m) throws SQLException {
        String sql = "UPDATE Movie SET title=?, genre=?, duration=?, status=? WHERE movieId=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, m.getTitle());
            ps.setString(2, m.getGenre());
            ps.setInt   (3, m.getDuration());
            ps.setString(4, m.getStatus());
            ps.setInt   (5, m.getMovieId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE ────────────────────────────────────────────────────
    public boolean delete(int movieId) throws SQLException {
        String sql = "DELETE FROM Movie WHERE movieId = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, movieId);
            return ps.executeUpdate() > 0;
        }
    }

    // ── SEARCH theo tên ──────────────────────────────────────────
    public List<Movie> search(String keyword) throws SQLException {
        List<Movie> list = new ArrayList<>();
        String sql = "SELECT * FROM Movie WHERE title LIKE ? ORDER BY title";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }
}
