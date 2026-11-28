package com.example.womensafety.sos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

import java.util.Locale;

/**
 * SosMessageTest — automatic tests for the SOS message text (Week 3).
 * Run: right-click this file in Android Studio and choose "Run 'SosMessageTest'".
 */
public class SosMessageTest {

    private final Locale originalLocale = Locale.getDefault();

    @After
    public void restoreLocale() {
        Locale.setDefault(originalLocale); // put the language back after each test
    }

    @Test
    public void mapsLink_hasLatitudeAndLongitudeWithSixDecimals() {
        // Raichur, Karnataka: 16.200829 North, 77.362289 East
        assertEquals("https://maps.google.com/?q=16.200829,77.362289",
                SosMessage.mapsLink(16.200829, 77.362289));
    }

    @Test
    public void mapsLink_usesDotEvenWhenPhoneLanguageUsesComma() {
        // German writes 16,20 instead of 16.20. The link must still use dots.
        Locale.setDefault(Locale.GERMANY);
        assertEquals("https://maps.google.com/?q=16.200829,77.362289",
                SosMessage.mapsLink(16.200829, 77.362289));
    }

    @Test
    public void mapsLink_worksForNegativeNumbers() {
        // South and West of the world have negative numbers.
        assertEquals("https://maps.google.com/?q=-33.856784,-151.215297",
                SosMessage.mapsLink(-33.856784, -151.215297));
    }

    @Test
    public void withLocation_containsTheLinkAndFitsInOneSms() {
        String message = SosMessage.withLocation(16.200829, 77.362289);
        assertTrue(message.startsWith("EMERGENCY!"));
        assertTrue(message.contains("https://maps.google.com/?q=16.200829,77.362289"));
        // One SMS holds 160 characters. Shorter = faster and cheaper.
        assertTrue("Message is " + message.length() + " characters", message.length() <= 160);
    }

    @Test
    public void withoutLocation_asksForACallAndHasNoLink() {
        String message = SosMessage.withoutLocation();
        assertTrue(message.startsWith("EMERGENCY!"));
        assertTrue(message.contains("Please call me now"));
        assertFalse(message.contains("http"));
        assertTrue(message.length() <= 160);
    }
}
