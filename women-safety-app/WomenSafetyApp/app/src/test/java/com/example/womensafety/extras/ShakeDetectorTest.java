package com.example.womensafety.extras;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * ShakeDetectorTest — checks the shake rule with made-up sensor numbers (Week 5).
 * Numbers are in m/s². 9.8 = phone lying still (1 g). 30 = a strong shake (about 3 g).
 */
public class ShakeDetectorTest {

    private static final float STILL = 9.8f;   // 1 g
    private static final float WALKING = 14f;  // about 1.4 g
    private static final float SHAKE = 30f;    // about 3.1 g

    @Test
    public void phoneLyingStill_neverTriggers() {
        ShakeDetector detector = new ShakeDetector();
        for (long t = 0; t < 10_000; t += 50) {
            assertFalse(detector.onSensorValues(0, 0, STILL, t));
        }
    }

    @Test
    public void walking_neverTriggers() {
        ShakeDetector detector = new ShakeDetector();
        for (long t = 0; t < 10_000; t += 50) {
            assertFalse(detector.onSensorValues(3, 4, WALKING, t));
        }
    }

    @Test
    public void threeStrongShakesQuickly_triggers() {
        ShakeDetector detector = new ShakeDetector();
        assertFalse(detector.onSensorValues(SHAKE, 0, 0, 0));
        assertFalse(detector.onSensorValues(-SHAKE, 0, 0, 400));
        assertTrue(detector.onSensorValues(SHAKE, 0, 0, 800));
    }

    @Test
    public void threeShakesTooSlow_doesNotTrigger() {
        ShakeDetector detector = new ShakeDetector();
        assertFalse(detector.onSensorValues(SHAKE, 0, 0, 0));
        assertFalse(detector.onSensorValues(SHAKE, 0, 0, 1000));
        assertFalse(detector.onSensorValues(SHAKE, 0, 0, 2000)); // first shake was 2 s ago
    }

    @Test
    public void manyReadingsOfOneMovement_countAsOneShake() {
        ShakeDetector detector = new ShakeDetector();
        // One movement gives several readings 50 ms apart: still only ONE shake.
        assertFalse(detector.onSensorValues(SHAKE, 0, 0, 0));
        assertFalse(detector.onSensorValues(SHAKE, 0, 0, 50));
        assertFalse(detector.onSensorValues(SHAKE, 0, 0, 100));
        assertFalse(detector.onSensorValues(SHAKE, 0, 0, 150));
    }

    @Test
    public void afterTriggering_needsThreeNewShakes() {
        ShakeDetector detector = new ShakeDetector();
        detector.onSensorValues(SHAKE, 0, 0, 0);
        detector.onSensorValues(SHAKE, 0, 0, 300);
        assertTrue(detector.onSensorValues(SHAKE, 0, 0, 600));
        // The next single shake must not trigger again.
        assertFalse(detector.onSensorValues(SHAKE, 0, 0, 900));
    }
}
