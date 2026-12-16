package com.cinema.storage;

import com.cinema.model.User;
import com.cinema.model.Admin;
import com.cinema.model.Customer;
import java.io.*;
import java.util.ArrayList;

public class UserFileStorage implements FileStorable<User> {
    private final String path = "data/users.txt";

    @Override
    public void save(User item) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(path, true))) {
            appender.write(item.toText());
            appender.newLine();
        }
    }

    @Override
    public ArrayList<User> loadAll() throws IOException {
        ArrayList<User> users = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty())
                    continue;
                String[] a = line.split("\\|", -1);
                if (a[0].equals("ADMIN")) {
                    users.add(new Admin(a[1], a[2], a[3], a[4], a[5]));
                } else if (a[0].equals("CUSTOMER")) {
                    users.add(new Customer(a[1], a[2], a[3], a[4], a[5]));
                }
            }
        }
        return users;
    }

    @Override
    public void saveAll(ArrayList<User> users) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(path, true))) {
            for (User user : users) {
                appender.write(user.toText());
                appender.newLine();
            }
        }
    }

    @Override
    public void updateAll(ArrayList<User> users) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (User user : users) {
                writer.write(user.toText());
                writer.newLine();
            }
        }
    }
}
