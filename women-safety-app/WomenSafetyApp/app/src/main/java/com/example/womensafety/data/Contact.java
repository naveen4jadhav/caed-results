package com.example.womensafety.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Contact — ONE emergency contact (a trusted person).
 *
 * @Entity tells Room: "make a database TABLE from this class".
 * Each object of this class is one ROW in the table "contacts".
 *
 *   contacts table
 *   +----+--------------+---------------+
 *   | id | name         | phone         |
 *   +----+--------------+---------------+
 *   | 1  | Amma         | +919876543210 |
 *   | 2  | Priya        | 9123456780    |
 *   +----+--------------+---------------+
 */
@Entity(tableName = "contacts")
public class Contact {

    /** Unique number for each contact. autoGenerate = Room gives 1, 2, 3 ... by itself. */
    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    private String name;

    @NonNull
    private String phone;

    public Contact(@NonNull String name, @NonNull String phone) {
        this.name = name;
        this.phone = phone;
    }

    // ---- Getters and setters (Room uses these to read and write each column) ----

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    public void setName(@NonNull String name) {
        this.name = name;
    }

    @NonNull
    public String getPhone() {
        return phone;
    }

    public void setPhone(@NonNull String phone) {
        this.phone = phone;
    }
}
