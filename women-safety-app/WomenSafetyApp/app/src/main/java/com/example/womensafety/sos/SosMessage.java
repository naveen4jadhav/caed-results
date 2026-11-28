package com.example.womensafety.sos;

import java.util.Locale;

/**
 * SosMessage — builds the text of the SOS SMS.
 *
 * Example of the message the contacts receive (a location in Raichur, Karnataka):
 *   EMERGENCY! I need help. My location: https://maps.google.com/?q=16.200829,77.362289
 *   - Sent by Women Safety app
 *
 * When the contact taps the link, Google Maps opens and shows the exact place.
 *
 * This class uses only plain Java (no Android classes), so we can test it
 * on the computer with JUnit (see SosMessageTest).
 */
public final class SosMessage {

    private static final String START = "EMERGENCY! I need help. ";
    private static final String END = " - Sent by Women Safety app";

    private SosMessage() {
        // Only static methods: no objects needed.
    }

    /**
     * Makes a Google Maps link for a latitude and longitude.
     *
     * Locale.US makes sure the decimal point is a DOT (16.20). In some languages
     * (for example German or French) the number would be written with a comma
     * (16,20), which would break the link.
     * "%.6f" means: a decimal number with 6 digits after the point (accurate to about 10 cm).
     */
    public static String mapsLink(double latitude, double longitude) {
        return String.format(Locale.US, "https://maps.google.com/?q=%.6f,%.6f", latitude, longitude);
    }

    /** The SOS message WITH the location link. */
    public static String withLocation(double latitude, double longitude) {
        return START + "My location: " + mapsLink(latitude, longitude) + END;
    }

    /** The SOS message when the location could not be found (GPS off, indoors, etc.). */
    public static String withoutLocation() {
        return START + "My location is not available. Please call me now." + END;
    }

    // ===================== Week 4: live location messages =====================

    /** First message when live sharing starts. */
    public static String liveStarted(double latitude, double longitude, int minutes) {
        return "I am sharing my live location with you for " + minutes + " minutes. Now here: "
                + mapsLink(latitude, longitude) + END;
    }

    /** First message when live sharing starts but the location is not found yet. */
    public static String liveStartedWithoutLocation(int minutes) {
        return "I am sharing my live location with you for " + minutes
                + " minutes. My location is not available yet." + END;
    }

    /** Sent every few minutes while sharing. time is for example "10:52 PM". */
    public static String liveUpdate(double latitude, double longitude, String time) {
        return "Live location update (" + time + "): " + mapsLink(latitude, longitude) + END;
    }

    /** Last message, when sharing stops. */
    public static String liveStopped() {
        return "I have stopped sharing my live location." + END;
    }
}
