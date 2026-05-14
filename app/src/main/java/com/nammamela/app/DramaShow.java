package com.nammamela.app;

import java.util.Set;

public class DramaShow {
    private final int id;
    private final String title;
    private final String troupe;
    private final String village;
    private final String date;
    private final String language;
    private final int price;
    private final String description;
    private final Set<String> bookedSeats;

    public DramaShow(int id, String title, String troupe, String village, String date, String language, int price, String description, Set<String> bookedSeats) {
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

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getTroupe() { return troupe; }
    public String getVillage() { return village; }
    public String getDate() { return date; }
    public String getLanguage() { return language; }
    public int getPrice() { return price; }
    public String getDescription() { return description; }
    public Set<String> getBookedSeats() { return bookedSeats; }
}
