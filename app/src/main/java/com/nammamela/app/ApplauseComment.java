package com.nammamela.app;

public class ApplauseComment {
    private final String author;
    private final String village;
    private final String message;
    private final int rating;

    public ApplauseComment(String author, String village, String message, int rating) {
        this.author = author;
        this.village = village;
        this.message = message;
        this.rating = rating;
    }

    public String getAuthor() { return author; }
    public String getVillage() { return village; }
    public String getMessage() { return message; }
    public int getRating() { return rating; }
}
