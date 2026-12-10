package com.example.womensafety;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * PhoneNumberTest — automatic tests for the phone number checks in AddContactActivity.
 *
 * These run on the COMPUTER (no phone needed).
 * In Android Studio: right-click this file and choose "Run 'PhoneNumberTest'".
 * Green tick = the code works as expected. Red cross = something is wrong.
 */
public class PhoneNumberTest {

    @Test
    public void cleanPhoneNumber_removesSpacesDashesAndBrackets() {
        assertEquals("+919876543210", AddContactActivity.cleanPhoneNumber("+91 98765-43210"));
        assertEquals("08012345678", AddContactActivity.cleanPhoneNumber("(080) 1234 5678"));
        assertEquals("9876543210", AddContactActivity.cleanPhoneNumber("9876543210"));
    }

    @Test
    public void isValidPhoneNumber_acceptsIndianMobileNumbers() {
        assertTrue(AddContactActivity.isValidPhoneNumber("9876543210"));      // 10 digits
        assertTrue(AddContactActivity.isValidPhoneNumber("+919876543210"));   // with +91
        assertTrue(AddContactActivity.isValidPhoneNumber("09876543210"));     // with 0
    }

    @Test
    public void isValidPhoneNumber_rejectsWrongNumbers() {
        assertFalse(AddContactActivity.isValidPhoneNumber(""));               // empty
        assertFalse(AddContactActivity.isValidPhoneNumber("12345"));          // too short
        assertFalse(AddContactActivity.isValidPhoneNumber("98765abcde"));     // letters
        assertFalse(AddContactActivity.isValidPhoneNumber("98765432101234")); // too long
        assertFalse(AddContactActivity.isValidPhoneNumber("98+76543210"));    // + in the middle
    }
}
