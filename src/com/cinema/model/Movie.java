package com.cinema.model;

public class Movie {
    private String movieId;
    private String title;
    private String genre;
    private int durationMinutes;
    private String description;
    private String posterFileName;

    public Movie(String movieId, String title, String genre, int durationMinutes, String description) {
        this(movieId, title, genre, durationMinutes, description, "");
    }

    public Movie(String movieId, String title, String genre, int durationMinutes,
            String description, String posterFileName) {
        this.movieId = movieId;
        this.title = title;
        this.genre = genre;
        this.durationMinutes = durationMinutes;
        this.description = description;
        this.posterFileName = posterFileName == null ? "" : posterFileName;
    }

    public String getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public String getDescription() {
        return description;
    }

    public String getPosterFileName() {
        return posterFileName;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPosterFileName(String posterFileName) {
        this.posterFileName = posterFileName == null ? "" : posterFileName;
    }

    // Returns this Movie as one line to be stored in a text file.
    public String toText() {
        return movieId + "|" + title + "|" + genre + "|" +
                durationMinutes + "|" + description + "|" + posterFileName;
    }
}
