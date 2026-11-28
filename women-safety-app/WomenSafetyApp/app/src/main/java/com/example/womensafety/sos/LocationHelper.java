package com.example.womensafety.sos;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.CurrentLocationRequest;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

/**
 * LocationHelper — finds the phone's current location.
 *
 * It uses Google's "Fused Location Provider". "Fused" means it MIXES
 * GPS, Wi-Fi and mobile tower signals to get the best location quickly.
 *
 * Finding a location takes time (from less than a second up to several seconds),
 * so the answer comes back LATER through a callback: onLocationResult().
 */
public class LocationHelper {

    /** The answer comes back here. location is null if it could not be found. */
    public interface LocationCallback {
        void onLocationResult(@Nullable Location location);
    }

    /** Stop trying after 15 seconds. In an emergency we cannot wait longer. */
    private static final long MAX_WAIT_MILLIS = 15_000;

    /** A location found in the last 60 seconds is fresh enough, and is returned at once. */
    private static final long MAX_AGE_MILLIS = 60_000;

    private final Context appContext;
    private final FusedLocationProviderClient fusedClient;

    public LocationHelper(Context context) {
        appContext = context.getApplicationContext();
        fusedClient = LocationServices.getFusedLocationProviderClient(appContext);
    }

    /** True if the user allowed exact OR approximate location. */
    public static boolean hasLocationPermission(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Asks for a FRESH location. If that fails, tries the last known location.
     * The result is always delivered to the callback (null if nothing worked).
     */
    public void getCurrentLocation(LocationCallback callback) {
        // Without permission Android would throw a SecurityException, so check first.
        if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            callback.onLocationResult(null);
            return;
        }

        CurrentLocationRequest request = new CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY) // use GPS for the best accuracy
                .setDurationMillis(MAX_WAIT_MILLIS)
                .setMaxUpdateAgeMillis(MAX_AGE_MILLIS)
                .build();

        fusedClient.getCurrentLocation(request, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        callback.onLocationResult(location);   // success
                    } else {
                        getLastKnownLocation(callback);         // plan B
                    }
                })
                .addOnFailureListener(error -> getLastKnownLocation(callback)); // plan B
    }

    /** Plan B: the last location the phone remembers (may be a few minutes old). */
    private void getLastKnownLocation(LocationCallback callback) {
        if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            callback.onLocationResult(null);
            return;
        }
        fusedClient.getLastLocation()
                .addOnSuccessListener(callback::onLocationResult)       // may still be null
                .addOnFailureListener(error -> callback.onLocationResult(null));
    }
}
