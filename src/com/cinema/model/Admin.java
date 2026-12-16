package com.cinema.model;

// administrator can manage cinema information
public class Admin extends User {
    public Admin(String userId, String username, String password, String fullName, String email) {
        super(userId, username, password, fullName, email);
    }

    @Override
    public String toText() {
        return "ADMIN|" + getUserId() + "|" + getUsername() + "|" +
                getPassword() + "|" + getFullName() + "|" + getEmail();
    }
}
