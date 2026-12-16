package com.cinema.model;

import com.cinema.enums.TicketStatus;

public class Ticket {
    private String ticketId;
    private String bookingId;
    private String customerId;
    private String showId;
    private String seatId;
    private TicketStatus ticketStatus;

    public Ticket(String ticketId, String bookingId, String customerId,
            String showId, String seatId, TicketStatus ticketStatus) {
        this.ticketId = ticketId;
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.showId = showId;
        this.seatId = seatId;
        this.ticketStatus = ticketStatus;
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getShowId() {
        return showId;
    }

    public String getSeatId() {
        return seatId;
    }

    public TicketStatus getTicketStatus() {
        return ticketStatus;
    }

    public void setTicketStatus(TicketStatus ticketStatus) {
        this.ticketStatus = ticketStatus;
    }

    // Returns this ticket as one line to be stored in a text file
    public String toText() {
        return ticketId + "|" + bookingId + "|" + customerId + "|" +
                showId + "|" + seatId + "|" + ticketStatus;
    }
}
