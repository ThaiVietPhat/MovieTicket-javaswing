package model;

public class Room {

    private int    roomId;
    private String roomName;
    private int    totalSeats;
    private String seatLayout;  // VD: "8x10"

    // ── Constructors ─────────────────────────────────────────────
    public Room() {}

    public Room(String roomName, int totalSeats, String seatLayout) {
        this.roomName   = roomName;
        this.totalSeats = totalSeats;
        this.seatLayout = seatLayout;
    }

    public Room(int roomId, String roomName, int totalSeats, String seatLayout) {
        this.roomId     = roomId;
        this.roomName   = roomName;
        this.totalSeats = totalSeats;
        this.seatLayout = seatLayout;
    }

    // ── Getters & Setters ─────────────────────────────────────────
    public int    getRoomId()               { return roomId; }
    public void   setRoomId(int roomId)     { this.roomId = roomId; }

    public String getRoomName()                   { return roomName; }
    public void   setRoomName(String roomName)    { this.roomName = roomName; }

    public int    getTotalSeats()                 { return totalSeats; }
    public void   setTotalSeats(int totalSeats)   { this.totalSeats = totalSeats; }

    public String getSeatLayout()                 { return seatLayout; }
    public void   setSeatLayout(String seatLayout){ this.seatLayout = seatLayout; }

    /** Trả về số hàng từ seatLayout "rowsxcols" */
    public int getRows() {
        try { return Integer.parseInt(seatLayout.split("x")[0]); }
        catch (Exception e) { return 0; }
    }

    /** Trả về số cột từ seatLayout "rowsxcols" */
    public int getCols() {
        try { return Integer.parseInt(seatLayout.split("x")[1]); }
        catch (Exception e) { return 0; }
    }

    @Override
    public String toString() {
        return roomName + " (" + totalSeats + " ghế)";
    }
}
