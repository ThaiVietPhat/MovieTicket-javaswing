package service;

import dao.CustomerDAO;
import dao.TicketDAO;
import model.Customer;
import model.Ticket;

import java.math.BigDecimal;
import java.sql.SQLException;

/**
 * Orchestrate luồng bán vé:
 *   1. Kiểm tra ghế còn trống
 *   2. Tìm / tạo khách hàng
 *   3. Insert ticket
 *   4. Trả về Ticket đã lưu (kèm ID) để in
 */
public class TicketService {

    private final TicketDAO  ticketDAO  = new TicketDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    /**
     * Đặt vé — trả về ticketId nếu thành công, ném exception nếu ghế đã bị đặt.
     */
    public int bookTicket(int showId, String seatNumber,
                          Customer customer, BigDecimal price) throws SQLException {

        // 1. Kiểm tra ghế
        if (ticketDAO.isSeatBooked(showId, seatNumber)) {
            throw new IllegalStateException("Ghế " + seatNumber + " đã được đặt. Vui lòng chọn ghế khác.");
        }

        // 2. Tìm khách hàng theo SĐT, nếu chưa có thì tạo mới
        Customer existing = customerDAO.findByPhone(customer.getPhone());
        int customerId;
        if (existing != null) {
            customerId = existing.getCustomerId();
        } else {
            customerId = customerDAO.insert(customer);
            if (customerId == -1) throw new SQLException("Không thể tạo khách hàng mới.");
        }

        // 3. Insert ticket
        Ticket ticket = new Ticket(showId, customerId, seatNumber, price);
        int ticketId = ticketDAO.insert(ticket);
        if (ticketId == -1) throw new SQLException("Không thể lưu vé.");

        return ticketId;
    }

    /** Hủy vé */
    public boolean cancelTicket(int ticketId) throws SQLException {
        return ticketDAO.cancel(ticketId);
    }

    /** Lấy vé theo ID để in */
    public Ticket getTicket(int ticketId) throws SQLException {
        return ticketDAO.findById(ticketId);
    }
}
