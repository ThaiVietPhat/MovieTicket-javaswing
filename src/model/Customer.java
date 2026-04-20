package model;

public class Customer {

    private int    customerId;
    private String fullName;
    private String phone;
    private String email;

    // ── Constructors ─────────────────────────────────────────────
    public Customer() {}

    public Customer(String fullName, String phone, String email) {
        this.fullName = fullName;
        this.phone    = phone;
        this.email    = email;
    }

    public Customer(int customerId, String fullName, String phone, String email) {
        this.customerId = customerId;
        this.fullName   = fullName;
        this.phone      = phone;
        this.email      = email;
    }

    // ── Getters & Setters ─────────────────────────────────────────
    public int    getCustomerId()                     { return customerId; }
    public void   setCustomerId(int customerId)       { this.customerId = customerId; }

    public String getFullName()                       { return fullName; }
    public void   setFullName(String fullName)        { this.fullName = fullName; }

    public String getPhone()                          { return phone; }
    public void   setPhone(String phone)              { this.phone = phone; }

    public String getEmail()                          { return email; }
    public void   setEmail(String email)              { this.email = email; }

    @Override
    public String toString() {
        return fullName + " (" + phone + ")";
    }
}
