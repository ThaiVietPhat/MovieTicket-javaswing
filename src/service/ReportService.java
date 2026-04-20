package service;

import dao.TicketDAO;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

public class ReportService {

    private final TicketDAO ticketDAO = new TicketDAO();

    public BigDecimal revenueByDate(LocalDate date) throws SQLException {
        return ticketDAO.revenueByDate(date);
    }

    public BigDecimal revenueByMonth(int year, int month) throws SQLException {
        return ticketDAO.revenueByMonth(year, month);
    }
}
