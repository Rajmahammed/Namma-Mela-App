package com.nammamela.app;

import java.util.Set;

public class Ticket {
    private final String id;
    private final DramaShow show;
    private final Set<String> seats;
    private final int totalAmount;
    private final String bookingTime;

    public Ticket(String id, DramaShow show, Set<String> seats, int totalAmount, String bookingTime) {
        this.id = id;
        this.show = show;
        this.seats = seats;
        this.totalAmount = totalAmount;
        this.bookingTime = bookingTime;
    }

    public String getId() { return id; }
    public DramaShow getShow() { return show; }
    public Set<String> getSeats() { return seats; }
    public int getTotalAmount() { return totalAmount; }
    public String getBookingTime() { return bookingTime; }
}
