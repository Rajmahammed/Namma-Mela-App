package com.nammamela.app.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.nammamela.app.DramaShow;

@Entity(tableName = "shows")
public class RoomDramaShow {
    @PrimaryKey
    public int id;
    public String title;
    public String troupe;
    public String village;
    public String date;
    public String language;
    public int price;
    public String description;
    public String bookedSeats;

    public RoomDramaShow() {
    }

    public RoomDramaShow(int id, String title, String troupe, String village, String date, String language, int price, String description, String bookedSeats) {
        this.id = id;
        this.title = title;
        this.troupe = troupe;
        this.village = village;
        this.date = date;
        this.language = language;
        this.price = price;
        this.description = description;
        this.bookedSeats = bookedSeats;
    }

    public DramaShow toDramaShow() {
        return new DramaShow(id, title, troupe, village, date, language, price, description, SeatUtils.toSeatSet(bookedSeats));
    }

    public static RoomDramaShow from(DramaShow show) {
        return new RoomDramaShow(
                show.getId(),
                show.getTitle(),
                show.getTroupe(),
                show.getVillage(),
                show.getDate(),
                show.getLanguage(),
                show.getPrice(),
                show.getDescription(),
                SeatUtils.toSeatText(show.getBookedSeats())
        );
    }
}