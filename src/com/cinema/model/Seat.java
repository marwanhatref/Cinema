package com.cinema.model;

// A physical seat belongs to a hall
public class Seat {
    private String seatId;
    private String hallId;
    private String row;
    private int number;

    public Seat(String seatId, String hallId, String row, int number) {
        this.seatId = seatId;
        this.hallId = hallId;
        this.row = row;
        this.number = number;
    }

    public String getSeatId() {
        return seatId;
    }

    public String getHallId() {
        return hallId;
    }

    public String getRow() {
        return row;
    }

    public int getNumber() {
        return number;
    }

    // Returns this Seat as one part of its Hall's stored text.
    public String toText() {
        return seatId + "," + hallId + "," + row + "," + number;
    }
}
