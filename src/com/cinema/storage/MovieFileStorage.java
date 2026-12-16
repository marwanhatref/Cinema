package com.cinema.storage;

import com.cinema.model.Movie;
import java.io.*;
import java.util.ArrayList;

public class MovieFileStorage implements FileStorable<Movie> {
    private final String path = "data/movies.txt";

    @Override
    public void save(Movie item) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(path, true))) {
            appender.write(item.toText());
            appender.newLine();
        }
    }

    @Override
    public ArrayList<Movie> loadAll() throws IOException {
        ArrayList<Movie> movies = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty())
                    continue;
                String[] a = line.split("\\|", -1);
                movies.add(new Movie(a[0], a[1], a[2], Integer.parseInt(a[3]), a[4], a.length > 5 ? a[5] : ""));
            }
        }
        return movies;
    }

    @Override
    public void saveAll(ArrayList<Movie> movies) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(path, true))) {
            for (Movie movie : movies) {
                appender.write(movie.toText());
                appender.newLine();
            }
        }
    }

    @Override
    public void updateAll(ArrayList<Movie> movies) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (Movie movie : movies) {
                writer.write(movie.toText());
                writer.newLine();
            }
        }
    }
}
