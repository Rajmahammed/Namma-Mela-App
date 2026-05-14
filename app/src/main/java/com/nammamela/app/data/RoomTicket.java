package com.nammamela.app.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.nammamela.app.DramaShow;
import com.nammamela.app.Ticket;

@Entity(tableName = "tickets")
public class RoomTicket {
    @PrimaryKey
    @NonNull
    public String id;
    public int showId;
    public String seats;
    public int totalAmount;
    public String bookingTime;
    public long createdAt;

    public RoomTicket() {
    }

    public RoomTicket(@NonNull String id, int showId, String seats, int totalAmount, String bookingTime, long createdAt) {
        this.id = id;
        this.showId = showId;
        this.seats = seats;
        this.totalAmount = totalAmount;
        this.bookingTime = bookingTime;
        this.createdAt = createdAt;
    }

    public Ticket toTicket(DramaShow show) {
        return new Ticket(id, show, SeatUtils.toSeatSet(seats), totalAmount, bookingTime);
    }

    public static RoomTicket from(Ticket ticket, int showId) {
        return new RoomTicket(
                ticket.getId(),
                showId,
                SeatUtils.toSeatText(ticket.getSeats()),
                ticket.getTotalAmount(),
                ticket.getBookingTime(),
                System.currentTimeMillis()
        );
    }
}