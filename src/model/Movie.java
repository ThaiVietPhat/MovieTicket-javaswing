package model;

public class Movie {

    private int    movieId;
    private String title;
    private String genre;
    private int    duration;   // phút
    private String status;     // "showing" | "ended"

    // ── Constructors ─────────────────────────────────────────────
    public Movie() {}

    public Movie(String title, String genre, int duration, String status) {
        this.title    = title;
        this.genre    = genre;
        this.duration = duration;
        this.status   = status;
    }

    public Movie(int movieId, String title, String genre, int duration, String status) {
        this.movieId  = movieId;
        this.title    = title;
        this.genre    = genre;
        this.duration = duration;
        this.status   = status;
    }

    // ── Getters & Setters ─────────────────────────────────────────
    public int    getMovieId()            { return movieId; }
    public void   setMovieId(int movieId) { this.movieId = movieId; }

    public String getTitle()              { return title; }
    public void   setTitle(String title)  { this.title = title; }

    public String getGenre()              { return genre; }
    public void   setGenre(String genre)  { this.genre = genre; }

    public int    getDuration()               { return duration; }
    public void   setDuration(int duration)   { this.duration = duration; }

    public String getStatus()                 { return status; }
    public void   setStatus(String status)    { this.status = status; }

    // ── Hiển thị trong JComboBox / JTable ────────────────────────
    @Override
    public String toString() {
        return title + " (" + duration + " phút)";
    }
}
