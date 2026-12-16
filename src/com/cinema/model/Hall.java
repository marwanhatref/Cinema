package com.cinema.model;

import java.util.ArrayList;

public class Hall {
    private String hallId;
    private String name;
    private ArrayList<Seat> seats;

    public Hall(String hallId, String name, ArrayList<Seat> seats) {
        this.hallId = hallId;
        this.name = name;
        this.seats = new ArrayList<>(seats);
    }

    public String getHallId() {
        return hallId;
    }

    public String getName() {
        return name;
    }

    public ArrayList<Seat> getSeats() {
        return new ArrayList<>(seats);
    }

    public int getCapacity() {
        return seats.size();
    }

    public void setName(String name) {
        this.name = name;
    }

    // Stores the hall and all its seats
    public String toText() {
        ArrayList<String> seatTexts = new ArrayList<>();
        for (Seat seat : seats) {
            seatTexts.add(seat.toText());
        }
        return hallId + "|" + name + "|" + String.join(";", seatTexts);
    }
}
