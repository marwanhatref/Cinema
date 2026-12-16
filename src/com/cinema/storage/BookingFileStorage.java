package com.cinema.storage;

import com.cinema.model.Booking;
import com.cinema.enums.BookingStatus;
import java.util.ArrayList;
import java.util.Arrays;
import java.io.*;
import java.time.LocalDateTime;

public class BookingFileStorage implements FileStorable<Booking> {
    private final String filePath = "data/bookings.txt";

    @Override
    // saves(adds) one Booking to the file
    public void save(Booking item) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(filePath, true))) {
            appender.write(item.toText()); // true arg makes the writer append not overwrite
            appender.newLine();
        }
    }

    @Override
    // loads all Booking objects from the file and returns the list of all Bookings
    public ArrayList<Booking> loadAll() throws IOException {
        ArrayList<Booking> bookings = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) { // for each line till we reach the end of file
                String[] attributes = line.split("\\|"); // turn the '|' separated attributes to an array
                // if it is an empty line break
                if (attributes.length == 1)
                    break;
                Booking b = new Booking(attributes[0], attributes[1], attributes[2],
                        new ArrayList<>(Arrays.asList(attributes[3].split(","))),
                        BookingStatus.valueOf(attributes[4]),
                        LocalDateTime.parse(attributes[5]));
                bookings.add(b); // add to the bookings List
            }
        }
        return bookings;
    }

    @Override
    // saves(adds) a list of Bookings
    public void saveAll(ArrayList<Booking> bookings) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(filePath, true))) {
            for (Booking booking : bookings) {
                appender.write(booking.toText());
                appender.newLine();
            }
        }
        return;
    }

    @Override
    // overwrites the current in file Bookings with the passed ArrayList
    public void updateAll(ArrayList<Booking> bookings) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Booking booking : bookings) {
                writer.write(booking.toText());
                writer.newLine();
            }
        }
        return;
    }
}
