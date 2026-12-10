package com.example.womensafety.extras;

/**
 * ShakeDetector — decides if the phone was SHAKEN, from accelerometer numbers (Week 5).
 *
 * The accelerometer measures how hard the phone is pushed in 3 directions (x, y, z),
 * in m/s². A phone lying still measures only gravity: about 9.8 m/s², which is "1 g".
 * A strong shake measures much more, for example 3 g.
 *
 * Our rule for a "shake gesture":
 *   - one SHAKE   = the force goes above 2.7 g
 *   - a GESTURE   = 3 shakes within 1.5 seconds
 * Needing 3 strong shakes stops normal walking or a dropped phone from starting an SOS.
 *
 * This class uses only plain Java, so we can test it on the computer (ShakeDetectorTest).
 * ShakeSensor connects it to the real sensor.
 */
public class ShakeDetector {

    /** Earth's gravity in m/s². */
    private static final double EARTH_GRAVITY = 9.80665;

    /** How strong one shake must be, in g. (1 g = phone lying still.) */
    public static final double SHAKE_THRESHOLD_G = 2.7;

    /** How many shakes make one gesture. */
    public static final int SHAKES_NEEDED = 3;

    /** All the shakes must happen within this time. */
    public static final long GESTURE_WINDOW_MS = 1500;

    /** Readings closer than this belong to the SAME shake (one movement gives many readings). */
    public static final long MIN_TIME_BETWEEN_SHAKES_MS = 200;

    private int shakeCount = 0;
    private long firstShakeTime = 0;
    private long lastShakeTime = 0;

    /**
     * Give it every accelerometer reading.
     *
     * @return true when a full shake gesture has just happened.
     */
    public boolean onSensorValues(float x, float y, float z, long nowMillis) {
        // The total force, whichever way the phone moves (3D Pythagoras), in g.
        double gForce = Math.sqrt(x * x + y * y + z * z) / EARTH_GRAVITY;

        if (gForce < SHAKE_THRESHOLD_G) {
            return false; // not strong enough
        }
        if (shakeCount > 0 && nowMillis - lastShakeTime < MIN_TIME_BETWEEN_SHAKES_MS) {
            return false; // still the same shake movement
        }
        if (shakeCount == 0 || nowMillis - firstShakeTime > GESTURE_WINDOW_MS) {
            // Start counting again.
            shakeCount = 0;
            firstShakeTime = nowMillis;
        }

        shakeCount++;
        lastShakeTime = nowMillis;

        if (shakeCount >= SHAKES_NEEDED) {
            shakeCount = 0; // ready for the next gesture
            return true;
        }
        return false;
    }
}
