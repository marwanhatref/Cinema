package com.cinema.gui;

import com.cinema.model.Admin;
import com.cinema.model.Movie;
import com.cinema.model.Show;
import com.cinema.model.User;
import com.cinema.service.BookingService;
import com.cinema.service.HallService;
import com.cinema.service.MovieService;
import com.cinema.service.PaymentService;
import com.cinema.service.ShowService;
import com.cinema.service.TicketService;
import com.cinema.service.UserService;

// Holds the services (created in Main) and the signed-in user,
// and is passed to every page and dialog
public class AppContext {
    public final MovieService movies;
    public final HallService halls;
    public final ShowService shows;
    public final UserService users;
    public final BookingService bookings;
    public final PaymentService payments;
    public final TicketService tickets;
    private User currentUser;

    public AppContext(MovieService movies, HallService halls, ShowService shows, UserService users,
            BookingService bookings, PaymentService payments, TicketService tickets) {
        this.movies = movies;
        this.halls = halls;
        this.shows = shows;
        this.users = users;
        this.bookings = bookings;
        this.payments = payments;
        this.tickets = tickets;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public boolean isAdmin() {
        return currentUser instanceof Admin;
    }

    // The title of the movie a show belongs to (or its movie ID if the movie was
    // deleted).
    public String movieTitleOf(Show show) {
        Movie m = movies.getMovieById(show.getMovieId());
        return m == null ? show.getMovieId() : m.getTitle();
    }
}
