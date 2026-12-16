package com.cinema.model;

import com.cinema.enums.PaymentStatus;
import java.time.LocalDateTime;

public class Payment {
    private String paymentId;
    private String bookingId;
    private double amount;
    private PaymentStatus paymentStatus;
    private LocalDateTime paymentDateTime;

    public Payment(String paymentId, String bookingId, double amount,
            PaymentStatus paymentStatus, LocalDateTime paymentDateTime) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentStatus = paymentStatus;
        this.paymentDateTime = paymentDateTime;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public LocalDateTime getPaymentDateTime() {
        return paymentDateTime;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    // Returns this Payment as one line to be stored in a text file
    public String toText() {
        return paymentId + "|" + bookingId + "|" + amount + "|" +
                paymentStatus + "|" + paymentDateTime;
    }
}
