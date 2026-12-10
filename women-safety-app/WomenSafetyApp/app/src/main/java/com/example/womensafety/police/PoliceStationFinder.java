package com.example.womensafety.police;

import android.content.Context;
import android.util.Log;

import androidx.core.content.ContextCompat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * PoliceStationFinder — asks OpenStreetMap for police stations near a place.
 *
 * OpenStreetMap (openstreetmap.org) is a free map of the world, made by volunteers,
 * like Wikipedia for maps. Its "Overpass API" lets apps search it, for free, without
 * an API key. (Google's Places API needs a key and a billing account.)
 *
 * Internet work is slow and must NOT run on the main thread, so it runs on a
 * background thread, and the answer comes back through a callback.
 */
public class PoliceStationFinder {

    private static final String TAG = "PoliceStationFinder";

    /** The free OpenStreetMap search service. */
    private static final String OVERPASS_URL = "https://overpass-api.de/api/interpreter";

    /** Search within 10 km (10,000 metres) of the user. */
    public static final int SEARCH_RADIUS_METRES = 10_000;

    /** The answer: either a list of stations, or an error. Delivered on the main thread. */
    public interface Callback {
        void onStationsFound(List<PoliceStation> stations);

        void onError();
    }

    private final Context appContext;
    private final ExecutorService networkExecutor = Executors.newSingleThreadExecutor();

    public PoliceStationFinder(Context context) {
        appContext = context.getApplicationContext();
    }

    /** Starts the search. The result arrives later in the callback. */
    public void findNear(double latitude, double longitude, Callback callback) {
        networkExecutor.execute(() -> {
            // ---- BACKGROUND thread ----
            List<PoliceStation> stations = null;
            try {
                String json = download(buildQuery(latitude, longitude));
                stations = OverpassParser.parse(json, latitude, longitude);
            } catch (Exception e) {
                // No internet, server busy, bad answer ... we show a friendly message instead.
                Log.e(TAG, "Police station search failed", e);
            }

            // ---- back to the MAIN thread ----
            List<PoliceStation> result = stations;
            ContextCompat.getMainExecutor(appContext).execute(() -> {
                if (result != null) {
                    callback.onStationsFound(result);
                } else {
                    callback.onError();
                }
            });
        });
    }

    /**
     * The search, written in the "Overpass QL" language. It means:
     * "find every point (node) or building (way) tagged amenity=police
     *  within 10 km of this place, and give me its centre and tags, as JSON".
     */
    static String buildQuery(double latitude, double longitude) {
        String around = String.format(Locale.US, "(around:%d,%.6f,%.6f)",
                SEARCH_RADIUS_METRES, latitude, longitude);
        return "[out:json][timeout:25];"
                + "(node[\"amenity\"=\"police\"]" + around + ";"
                + "way[\"amenity\"=\"police\"]" + around + ";);"
                + "out center tags;";
    }

    /** Sends the query to the server with an HTTP POST and returns the answer text. */
    private static String download(String query) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(OVERPASS_URL).openConnection();
        try {
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(15_000); // give up connecting after 15 seconds
            connection.setReadTimeout(30_000);    // give up waiting for the answer after 30 s
            connection.setDoOutput(true);
            // OpenStreetMap asks every app to say who it is.
            connection.setRequestProperty("User-Agent", "WomenSafetyStudentApp/1.0");
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

            // Send: data=<the query>
            byte[] body = ("data=" + URLEncoder.encode(query, "UTF-8")).getBytes(StandardCharsets.UTF_8);
            try (OutputStream out = connection.getOutputStream()) {
                out.write(body);
            }

            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IOException("Server answered " + connection.getResponseCode());
            }

            // Read the answer line by line.
            StringBuilder answer = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    answer.append(line);
                }
            }
            return answer.toString();
        } finally {
            connection.disconnect();
        }
    }
}
