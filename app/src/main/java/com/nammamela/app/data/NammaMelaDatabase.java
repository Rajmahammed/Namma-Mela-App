package com.nammamela.app.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {RoomDramaShow.class, RoomApplauseComment.class, RoomTicket.class}, version = 1, exportSchema = false)
public abstract class NammaMelaDatabase extends RoomDatabase {
    public abstract NammaMelaDao dao();

    private static volatile NammaMelaDatabase instance;

    public static NammaMelaDatabase getDatabase(Context context) {
        if (instance == null) {
            synchronized (NammaMelaDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            NammaMelaDatabase.class,
                            "namma_mela_database"
                    ).build();
                }
            }
        }
        return instance;
    }
}