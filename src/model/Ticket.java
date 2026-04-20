package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Ticket {

    private int          ticketId;
    private int          showId;
    private int          customerId;
    private String       seatNumber;
    private BigDecimal   price;
    private String       status;       // "booked" | "cancelled"
    private LocalDateTime bookedAt;

    // Dùng để hiển thị trên UI
    private String movieTitle;
    private String customerName;
    private String showDateTimeStr;

    // ── Constructors ─────────────────────────────────────────────
    public Ticket() {}

    public Ticket(int showId, int customerId, String seatNumber, BigDecimal price) {
        this.showId     = showId;
        this.customerId = customerId;
        this.seatNumber = seatNumber;
        this.price      = price;
        this.status     = "booked";
    }

    public Ticket(int ticketId, int showId, int customerId,
                  String seatNumber, BigDecimal price, String status, LocalDateTime bookedAt) {
        this.ticketId   = ticketId;
        this.showId     = showId;
        this.customerId = customerId;
        this.seatNumber = seatNumber;
        this.price      = price;
        this.status     = status;
        this.bookedAt   = bookedAt;
    }

    // ── Getters & Setters ─────────────────────────────────────────
    public int         getTicketId()                      { return ticketId; }
    public void        setTicketId(int ticketId)          { this.ticketId = ticketId; }

    public int         getShowId()                        { return showId; }
    public void        setShowId(int showId)              { this.showId = showId; }

    public int         getCustomerId()                    { return customerId; }
    public void        setCustomerId(int customerId)      { this.customerId = customerId; }

    public String      getSeatNumber()                    { return seatNumber; }
    public void        setSeatNumber(String seatNumber)   { this.seatNumber = seatNumber; }

    public BigDecimal  getPrice()                         { return price; }
    public void        setPrice(BigDecimal price)         { this.price = price; }

    public String      getStatus()                        { return status; }
    public void        setStatus(String status)           { this.status = status; }

    public LocalDateTime getBookedAt()                    { return bookedAt; }
    public void          setBookedAt(LocalDateTime t)     { this.bookedAt = t; }

    public String      getMovieTitle()                    { return movieTitle; }
    public void        setMovieTitle(String movieTitle)   { this.movieTitle = movieTitle; }

    public String      getCustomerName()                  { return customerName; }
    public void        setCustomerName(String name)       { this.customerName = name; }

    public String      getShowDateTimeStr()               { return showDateTimeStr; }
    public void        setShowDateTimeStr(String s)       { this.showDateTimeStr = s; }

    public boolean     isBooked()    { return "booked".equals(status); }
    public boolean     isCancelled() { return "cancelled".equals(status); }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return "Vé #" + ticketId + " | Ghế " + seatNumber
             + " | " + (movieTitle != null ? movieTitle : "Show #" + showId)
             + " | " + (bookedAt != null ? bookedAt.format(fmt) : "");
    }
}
