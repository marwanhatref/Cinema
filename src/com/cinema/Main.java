package com.cinema;

import com.cinema.gui.AppContext;
import com.cinema.gui.AppFrame;
import com.cinema.service.BookingService;
import com.cinema.service.HallService;
import com.cinema.service.MovieService;
import com.cinema.service.PaymentService;
import com.cinema.service.ShowService;
import com.cinema.service.TicketService;
import com.cinema.service.UserService;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            AppContext context = createServices();
            AppFrame.launch(context);
        } catch (IOException ex) {
            AppFrame.showStartupError(ex);
        }
    }

    public static AppContext createServices() throws IOException {
        MovieService movies = new MovieService();
        HallService halls = new HallService();
        ShowService shows = new ShowService(movies);
        UserService users = new UserService();
        PaymentService payments = new PaymentService();
        TicketService tickets = new TicketService();
        BookingService bookings = new BookingService();
        bookings.setPaymentAndTicketServices(payments, tickets);
        // because booking cancellation updates payments and tickets

        return new AppContext(movies, halls, shows, users, bookings, payments, tickets);
    }
}
