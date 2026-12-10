package com.example.womensafety.live;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.location.Location;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.text.format.DateFormat;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.womensafety.MainActivity;
import com.example.womensafety.R;
import com.example.womensafety.sos.LocationHelper;
import com.example.womensafety.sos.SosManager;
import com.example.womensafety.sos.SosMessage;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.Date;

/**
 * LocationSharingService — shares the live location in the background (Week 4).
 *
 * A Service is app code that runs WITHOUT a screen. A "foreground" service must show
 * a notification all the time, so the user always knows it is running. Because of
 * that, Android lets it keep working even when the app is closed.
 *
 * What it does:
 *   - At the start: SMS "I am sharing my live location for 60 minutes. Now here: <link>".
 *   - Every 10 minutes: SMS "Live location update (10:52 PM): <link>".
 *   - At the end (time is up, or the user taps Stop): SMS "I have stopped sharing...".
 */
public class LocationSharingService extends Service {

    private static final String TAG = "LocationSharing";

    private static final String ACTION_START = "com.example.womensafety.live.START";
    private static final String ACTION_STOP = "com.example.womensafety.live.STOP";
    private static final String EXTRA_MINUTES = "minutes";

    /** How often contacts get an update: every 10 minutes. */
    public static final long UPDATE_INTERVAL_MILLIS = 10 * 60 * 1000L;

    private static final String CHANNEL_ID = "live_location";
    private static final int NOTIFICATION_ID = 1001;

    /**
     * true while sharing. The Home screen OBSERVES this (like LiveData in Week 2),
     * so its button changes between "Share" and "Stop" by itself.
     */
    private static final MutableLiveData<Boolean> running = new MutableLiveData<>(false);

    public static LiveData<Boolean> isRunning() {
        return running;
    }

    // ---- Easy ways for the Home screen to start and stop this service ----

    public static void start(Context context, int minutes) {
        Intent intent = new Intent(context, LocationSharingService.class)
                .setAction(ACTION_START)
                .putExtra(EXTRA_MINUTES, minutes);
        ContextCompat.startForegroundService(context, intent);
    }

    public static void stop(Context context) {
        context.startService(new Intent(context, LocationSharingService.class).setAction(ACTION_STOP));
    }

    // ---- The service itself ----

    private FusedLocationProviderClient fusedClient;
    private LocationCallback locationCallback;
    private SosManager sosManager;
    private LocationHelper locationHelper;

    /** When to stop (in milliseconds since 1970, like System.currentTimeMillis()). */
    private long endTimeMillis;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable stopWhenTimeIsUp = this::stopSharing;

    @Override
    public void onCreate() {
        super.onCreate();
        fusedClient = LocationServices.getFusedLocationProviderClient(this);
        sosManager = new SosManager(this);
        locationHelper = new LocationHelper(this);
        createNotificationChannel();
    }

    /** Called every time start() or stop() sends an Intent to this service. */
    @Override
    public int onStartCommand(@Nullable Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopSharing();
            return START_NOT_STICKY;
        }
        if (Boolean.TRUE.equals(running.getValue())) {
            return START_NOT_STICKY; // already sharing
        }

        int minutes = (intent != null) ? intent.getIntExtra(EXTRA_MINUTES, 60) : 60;
        endTimeMillis = System.currentTimeMillis() + minutes * 60_000L;

        // Android needs the notification within a few seconds of starting.
        if (!startInForeground()) {
            stopSelf();
            return START_NOT_STICKY;
        }
        running.setValue(true);

        sendFirstMessage(minutes);
        startLocationUpdates();
        handler.postDelayed(stopWhenTimeIsUp, minutes * 60_000L);

        // NOT_STICKY: if Android ever kills the service, don't restart it by itself.
        return START_NOT_STICKY;
    }

    /** Shows the notification and makes this a foreground service. Returns false on error. */
    private boolean startInForeground() {
        try {
            int type = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                    ? ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION : 0;
            ServiceCompat.startForeground(this, NOTIFICATION_ID, buildNotification(), type);
            return true;
        } catch (Exception e) {
            // For example: location permission was taken away.
            Log.e(TAG, "Could not start the foreground service", e);
            return false;
        }
    }

    /** The first SMS: says that sharing has started, with the current location if we have it. */
    private void sendFirstMessage(int minutes) {
        locationHelper.getCurrentLocation(location -> {
            String message = (location != null)
                    ? SosMessage.liveStarted(location.getLatitude(), location.getLongitude(), minutes)
                    : SosMessage.liveStartedWithoutLocation(minutes);
            sosManager.sendLiveUpdate(message);
        });
    }

    /** Asks the Fused Location Provider for a new location every 10 minutes. */
    private void startLocationUpdates() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        LocationRequest request = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY,
                UPDATE_INTERVAL_MILLIS)
                .setMinUpdateIntervalMillis(UPDATE_INTERVAL_MILLIS) // never more often than this
                .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult result) {
                onNewLocation(result.getLastLocation());
            }
        };
        fusedClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper());
    }

    /** Called with each new location (about every 10 minutes). */
    private void onNewLocation(@Nullable Location location) {
        if (System.currentTimeMillis() >= endTimeMillis) {
            stopSharing(); // time is up (the timer may be late if the phone was asleep)
            return;
        }
        if (location == null) {
            return; // nothing useful to send this time
        }
        String time = DateFormat.getTimeFormat(this).format(new Date());
        sosManager.sendLiveUpdate(
                SosMessage.liveUpdate(location.getLatitude(), location.getLongitude(), time));
    }

    /** Stops everything, sends the last SMS, and removes the notification. */
    private void stopSharing() {
        if (Boolean.TRUE.equals(running.getValue())) {
            sosManager.sendLiveUpdate(SosMessage.liveStopped());
        }
        cleanUp();
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    /** Stops the timer and the location updates. */
    private void cleanUp() {
        handler.removeCallbacks(stopWhenTimeIsUp);
        if (locationCallback != null) {
            fusedClient.removeLocationUpdates(locationCallback);
            locationCallback = null;
        }
        running.setValue(false);
    }

    @Override
    public void onDestroy() {
        cleanUp(); // in case Android stops the service by itself
        super.onDestroy();
    }

    /** This service is only started, never "bound", so we return null. */
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    // =====================================================================
    // Notification
    // =====================================================================

    /**
     * Since Android 8, every notification belongs to a "channel". The user can
     * change the settings of each channel (sound, importance) in the phone's Settings.
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    getString(R.string.live_channel_name), NotificationManager.IMPORTANCE_LOW);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private android.app.Notification buildNotification() {
        // Tap the notification -> open the app's Home screen.
        PendingIntent openApp = PendingIntent.getActivity(this, 0,
                new Intent(this, MainActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        // Tap "Stop sharing" -> send ACTION_STOP to this service.
        PendingIntent stop = PendingIntent.getService(this, 1,
                new Intent(this, LocationSharingService.class).setAction(ACTION_STOP),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        String until = DateFormat.getTimeFormat(this).format(new Date(endTimeMillis));

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(getString(R.string.live_notification_title))
                .setContentText(getString(R.string.live_notification_text, until))
                .setOngoing(true) // the user can't swipe it away
                .setContentIntent(openApp)
                .addAction(0, getString(R.string.live_stop), stop)
                .build();
    }
}
