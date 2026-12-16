package com.cinema.service;

import com.cinema.enums.PaymentStatus;
import com.cinema.model.Payment;
import com.cinema.storage.PaymentFileStorage;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class PaymentService {
    private ArrayList<Payment> payments;
    private PaymentFileStorage storage;
    private HashMap<String, Integer> pendingOtps;
    private Random random;

    public PaymentService() throws IOException {
        storage = new PaymentFileStorage();
        payments = storage.loadAll();
        pendingOtps = new HashMap<>();
        random = new Random();
    }

    // Returns a OTP
    public int generateOtp(String bookingId) {
        int otp = 100 + random.nextInt(900);
        pendingOtps.put(bookingId, otp);
        return otp;
    }

    // Payment record is saved whether the attempt succeeds fails
    public boolean verifyOtp(String bookingId, double amount, int enteredOtp) {
        Integer correctOtp = pendingOtps.remove(bookingId);
        if (correctOtp == null)
            return false;
        boolean successful = correctOtp == enteredOtp;
        Payment payment = new Payment("P" + getNextId(), bookingId, amount,
                successful ? PaymentStatus.PAID : PaymentStatus.FAILED, LocalDateTime.now());
        try {
            storage.save(payment);
            payments.add(payment);
            return successful;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean refundPayment(String bookingId) {
        Payment payment = getPaymentByBookingId(bookingId);
        if (payment == null || payment.getPaymentStatus() != PaymentStatus.PAID)
            return false;
        payment.setPaymentStatus(PaymentStatus.REFUNDED);
        return saveChanges();
    }

    public Payment getPaymentByBookingId(String bookingId) {
        for (Payment payment : payments)
            if (payment.getBookingId().equals(bookingId))
                return payment;
        return null;
    }

    public ArrayList<Payment> getAllPayments() {
        return new ArrayList<>(payments);
    }

    private boolean saveChanges() {
        try {
            storage.updateAll(payments);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private int getNextId() {
        int max = 0;
        for (Payment payment : payments) {
            try {
                max = Math.max(max, Integer.parseInt(payment.getPaymentId().substring(1)));
            } catch (NumberFormatException e) {
            }
        }
        return max + 1;
    }
}
