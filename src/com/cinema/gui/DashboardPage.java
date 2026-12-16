package com.cinema.gui;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import static com.cinema.gui.Theme.*;
import static com.cinema.gui.Ui.*;

/** Landing page: statistics and quick actions for admins, a movie showcase for customers. */
final class DashboardPage extends Page {
    DashboardPage(AppContext ctx, Navigator nav) {
        super(ctx, nav);
        if (ctx.isAdmin()) buildAdmin(); else buildCustomer();
    }

    private void buildAdmin() {
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(stat("MOVIES", ctx.movies.getAllMovies().size()));
        stats.add(stat("HALLS", ctx.halls.getAllHalls().size()));
        stats.add(stat("SHOWS", ctx.shows.getAllShows().size()));
        stats.add(stat("BOOKINGS", ctx.bookings.getAllBookings().size()));
        add(stats, BorderLayout.NORTH);

        JPanel welcome = cardPanel();
        welcome.setLayout(new BoxLayout(welcome, BoxLayout.Y_AXIS));
        welcome.add(centered(heading("Welcome to My Cinema, " + ctx.getCurrentUser().getFullName())));
        welcome.add(Box.createVerticalStrut(8));
        welcome.add(centered(muted("Manage your movies, cinema halls, schedules, bookings and reports from one place.")));
        welcome.add(Box.createVerticalStrut(22));
        welcome.add(centered(heading("Quick actions")));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        actions.setOpaque(false);
        for (String s : new String[]{"Movies", "Halls", "Shows", "Bookings", "Reports"}) {
            JButton b = button("Open " + s, PANEL2);
            b.addActionListener(e -> nav.navigate(s));
            actions.add(b);
        }
        welcome.add(centered(actions));
        add(welcome, BorderLayout.CENTER);
    }

    /** Centres a component horizontally inside a vertical BoxLayout. */
    private static <T extends JComponent> T centered(T c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        return c;
    }

    private void buildCustomer() {
        JPanel welcome = cardPanel();
        welcome.setLayout(new BoxLayout(welcome, BoxLayout.Y_AXIS));
        welcome.add(heading("Experience the magic of cinema"));
        welcome.add(Box.createVerticalStrut(8));
        welcome.add(muted("Discover movies, choose your seats and book your next cinema experience."));
        welcome.add(Box.createVerticalStrut(20));
        JButton browse = button("Browse movies", PURPLE);
        browse.addActionListener(e -> nav.navigate("Movies"));
        welcome.add(browse);
        add(welcome, BorderLayout.NORTH);

        JPanel strip = new JPanel(new BorderLayout(0, 16));
        strip.setBackground(BG);
        strip.add(heading("Now showing"), BorderLayout.NORTH);
        strip.add(new MoviesPage.MovieGrid(ctx, nav), BorderLayout.CENTER);
        add(strip, BorderLayout.CENTER);
    }
}
