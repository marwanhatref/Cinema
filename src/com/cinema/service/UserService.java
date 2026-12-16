package com.cinema.service;

import com.cinema.model.User;
import com.cinema.model.Customer;
import com.cinema.storage.UserFileStorage;
import java.io.IOException;
import java.util.ArrayList;

public class UserService {
    private ArrayList<User> users;
    private UserFileStorage storage;

    public UserService() throws IOException {
        storage = new UserFileStorage();
        users = storage.loadAll();
    }

    public User login(String username, String password) {
        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password))
                return user;
        }
        return null;
    }

    public boolean registerCustomer(String username, String password, String fullName, String email) {
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username))
                return false;
        }
        String id = "C" + getNextId();
        Customer customer = new Customer(id, username, password, fullName, email);
        try {
            storage.save(customer);
            users.add(customer);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    // Updates editable profile fields while preserving the user's ID and role
    public boolean updateProfile(String userId, String fullName, String email, String password) {
        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                user.setFullName(fullName);
                user.setEmail(email);
                if (password != null && !password.isBlank())
                    user.setPassword(password);
                try {
                    storage.updateAll(users);
                    return true;
                } catch (IOException e) {
                    e.printStackTrace();
                    return false;
                }
            }
        }
        return false;
    }

    private int getNextId() {
        int max = 0;
        for (User user : users) {
            String id = user.getUserId().substring(1);
            try {
                max = Math.max(max, Integer.parseInt(id));
            } catch (NumberFormatException e) {
            }
        }
        return max + 1;
    }
}
