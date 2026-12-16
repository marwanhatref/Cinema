package com.cinema.storage;

import com.cinema.model.Ticket;
import com.cinema.enums.TicketStatus;
import java.io.*;
import java.util.ArrayList;

public class TicketFileStorage implements FileStorable<Ticket> {
    private final String path = "data/tickets.txt";

    @Override
    public void save(Ticket item) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(path, true))) {
            appender.write(item.toText());
            appender.newLine();
        }
    }

    @Override
    public ArrayList<Ticket> loadAll() throws IOException {
        ArrayList<Ticket> tickets = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty())
                    continue;
                String[] a = line.split("\\|", -1);
                tickets.add(new Ticket(a[0], a[1], a[2], a[3], a[4], TicketStatus.valueOf(a[5])));
            }
        }
        return tickets;
    }

    @Override
    public void saveAll(ArrayList<Ticket> tickets) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(path, true))) {
            for (Ticket ticket : tickets) {
                appender.write(ticket.toText());
                appender.newLine();
            }
        }
    }

    @Override
    public void updateAll(ArrayList<Ticket> tickets) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (Ticket ticket : tickets) {
                writer.write(ticket.toText());
                writer.newLine();
            }
        }
    }
}
