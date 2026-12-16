package com.cinema.service;

import com.cinema.enums.BookingStatus;
import com.cinema.enums.PaymentStatus;
import com.cinema.model.Booking;
import com.cinema.model.Payment;
import com.cinema.storage.BookingFileStorage;
import java.io.IOException;
import java.util.ArrayList;

public class BookingService {
    private ArrayList<Booking> bookings;
    private BookingFileStorage storage;
    private PaymentService paymentService;
    private TicketService ticketService;

    public BookingService() throws IOException {
        storage = new BookingFileStorage();
        bookings = storage.loadAll();
    }

    // to connect the other services defined in main program
    public void setPaymentAndTicketServices(PaymentService paymentService, TicketService ticketService) {
        this.paymentService = paymentService;
        this.ticketService = ticketService;
    }

    public boolean createBooking(String customerId, String showId, ArrayList<String> seatIds) {
        int maxId = 0;
        if (!bookings.isEmpty())
            maxId = Integer.parseInt(bookings.get(bookings.size() - 1).getBookingId().replace("B", ""));
        Booking booking = new Booking("B" + (maxId + 1), customerId, showId, seatIds);
        try {
            storage.save(booking);
            bookings.add(booking);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addBookings(ArrayList<Booking> newBookings) {
        try {
            storage.saveAll(newBookings);
            bookings.addAll(newBookings);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Booking> getAllBookings() {
        return new ArrayList<>(bookings);
    }

    public Booking getBookingById(String bookingId) {
        for (Booking booking : bookings)
            if (booking.getBookingId().equals(bookingId))
                return booking;
        return null;
    }

    // cancels a booking by it's ID and calls payment and ticket services to edit
    // the objects related to this booking
    public boolean cancelBooking(String bookingId) {
        Booking booking = getBookingById(bookingId);
        if (booking == null || booking.getStatus() == BookingStatus.CANCELLED)
            return false;

        if (paymentService != null) {
            Payment payment = paymentService.getPaymentByBookingId(bookingId);
            if (payment != null && payment.getPaymentStatus() == PaymentStatus.PAID)
                paymentService.refundPayment(bookingId);
        }

        booking.cancel();
        try {
            storage.updateAll(bookings);
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        if (ticketService != null)
            ticketService.cancelTicketsByBookingId(bookingId);
        return true;
    }

    public ArrayList<Booking> getBookingsByShowId(String showId) {
        ArrayList<Booking> result = new ArrayList<>();
        for (Booking booking : bookings)
            if (booking.getShowId().equals(showId) && booking.getStatus() == BookingStatus.BOOKED)
                result.add(booking);
        return result;
    }

    public ArrayList<Booking> getBookingsByCustomerId(String customerId) {
        ArrayList<Booking> result = new ArrayList<>();
        for (Booking booking : bookings)
            if (booking.getCustomerId().equals(customerId))
                result.add(booking);
        return result;
    }

    // returns an ArrayList of unavailable (booked) seats for this show
    public ArrayList<String> getUnavailableSeatIds(String showId) {
        ArrayList<String> unavailable = new ArrayList<>();
        for (Booking booking : getBookingsByShowId(showId))
            unavailable.addAll(booking.getSeatIds());
        return unavailable;
    }
}
