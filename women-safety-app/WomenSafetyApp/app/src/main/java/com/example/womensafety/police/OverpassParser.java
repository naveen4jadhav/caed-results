package com.example.womensafety.police;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * OverpassParser — turns the JSON answer from OpenStreetMap into PoliceStation objects.
 *
 * The answer looks like this (shortened):
 *
 *   { "elements": [
 *       { "type": "node", "lat": 16.20, "lon": 77.36,
 *         "tags": { "amenity": "police", "name": "Example Police Station", "phone": "..." } },
 *       { "type": "way", "center": { "lat": 16.21, "lon": 77.35 },
 *         "tags": { "amenity": "police", "name": "..." } }
 *   ] }
 *
 * A "node" is one point on the map. A "way" is a shape (for example a building outline),
 * so we use its "center" point.
 */
public final class OverpassParser {

    /** The name we show when OpenStreetMap has no name for a station. */
    static final String UNKNOWN_NAME = "Police Station";

    private OverpassParser() {
    }

    /**
     * Reads the JSON text and returns the stations, nearest first.
     *
     * @param json    the text received from OpenStreetMap
     * @param userLat the user's latitude (to work out each distance)
     * @param userLng the user's longitude
     */
    public static List<PoliceStation> parse(String json, double userLat, double userLng)
            throws JSONException {
        JSONArray elements = new JSONObject(json).getJSONArray("elements");
        List<PoliceStation> stations = new ArrayList<>();

        for (int i = 0; i < elements.length(); i++) {
            JSONObject element = elements.getJSONObject(i);

            // 1. Where is it? A node has lat/lon, a way has center.lat/center.lon.
            JSONObject point = element.has("center") ? element.getJSONObject("center") : element;
            if (!point.has("lat") || !point.has("lon")) {
                continue; // no position: skip it
            }
            double lat = point.getDouble("lat");
            double lng = point.getDouble("lon");

            // 2. Name and phone are inside "tags".
            JSONObject tags = element.optJSONObject("tags");
            String name = UNKNOWN_NAME;
            String phone = null;
            if (tags != null) {
                // Prefer the English name. Many places in Karnataka also have a Kannada name.
                name = firstNonEmpty(tags.optString("name:en"), tags.optString("name"), UNKNOWN_NAME);
                phone = firstNonEmpty(tags.optString("phone"), tags.optString("contact:phone"), null);
            }

            double distance = GeoUtils.distanceKm(userLat, userLng, lat, lng);
            stations.add(new PoliceStation(name, lat, lng, distance, phone));
        }

        // 3. Sort: nearest station first.
        Collections.sort(stations, Comparator.comparingDouble(station -> station.distanceKm));
        return stations;
    }

    /** Returns the first text that is not empty, or the fallback. */
    private static String firstNonEmpty(String first, String second, String fallback) {
        if (first != null && !first.trim().isEmpty()) {
            return first.trim();
        }
        if (second != null && !second.trim().isEmpty()) {
            return second.trim();
        }
        return fallback;
    }
}
