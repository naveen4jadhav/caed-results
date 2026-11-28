package com.example.womensafety.sos;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.telephony.SmsManager;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.womensafety.data.AppDatabase;
import com.example.womensafety.data.Contact;
import com.example.womensafety.data.ContactDao;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * SosManager — sends the SOS SMS to every saved emergency contact.
 * (Week 4: the live location service also uses it, through sendLiveUpdate().)
 *
 * Steps:
 *   1. Build the message (with the location link if we have one).
 *   2. On a BACKGROUND thread: read all contacts from the database
 *      and send the SMS to each one.
 *   3. Back on the MAIN thread: tell the screen how it went (SosResult).
 */
public class SosManager {

    private static final String TAG = "SosManager"; // a label for messages in Logcat

    /** The result of one SOS: how many contacts there were, how many SMS were sent. */
    public static class SosResult {
        public final int totalContacts;
        public final int sentCount;
        public final boolean hadLocation;

        SosResult(int totalContacts, int sentCount, boolean hadLocation) {
            this.totalContacts = totalContacts;
            this.sentCount = sentCount;
            this.hadLocation = hadLocation;
        }
    }

    /** The screen receives the result here, on the main thread. */
    public interface SosCallback {
        void onSosFinished(SosResult result);
    }

    private final Context appContext;
    private final ContactDao contactDao;

    public SosManager(Context context) {
        appContext = context.getApplicationContext();
        contactDao = AppDatabase.getInstance(appContext).contactDao();
    }

    /**
     * Sends the SOS to all contacts.
     *
     * @param location the current location, or null if it was not found.
     *                 We STILL send the SOS without a location: a message
     *                 without a location is much better than no message.
     */
    public void sendSos(@Nullable Location location, SosCallback callback) {
        String message = (location != null)
                ? SosMessage.withLocation(location.getLatitude(), location.getLongitude())
                : SosMessage.withoutLocation();
        sendToAllContacts(message, location != null, callback);
    }

    /**
     * Week 4: sends any message (for example a live location update) to all contacts.
     * Nobody waits for the result, so there is no callback.
     */
    public void sendLiveUpdate(String message) {
        sendToAllContacts(message, true, null);
    }

    /**
     * Sends one message to every contact, on a background thread.
     * (Week 4: this part was moved out of sendSos() so both features can share it.)
     *
     * @param callback gets the result on the main thread. May be null.
     */
    private void sendToAllContacts(String message, boolean hadLocation, @Nullable SosCallback callback) {
        // The main thread's executor: used to send the result back to the screen.
        Executor mainThread = ContextCompat.getMainExecutor(appContext);

        AppDatabase.databaseExecutor.execute(() -> {
            // ---- This part runs on the BACKGROUND thread ----
            List<Contact> contacts = contactDao.getAllContactsNow();

            int sentCount = 0;
            for (Contact contact : contacts) {
                if (sendSms(contact.getPhone(), message)) {
                    sentCount++;
                }
            }

            SosResult result = new SosResult(contacts.size(), sentCount, hadLocation);

            // ---- Go back to the MAIN thread to update the screen ----
            if (callback != null) {
                mainThread.execute(() -> callback.onSosFinished(result));
            }
        });
    }

    /**
     * Sends one SMS. Returns true if the phone accepted it for sending.
     * (This does not prove it was DELIVERED. That needs a "delivery report",
     * which is a challenge task in the Week 3 guide.)
     */
    private boolean sendSms(String phoneNumber, String message) {
        if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        try {
            SmsManager smsManager = getSmsManager();
            // An SMS can hold 160 characters. divideMessage() splits a longer
            // text into parts, and the receiver's phone joins them again.
            ArrayList<String> parts = smsManager.divideMessage(message);
            smsManager.sendMultipartTextMessage(phoneNumber, null, parts, null, null);
            return true;
        } catch (Exception e) {
            // For example: no SIM card, or the device cannot send SMS.
            // (We don't write the phone number to the log, to protect privacy.)
            Log.e(TAG, "Could not send the SOS SMS", e);
            return false;
        }
    }

    /**
     * Gets the SmsManager. The way to get it changed in Android 12 (API 31).
     * SmsManager.getDefault() is "deprecated" (old) but still needed for Android 11 and
     * below, so we tell the compiler that we use it on purpose.
     */
    @SuppressWarnings("deprecation")
    private SmsManager getSmsManager() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return appContext.getSystemService(SmsManager.class);
        }
        return SmsManager.getDefault(); // older Android versions
    }
}
