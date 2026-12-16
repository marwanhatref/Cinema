package com.cinema.storage;

import com.cinema.model.Show;
import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class ShowFileStorage implements FileStorable<Show> {
    private final String path = "data/shows.txt";

    @Override
    public void save(Show item) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(path, true))) {
            appender.write(item.toText());
            appender.newLine();
        }
    }

    @Override
    public ArrayList<Show> loadAll() throws IOException {
        ArrayList<Show> shows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty())
                    continue;
                String[] a = line.split("\\|", -1);
                shows.add(new Show(a[0], a[1], a[2], LocalDateTime.parse(a[3]), Double.parseDouble(a[4])));
            }
        }
        return shows;
    }

    @Override
    public void saveAll(ArrayList<Show> shows) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(path, true))) {
            for (Show show : shows) {
                appender.write(show.toText());
                appender.newLine();
            }
        }
    }

    @Override
    public void updateAll(ArrayList<Show> shows) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (Show show : shows) {
                writer.write(show.toText());
                writer.newLine();
            }
        }
    }
}
