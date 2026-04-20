package model;

public class User {

    private int    userId;
    private String username;
    private String password;
    private String role;   // "admin" | "staff"

    // ── Constructors ─────────────────────────────────────────────
    public User() {}

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role     = role;
    }

    public User(int userId, String username, String password, String role) {
        this.userId   = userId;
        this.username = username;
        this.password = password;
        this.role     = role;
    }

    // ── Getters & Setters ─────────────────────────────────────────
    public int    getUserId()                 { return userId; }
    public void   setUserId(int userId)       { this.userId = userId; }

    public String getUsername()               { return username; }
    public void   setUsername(String u)       { this.username = u; }

    public String getPassword()               { return password; }
    public void   setPassword(String p)       { this.password = p; }

    public String getRole()                   { return role; }
    public void   setRole(String role)        { this.role = role; }

    public boolean isAdmin() { return "admin".equals(role); }
    public boolean isStaff() { return "staff".equals(role); }

    @Override
    public String toString() {
        return username + " [" + role + "]";
    }
}
