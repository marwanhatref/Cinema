package com.cinema.model;

import com.cinema.enums.BookingStatus;
import java.util.ArrayList;
import java.time.LocalDateTime;

public class Booking {
    private final String bookingId;
    private String customerId;
    private String showId;
    private ArrayList<String> seatIds;
    private BookingStatus bookingStatus;
    private LocalDateTime bookingDateTime;

    // Constructor for Bookings loaded from files
    public Booking(String bookingId, String customerId, String showId,
            ArrayList<String> seatIds, BookingStatus bookingStatus, LocalDateTime bookingDateTime) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.showId = showId;
        this.seatIds = seatIds;
        this.bookingStatus = bookingStatus;
        this.bookingDateTime = bookingDateTime;
    }
    // Constructor for newly made Booking

    public Booking(String bookingId, String customerId, String showId, ArrayList<String> seatIds) {
        this(bookingId,
                customerId,
                showId,
                new ArrayList<String>(seatIds),
                BookingStatus.BOOKED,
                LocalDateTime.now());
    }

    public void cancel() {
        bookingStatus = BookingStatus.CANCELLED;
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

    public ArrayList<String> getSeatIds() {
        return seatIds;
    }

    public BookingStatus getStatus() {
        return bookingStatus;
    }

    public LocalDateTime getDateTime() {
        return bookingDateTime;
    }

    @Override
    // Returns object as multiple line string (for debugging)

    public String toString() {
        return "Booking{" +
                "\nbookingId: '" + bookingId + '\'' +
                ", \ncustomerId: " + customerId + '\'' +
                ", \nshowId: " + showId + '\'' +
                ", \nseatIds: " + String.join(",", seatIds) +
                ", \nbookingStatus: " + bookingStatus +
                ", \nbookingDateTime: " + bookingDateTime +
                "\n}";
    }

    // Returns object as single line string ready to be stored in txt file
    public String toText() {
        String s = String.join("|", bookingId,
                customerId, showId, String.join(",", seatIds),
                String.valueOf(bookingStatus), String.valueOf(bookingDateTime));
        return s;
    }
}
