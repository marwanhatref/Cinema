package com.cinema.storage;

import com.cinema.model.Payment;
import com.cinema.enums.PaymentStatus;
import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class PaymentFileStorage implements FileStorable<Payment> {
    private final String path = "data/payments.txt";

    @Override
    public void save(Payment item) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(path, true))) {
            appender.write(item.toText());
            appender.newLine();
        }
    }

    @Override
    public ArrayList<Payment> loadAll() throws IOException {
        ArrayList<Payment> payments = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty())
                    continue;
                String[] a = line.split("\\|", -1);
                payments.add(new Payment(a[0], a[1], Double.parseDouble(a[2]),
                        PaymentStatus.valueOf(a[3]), LocalDateTime.parse(a[4])));
            }
        }
        return payments;
    }

    @Override
    public void saveAll(ArrayList<Payment> payments) throws IOException {
        try (BufferedWriter appender = new BufferedWriter(new FileWriter(path, true))) {
            for (Payment payment : payments) {
                appender.write(payment.toText());
                appender.newLine();
            }
        }
    }

    @Override
    public void updateAll(ArrayList<Payment> payments) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (Payment payment : payments) {
                writer.write(payment.toText());
                writer.newLine();
            }
        }
    }
}
