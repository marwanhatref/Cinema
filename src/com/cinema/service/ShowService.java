package com.cinema.service;

import com.cinema.model.Movie;
import com.cinema.model.Show;
import com.cinema.storage.ShowFileStorage;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class ShowService {
    private ArrayList<Show> shows;
    private ShowFileStorage storage;
    private MovieService movieService;

    public ShowService(MovieService movieService) throws IOException {
        storage = new ShowFileStorage();
        shows = storage.loadAll();
        this.movieService = movieService;
    }

    public boolean addShow(String movieId, String hallId, LocalDateTime startDateTime, double ticketPrice) {
        if (startDateTime == null || ticketPrice < 0)
            return false;
        if (movieService.getMovieById(movieId) == null)
            return false;
        if (hasOverlap(movieId, hallId, startDateTime, null))
            return false;

        Show show = new Show("S" + getNextId(), movieId, hallId, startDateTime, ticketPrice);
        try {
            storage.save(show);
            shows.add(show);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateShow(String showId, LocalDateTime startDateTime, double ticketPrice) {
        Show show = getShowById(showId);
        if (show == null || startDateTime == null || ticketPrice < 0)
            return false;
        if (hasOverlap(show.getMovieId(), show.getHallId(), startDateTime, showId))
            return false;

        show.setStartDateTime(startDateTime);
        show.setTicketPrice(ticketPrice);
        return saveChanges();
    }

    public boolean hasOverlap(String movieId, String hallId, LocalDateTime startDateTime, String excludeShowId) {
        Movie newMovie = movieService.getMovieById(movieId);
        if (newMovie == null)
            return false;
        LocalDateTime endDateTime = startDateTime.plusMinutes(newMovie.getDurationMinutes());

        for (Show existing : shows) {
            if (excludeShowId != null && existing.getShowId().equals(excludeShowId))
                continue;
            if (!existing.getHallId().equals(hallId))
                continue;

            Movie existingMovie = movieService.getMovieById(existing.getMovieId());
            if (existingMovie == null)
                continue;

            LocalDateTime existingStart = existing.getStartDateTime();
            LocalDateTime existingEnd = existingStart.plusMinutes(existingMovie.getDurationMinutes());

            if (startDateTime.isBefore(existingEnd) && endDateTime.isAfter(existingStart)) {
                return true;
            }
        }
        return false;
    }

    public boolean deleteShow(String showId) {
        Show show = getShowById(showId);
        if (show == null)
            return false;
        shows.remove(show);
        return saveChanges();
    }

    public Show getShowById(String showId) {
        for (Show show : shows)
            if (show.getShowId().equals(showId))
                return show;
        return null;
    }

    public ArrayList<Show> getAllShows() {
        return new ArrayList<>(shows);
    }

    public ArrayList<Show> getShowsByMovieId(String movieId) {
        ArrayList<Show> result = new ArrayList<>();
        for (Show show : shows)
            if (show.getMovieId().equals(movieId))
                result.add(show);
        return result;
    }

    private boolean saveChanges() {
        try {
            storage.updateAll(shows);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private int getNextId() {
        int max = 0;
        for (Show show : shows) {
            try {
                max = Math.max(max, Integer.parseInt(show.getShowId().substring(1)));
            } catch (NumberFormatException e) {
            }
        }
        return max + 1;
    }
}