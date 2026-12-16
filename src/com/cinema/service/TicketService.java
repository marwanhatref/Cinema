package com.cinema.service;

import com.cinema.enums.TicketStatus;
import com.cinema.model.Booking;
import com.cinema.model.Ticket;
import com.cinema.storage.TicketFileStorage;
import java.io.IOException;
import java.util.ArrayList;

public class TicketService {
    private ArrayList<Ticket> tickets;
    private TicketFileStorage storage;

    public TicketService() throws IOException {
        storage = new TicketFileStorage();
        tickets = storage.loadAll();
    }

    // Creates one ticket for every seat
    public boolean createTickets(Booking booking) {
        if (booking == null || getTicketsByBookingId(booking.getBookingId()).size() > 0)
            return false;
        ArrayList<Ticket> newTickets = new ArrayList<>();
        int nextId = getNextId();
        for (String seatId : booking.getSeatIds()) {
            newTickets.add(new Ticket("T" + nextId++, booking.getBookingId(),
                    booking.getCustomerId(), booking.getShowId(), seatId, TicketStatus.VALID));
        }
        try {
            storage.saveAll(newTickets);
            tickets.addAll(newTickets);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean cancelTicketsByBookingId(String bookingId) {
        boolean found = false;
        for (Ticket ticket : tickets) {
            if (ticket.getBookingId().equals(bookingId) && ticket.getTicketStatus() != TicketStatus.CANCELLED) {
                ticket.setTicketStatus(TicketStatus.CANCELLED);
                found = true;
            }
        }
        if (!found)
            return true; // No tickets exist
        return saveChanges();
    }

    public boolean markTicketUsed(String ticketId) {
        Ticket ticket = getTicketById(ticketId);
        if (ticket == null || ticket.getTicketStatus() != TicketStatus.VALID)
            return false;
        ticket.setTicketStatus(TicketStatus.USED);
        return saveChanges();
    }

    public Ticket getTicketById(String ticketId) {
        for (Ticket ticket : tickets)
            if (ticket.getTicketId().equals(ticketId))
                return ticket;
        return null;
    }

    public ArrayList<Ticket> getTicketsByBookingId(String bookingId) {
        ArrayList<Ticket> result = new ArrayList<>();
        for (Ticket ticket : tickets)
            if (ticket.getBookingId().equals(bookingId))
                result.add(ticket);
        return result;
    }

    public ArrayList<Ticket> getTicketsByCustomerId(String customerId) {
        ArrayList<Ticket> result = new ArrayList<>();
        for (Ticket ticket : tickets)
            if (ticket.getCustomerId().equals(customerId))
                result.add(ticket);
        return result;
    }

    public ArrayList<Ticket> getAllTickets() {
        return new ArrayList<>(tickets);
    }

    private boolean saveChanges() {
        try {
            storage.updateAll(tickets);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private int getNextId() {
        int max = 0;
        for (Ticket ticket : tickets) {
            try {
                max = Math.max(max, Integer.parseInt(ticket.getTicketId().substring(1)));
            } catch (NumberFormatException e) {
            }
        }
        return max + 1;
    }
}
