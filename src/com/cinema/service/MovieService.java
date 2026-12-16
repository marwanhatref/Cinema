package com.cinema.service;

import com.cinema.model.Movie;
import com.cinema.storage.MovieFileStorage;
import java.io.IOException;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class MovieService {
    private ArrayList<Movie> movies;
    private MovieFileStorage storage;

    public MovieService() throws IOException {
        storage = new MovieFileStorage();
        movies = storage.loadAll();
    }

    public boolean addMovie(String title, String genre, int durationMinutes,
            String description, File posterSource) {
        String movieId = "M" + getNextId();
        String posterFileName = "";
        try {
            if (posterSource != null) {
                String extension = getImageExtension(posterSource.getName());
                if (extension.isEmpty())
                    return false;
                File posterFolder = new File("data/posters");
                if (!posterFolder.exists() && !posterFolder.mkdirs())
                    return false;
                posterFileName = movieId + extension;
                Files.copy(posterSource.toPath(), new File(posterFolder, posterFileName).toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
            }
            Movie movie = new Movie(movieId, title, genre, durationMinutes, description, posterFileName);
            storage.save(movie);
            movies.add(movie);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private String getImageExtension(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".jpg"))
            return ".jpg";
        if (lower.endsWith(".jpeg"))
            return ".jpeg";
        if (lower.endsWith(".png"))
            return ".png";
        return "";
    }

    public boolean updateMovie(String movieId, String title, String genre, int durationMinutes, String description) {
        Movie movie = getMovieById(movieId);
        if (movie == null)
            return false;
        movie.setTitle(title);
        movie.setGenre(genre);
        movie.setDurationMinutes(durationMinutes);
        movie.setDescription(description);
        return saveChanges();
    }

    public boolean deleteMovie(String movieId) {
        Movie movie = getMovieById(movieId);
        if (movie == null)
            return false;
        movies.remove(movie);
        return saveChanges();
    }

    public Movie getMovieById(String movieId) {
        for (Movie movie : movies)
            if (movie.getMovieId().equals(movieId))
                return movie;
        return null;
    }

    public ArrayList<Movie> getAllMovies() {
        return new ArrayList<>(movies);
    }

    private boolean saveChanges() {
        try {
            storage.updateAll(movies);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private int getNextId() {
        int max = 0;
        for (Movie movie : movies) {
            try {
                max = Math.max(max, Integer.parseInt(movie.getMovieId().substring(1)));
            } catch (NumberFormatException e) {
            }
        }
        return max + 1;
    }
}
