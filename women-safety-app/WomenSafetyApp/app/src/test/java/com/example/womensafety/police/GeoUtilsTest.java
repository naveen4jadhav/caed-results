package com.example.womensafety.police;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** GeoUtilsTest — checks the distance maths (Week 4). */
public class GeoUtilsTest {

    // Raichur city (our example location) and Bengaluru city
    private static final double RAICHUR_LAT = 16.200829, RAICHUR_LNG = 77.362289;
    private static final double BENGALURU_LAT = 12.971599, BENGALURU_LNG = 77.594566;

    @Test
    public void samePlace_isZeroKm() {
        assertEquals(0.0, GeoUtils.distanceKm(RAICHUR_LAT, RAICHUR_LNG, RAICHUR_LAT, RAICHUR_LNG), 0.0001);
    }

    @Test
    public void raichurToBengaluru_isAbout360Km() {
        // Straight line. (By road it is longer, about 410 km.)
        assertEquals(360.0, GeoUtils.distanceKm(RAICHUR_LAT, RAICHUR_LNG, BENGALURU_LAT, BENGALURU_LNG), 1.0);
    }

    @Test
    public void oneDegreeOfLatitude_isAbout111Km() {
        assertEquals(111.19, GeoUtils.distanceKm(0, 0, 1, 0), 0.01);
    }

    @Test
    public void distance_isTheSameInBothDirections() {
        double there = GeoUtils.distanceKm(RAICHUR_LAT, RAICHUR_LNG, BENGALURU_LAT, BENGALURU_LNG);
        double back = GeoUtils.distanceKm(BENGALURU_LAT, BENGALURU_LNG, RAICHUR_LAT, RAICHUR_LNG);
        assertEquals(there, back, 0.0001);
    }

    @Test
    public void formatDistance_usesMetresBelowOneKm() {
        assertEquals("850 m", GeoUtils.formatDistance(0.85));
        assertEquals("2.4 km", GeoUtils.formatDistance(2.4));
        assertEquals("1.0 km", GeoUtils.formatDistance(1.0));
    }
}
