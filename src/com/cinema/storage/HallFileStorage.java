package com.cinema.storage;

import com.cinema.model.Hall;
import com.cinema.model.Seat;
import java.io.*;
import java.util.ArrayList;

public class HallFileStorage implements FileStorable<Hall> {
    private final String path = "data/halls.txt";

    @Override
    public void save(Hall item) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(path, true))) {
            appender.write(item.toText());
            appender.newLine();
        }
    }

    @Override
    public ArrayList<Hall> loadAll() throws IOException {
        ArrayList<Hall> halls = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty())
                    continue;
                String[] a = line.split("\\|", -1);
                ArrayList<Seat> seats = new ArrayList<>();
                if (!a[2].isEmpty()) {
                    String[] seatRecords = a[2].split(";");
                    for (String seatRecord : seatRecords) {
                        String[] s = seatRecord.split(",", -1);
                        seats.add(new Seat(s[0], s[1], s[2], Integer.parseInt(s[3])));
                    }
                }
                halls.add(new Hall(a[0], a[1], seats));
            }
        }
        return halls;
    }

    @Override
    public void saveAll(ArrayList<Hall> halls) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(path, true))) {
            for (Hall hall : halls) {
                appender.write(hall.toText());
                appender.newLine();
            }
        }
    }

    @Override
    public void updateAll(ArrayList<Hall> halls) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (Hall hall : halls) {
                writer.write(hall.toText());
                writer.newLine();
            }
        }
    }
}
