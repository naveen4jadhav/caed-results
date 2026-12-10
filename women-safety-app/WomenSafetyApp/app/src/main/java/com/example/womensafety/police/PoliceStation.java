package com.example.womensafety.police;

import androidx.annotation.Nullable;

/**
 * PoliceStation — one police station found near the user.
 * A simple "data class": it only holds values, and has no logic.
 */
public class PoliceStation {

    public final String name;
    public final double latitude;
    public final double longitude;
    /** Straight-line distance from the user, in kilometres. */
    public final double distanceKm;
    /** Phone number, or null if OpenStreetMap does not have one. */
    @Nullable
    public final String phone;

    public PoliceStation(String name, double latitude, double longitude,
                         double distanceKm, @Nullable String phone) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.distanceKm = distanceKm;
        this.phone = phone;
    }
}
