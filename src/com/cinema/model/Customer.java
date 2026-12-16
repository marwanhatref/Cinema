package com.cinema.model;

// A customer can browse shows, make bookings and view tickets
public class Customer extends User {
    public Customer(String userId, String username, String password, String fullName, String email) {
        super(userId, username, password, fullName, email);
    }

    @Override
    public String toText() {
        return "CUSTOMER|" + getUserId() + "|" + getUsername() + "|" +
                getPassword() + "|" + getFullName() + "|" + getEmail();
    }
}
