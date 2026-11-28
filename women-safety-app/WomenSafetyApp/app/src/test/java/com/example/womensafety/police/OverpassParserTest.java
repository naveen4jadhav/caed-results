package com.example.womensafety.police;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

/**
 * OverpassParserTest — checks that we read OpenStreetMap's answer correctly (Week 4).
 * The JSON below is a small, made-up answer in the same format as the real one.
 */
public class OverpassParserTest {

    private static final double USER_LAT = 16.200829, USER_LNG = 77.362289; // Raichur

    private static final String SAMPLE_JSON = "{\"elements\":["
            // A "way" (building outline) about 2.2 km north, with English and local names
            + "{\"type\":\"way\",\"id\":1,\"center\":{\"lat\":16.220829,\"lon\":77.362289},"
            + "\"tags\":{\"amenity\":\"police\",\"name\":\"Local Name\",\"name:en\":\"Far Police Station\"}},"
            // A "node" (single point) about 1.1 km north, with a phone number
            + "{\"type\":\"node\",\"id\":2,\"lat\":16.210829,\"lon\":77.362289,"
            + "\"tags\":{\"amenity\":\"police\",\"name\":\"Near Police Station\",\"phone\":\"+91 0000 000000\"}},"
            // A node with no name at all
            + "{\"type\":\"node\",\"id\":3,\"lat\":16.250829,\"lon\":77.362289,"
            + "\"tags\":{\"amenity\":\"police\"}},"
            // A broken element with no position: must be skipped
            + "{\"type\":\"way\",\"id\":4,\"tags\":{\"amenity\":\"police\",\"name\":\"No Position\"}}"
            + "]}";

    @Test
    public void parse_skipsElementsWithoutPosition() throws Exception {
        assertEquals(3, OverpassParser.parse(SAMPLE_JSON, USER_LAT, USER_LNG).size());
    }

    @Test
    public void parse_sortsNearestFirst() throws Exception {
        List<PoliceStation> stations = OverpassParser.parse(SAMPLE_JSON, USER_LAT, USER_LNG);
        assertEquals("Near Police Station", stations.get(0).name);
        assertEquals("Far Police Station", stations.get(1).name);
        assertTrue(stations.get(0).distanceKm < stations.get(1).distanceKm);
        assertEquals(1.11, stations.get(0).distanceKm, 0.01);
    }

    @Test
    public void parse_prefersEnglishName_andUsesWayCentre() throws Exception {
        PoliceStation far = OverpassParser.parse(SAMPLE_JSON, USER_LAT, USER_LNG).get(1);
        assertEquals("Far Police Station", far.name);   // name:en, not "Local Name"
        assertEquals(16.220829, far.latitude, 0.000001); // from "center"
    }

    @Test
    public void parse_readsPhone_orNullWhenMissing() throws Exception {
        List<PoliceStation> stations = OverpassParser.parse(SAMPLE_JSON, USER_LAT, USER_LNG);
        assertEquals("+91 0000 000000", stations.get(0).phone);
        assertNull(stations.get(1).phone);
    }

    @Test
    public void parse_givesDefaultNameWhenMissing() throws Exception {
        List<PoliceStation> stations = OverpassParser.parse(SAMPLE_JSON, USER_LAT, USER_LNG);
        assertEquals(OverpassParser.UNKNOWN_NAME, stations.get(2).name);
    }

    @Test
    public void parse_emptyAnswer_givesEmptyList() throws Exception {
        assertTrue(OverpassParser.parse("{\"elements\":[]}", USER_LAT, USER_LNG).isEmpty());
    }

    @Test
    public void buildQuery_searchesNodesAndWaysAroundTheUser() {
        String query = PoliceStationFinder.buildQuery(USER_LAT, USER_LNG);
        assertTrue(query.contains("node[\"amenity\"=\"police\"](around:10000,16.200829,77.362289)"));
        assertTrue(query.contains("way[\"amenity\"=\"police\"](around:10000,16.200829,77.362289)"));
        assertTrue(query.startsWith("[out:json]"));
    }
}
