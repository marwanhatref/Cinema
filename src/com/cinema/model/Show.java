package com.cinema.model;

import java.time.LocalDateTime;

public class Show {
    private String showId;
    private String movieId;
    private String hallId;
    private LocalDateTime startDateTime;
    private double ticketPrice;

    public Show(String showId, String movieId, String hallId,
            LocalDateTime startDateTime, double ticketPrice) {
        this.showId = showId;
        this.movieId = movieId;
        this.hallId = hallId;
        this.startDateTime = startDateTime;
        this.ticketPrice = ticketPrice;
    }

    public String getShowId() {
        return showId;
    }

    public String getMovieId() {
        return movieId;
    }

    public String getHallId() {
        return hallId;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public double getTicketPrice() {
        return ticketPrice;
    }

    public void setStartDateTime(LocalDateTime startDateTime) {
        this.startDateTime = startDateTime;
    }

    public void setTicketPrice(double ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    // Returns show's information to the file
    public String toText() {
        return showId + "|" + movieId + "|" + hallId + "|" +
                startDateTime + "|" + ticketPrice;
    }
}
