package com.nammamela.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import kotlinx.coroutines.flow.Flow;

@Dao
public interface NammaMelaDao {
    @Query("SELECT COUNT(*) FROM shows")
    int showCount();

    @Query("SELECT COUNT(*) FROM applause")
    int applauseCount();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertShows(List<RoomDramaShow> shows);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertShow(RoomDramaShow show);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertApplause(List<RoomApplauseComment> comments);

    @Insert
    void insertApplauseComment(RoomApplauseComment comment);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertTicket(RoomTicket ticket);

    @Query("UPDATE shows SET bookedSeats = :bookedSeats WHERE id = :showId")
    void updateBookedSeats(int showId, String bookedSeats);

    @Query("DELETE FROM shows WHERE id = :showId")
    void deleteShow(int showId);

    @Query("DELETE FROM tickets WHERE showId = :showId")
    void deleteTicketsForShow(int showId);

    @Query("SELECT * FROM shows ORDER BY id ASC")
    Flow<List<RoomDramaShow>> observeShows();

    @Query("SELECT * FROM applause ORDER BY id ASC")
    Flow<List<RoomApplauseComment>> observeApplause();

    @Query("SELECT * FROM tickets ORDER BY createdAt DESC")
    Flow<List<RoomTicket>> observeTickets();
}