package com.example.womensafety.police;

import java.util.Locale;

/**
 * GeoUtils — maths for places on the Earth.
 * Plain Java only, so it can be tested on the computer (GeoUtilsTest).
 */
public final class GeoUtils {

    /** The average radius of the Earth, in kilometres. */
    private static final double EARTH_RADIUS_KM = 6371.0;

    private GeoUtils() {
    }

    /**
     * The straight-line ("as the crow flies") distance between two places, in km.
     *
     * The Earth is round, so we can't use the normal Pythagoras formula.
     * This is the "Haversine formula", which measures distance along a sphere.
     * (Roads are longer than the straight line, so driving distance is more.)
     */
    public static double distanceKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    /** Shows short distances in metres and longer ones in km: "850 m", "2.4 km". */
    public static String formatDistance(double km) {
        if (km < 1.0) {
            return Math.round(km * 1000) + " m";
        }
        return String.format(Locale.US, "%.1f km", km);
    }
}
