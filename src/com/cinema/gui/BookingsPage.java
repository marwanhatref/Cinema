package com.cinema.gui;

import com.cinema.model.Booking;
import com.cinema.model.Payment;
import com.cinema.model.Show;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;

import static com.cinema.gui.Theme.*;
import static com.cinema.gui.Ui.*;

/** All bookings for admins; the signed-in customer's own bookings (with cancellation) for customers. */
final class BookingsPage extends Page {
    BookingsPage(AppContext ctx, Navigator nav) {
        super(ctx, nav);
        DefaultTableModel model = tableModel(new String[]{"Booking ID", "Customer ID", "Movie", "Show time", "Seats", "Status", "Payment"});
        for (Booking b : ctx.bookings.getAllBookings()) {
            if (!ctx.isAdmin() && !b.getCustomerId().equals(ctx.getCurrentUser().getUserId())) continue;
            Show s = ctx.shows.getShowById(b.getShowId());
            Payment pay = ctx.payments.getPaymentByBookingId(b.getBookingId());
            model.addRow(new Object[]{b.getBookingId(), b.getCustomerId(), s == null ? "-" : ctx.movieTitleOf(s),
                    s == null ? "-" : s.getStartDateTime().toString(), String.join(", ", b.getSeatIds()), b.getStatus(),
                    pay == null ? "Pending" : pay.getPaymentStatus()});
        }
        JTable t = table(model);
        add(tableScroll(t), BorderLayout.CENTER);
        if (ctx.isAdmin()) return;

        JButton cancel = button("Cancel selected booking", RED);
        add(actions(cancel), BorderLayout.NORTH);
        cancel.addActionListener(e -> {
            int r = t.getSelectedRow();
            if (r < 0 || !confirm("Cancel booking " + t.getValueAt(r, 0) + "?")) return;
            if (ctx.bookings.cancelBooking(String.valueOf(t.getValueAt(r, 0)))) {
                msg("Booking cancelled.", JOptionPane.INFORMATION_MESSAGE);
                nav.navigate("My Bookings");
            } else {
                msg("Could not cancel booking.", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
