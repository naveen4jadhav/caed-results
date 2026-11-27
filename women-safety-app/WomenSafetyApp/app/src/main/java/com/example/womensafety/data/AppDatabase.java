package com.example.womensafety.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AppDatabase — the app's database (one file saved inside the phone).
 *
 * entities = the tables in this database (only "contacts" for now).
 * version  = increase this number if you change a table later.
 */
@Database(entities = {Contact.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    /** Room creates the code for this method. We use it to get the DAO. */
    public abstract ContactDao contactDao();

    // The ONE database object for the whole app. "volatile" makes it safe
    // when two threads ask for it at the same time.
    private static volatile AppDatabase instance;

    /**
     * Database work can be slow, so Android does NOT allow it on the main
     * (screen) thread. We give that work to this background worker instead.
     */
    public static final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();

    /**
     * Returns the database. It is created only the first time this is called
     * (this pattern is called a "Singleton": only one object is ever made).
     */
    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "women_safety.db")   // the database file name
                            .build();
                }
            }
        }
        return instance;
    }
}
