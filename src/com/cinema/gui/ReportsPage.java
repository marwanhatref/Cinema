package com.cinema.gui;

import com.cinema.enums.BookingStatus;
import com.cinema.enums.PaymentStatus;
import com.cinema.model.Booking;
import com.cinema.model.Movie;
import com.cinema.model.Payment;
import com.cinema.model.Show;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.cinema.gui.Ui.*;

/** Basic admin report: total bookings, recorded revenue and the most booked movies. */
final class ReportsPage extends Page {
    ReportsPage(AppContext ctx, Navigator nav) {
        super(ctx, nav);
        ArrayList<Booking> all = ctx.bookings.getAllBookings();
        double revenue = 0;
        for (Payment pay : ctx.payments.getAllPayments())
            if (pay.getPaymentStatus() == PaymentStatus.PAID) revenue += pay.getAmount();

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.add(stat("TOTAL BOOKINGS", all.size()));
        stats.add(stat("RECORDED REVENUE", String.format("%.2f", revenue)));
        stats.add(stat("MOVIES", ctx.movies.getAllMovies().size()));
        add(stats, BorderLayout.NORTH);

        JPanel popular = cardPanel();
        popular.setLayout(new BoxLayout(popular, BoxLayout.Y_AXIS));
        popular.add(heading("Popular movies \u00b7 booked seats"));
        Map<String, Integer> counts = new HashMap<>();
        for (Booking b : all) {
            if (b.getStatus() == BookingStatus.CANCELLED) continue;
            Show s = ctx.shows.getShowById(b.getShowId());
            if (s != null) counts.put(s.getMovieId(), counts.getOrDefault(s.getMovieId(), 0) + b.getSeatIds().size());
        }
        ArrayList<Movie> sorted = ctx.movies.getAllMovies();
        sorted.sort((a, b) -> Integer.compare(counts.getOrDefault(b.getMovieId(), 0), counts.getOrDefault(a.getMovieId(), 0)));
        for (Movie m : sorted)
            popular.add(muted(m.getTitle() + "     \u00b7     " + counts.getOrDefault(m.getMovieId(), 0) + " tickets"));
        add(popular, BorderLayout.CENTER);
    }
}
