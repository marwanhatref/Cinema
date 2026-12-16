package com.cinema.service;

import com.cinema.model.Hall;
import com.cinema.model.Seat;
import com.cinema.storage.HallFileStorage;
import java.io.IOException;
import java.util.ArrayList;

public class HallService {
    private ArrayList<Hall> halls;
    private HallFileStorage storage;

    public HallService() throws IOException {
        storage = new HallFileStorage();
        halls = storage.loadAll();
    }

    // Creates seats
    public boolean addHall(String name, int rows, int seatsPerRow) {
        if (rows <= 0 || seatsPerRow <= 0)
            return false;
        String hallId = "H" + getNextId();
        ArrayList<Seat> seats = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            String row = String.valueOf((char) ('A' + r));
            for (int n = 1; n <= seatsPerRow; n++) {
                String seatId = hallId + "-" + row + n;
                seats.add(new Seat(seatId, hallId, row, n));
            }
        }
        Hall hall = new Hall(hallId, name, seats);
        try {
            storage.save(hall);
            halls.add(hall);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateHallName(String hallId, String name) {
        Hall hall = getHallById(hallId);
        if (hall == null)
            return false;
        hall.setName(name);
        return saveChanges();
    }

    public boolean deleteHall(String hallId) {
        Hall hall = getHallById(hallId);
        if (hall == null)
            return false;
        halls.remove(hall);
        return saveChanges();
    }

    public Hall getHallById(String hallId) {
        for (Hall hall : halls)
            if (hall.getHallId().equals(hallId))
                return hall;
        return null;
    }

    public ArrayList<Hall> getAllHalls() {
        return new ArrayList<>(halls);
    }

    private boolean saveChanges() {
        try {
            storage.updateAll(halls);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private int getNextId() {
        int max = 0;
        for (Hall hall : halls) {
            try {
                max = Math.max(max, Integer.parseInt(hall.getHallId().substring(1)));
            } catch (NumberFormatException e) {
            }
        }
        return max + 1;
    }
}
