package com.example.womensafety.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * ContactDao — DAO means "Data Access Object".
 *
 * This interface lists everything we can DO with the contacts table:
 * add, change, delete and read. We only write the method names and
 * annotations. Room writes the real code for us when the app is built.
 */
@Dao
public interface ContactDao {

    /** Adds a new contact (a new row). */
    @Insert
    void insert(Contact contact);

    /** Saves changes to an existing contact (matched by its id). */
    @Update
    void update(Contact contact);

    /** Deletes a contact (matched by its id). */
    @Delete
    void delete(Contact contact);

    /**
     * Gets all contacts, sorted A to Z by name.
     * LiveData = the list is "live": when a contact is added or deleted,
     * Room sends the new list to the screen automatically.
     */
    @Query("SELECT * FROM contacts ORDER BY name COLLATE NOCASE ASC")
    LiveData<List<Contact>> getAllContacts();

    /** Gets one contact by its id (used when editing a contact). */
    @Query("SELECT * FROM contacts WHERE id = :contactId")
    LiveData<Contact> getContactById(int contactId);

    /**
     * Week 3: gets all contacts as a plain list (not LiveData).
     * Used when sending the SOS. It MUST be called on a background thread.
     */
    @Query("SELECT * FROM contacts ORDER BY name COLLATE NOCASE ASC")
    List<Contact> getAllContactsNow();

    /** Counts how many contacts are saved (shown on the Home screen). */
    @Query("SELECT COUNT(*) FROM contacts")
    LiveData<Integer> getContactCount();
}
