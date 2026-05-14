package com.nammamela.app.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.nammamela.app.ApplauseComment;

@Entity(tableName = "applause")
public class RoomApplauseComment {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String author;
    public String village;
    public String message;
    public int rating;

    public RoomApplauseComment() {
    }

    public RoomApplauseComment(long id, String author, String village, String message, int rating) {
        this.id = id;
        this.author = author;
        this.village = village;
        this.message = message;
        this.rating = rating;
    }

    public ApplauseComment toApplauseComment() {
        return new ApplauseComment(author, village, message, rating);
    }

    public static RoomApplauseComment from(ApplauseComment comment) {
        return new RoomApplauseComment(0, comment.getAuthor(), comment.getVillage(), comment.getMessage(), comment.getRating());
    }
}