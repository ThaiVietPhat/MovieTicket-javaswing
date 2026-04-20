package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ShowTime {

    private int       showId;
    private int       movieId;
    private int       roomId;
    private LocalDate showDate;
    private LocalTime showTime;

    // Dùng để hiển thị trên UI mà không cần JOIN thêm
    private String movieTitle;
    private String roomName;

    // ── Constructors ─────────────────────────────────────────────
    public ShowTime() {}

    public ShowTime(int movieId, int roomId, LocalDate showDate, LocalTime showTime) {
        this.movieId  = movieId;
        this.roomId   = roomId;
        this.showDate = showDate;
        this.showTime = showTime;
    }

    public ShowTime(int showId, int movieId, int roomId, LocalDate showDate, LocalTime showTime) {
        this.showId   = showId;
        this.movieId  = movieId;
        this.roomId   = roomId;
        this.showDate = showDate;
        this.showTime = showTime;
    }

    // ── Getters & Setters ─────────────────────────────────────────
    public int       getShowId()                  { return showId; }
    public void      setShowId(int showId)         { this.showId = showId; }

    public int       getMovieId()                 { return movieId; }
    public void      setMovieId(int movieId)      { this.movieId = movieId; }

    public int       getRoomId()                  { return roomId; }
    public void      setRoomId(int roomId)        { this.roomId = roomId; }

    public LocalDate getShowDate()                { return showDate; }
    public void      setShowDate(LocalDate d)     { this.showDate = d; }

    public LocalTime getShowTime()                { return showTime; }
    public void      setShowTime(LocalTime t)     { this.showTime = t; }

    public String    getMovieTitle()              { return movieTitle; }
    public void      setMovieTitle(String t)      { this.movieTitle = t; }

    public String    getRoomName()                { return roomName; }
    public void      setRoomName(String r)        { this.roomName = r; }

    // ── Hiển thị trong JComboBox / JTable ────────────────────────
    @Override
    public String toString() {
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");
        String movie = (movieTitle != null) ? movieTitle : "Movie #" + movieId;
        String room  = (roomName  != null) ? roomName   : "Room #" + roomId;
        return movie + " | " + (showDate != null ? showDate.format(dateFmt) : "")
             + " " + (showTime != null ? showTime.format(timeFmt) : "")
             + " | " + room;
    }
}
