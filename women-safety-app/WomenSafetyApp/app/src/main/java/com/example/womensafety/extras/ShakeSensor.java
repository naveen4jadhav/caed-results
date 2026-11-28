package com.example.womensafety.extras;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/**
 * ShakeSensor — connects the phone's accelerometer to ShakeDetector (Week 5).
 *
 * Android sends a SensorEvent many times per second to onSensorChanged().
 * Each event has values[0], values[1], values[2] = the force on the x, y and z axes.
 *
 * IMPORTANT: a sensor uses battery while it is "registered". MainActivity calls
 * start() in onResume() and stop() in onPause(), so it only listens while the
 * Home screen is open.
 */
public class ShakeSensor implements SensorEventListener {

    /** Called when the user shakes the phone. */
    public interface OnShakeListener {
        void onShake();
    }

    private final SensorManager sensorManager;
    private final Sensor accelerometer;
    private final ShakeDetector detector = new ShakeDetector();
    private final OnShakeListener listener;

    public ShakeSensor(Context context, OnShakeListener listener) {
        this.listener = listener;
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        accelerometer = (sensorManager != null)
                ? sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) : null;
    }

    /** True if this phone has an accelerometer (almost all phones do). */
    public boolean isAvailable() {
        return accelerometer != null;
    }

    /** Start listening. SENSOR_DELAY_UI = about 15 readings per second: enough for shakes. */
    public void start() {
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    /** Stop listening (saves battery). */
    public void stop() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        boolean shaken = detector.onSensorValues(event.values[0], event.values[1], event.values[2],
                System.currentTimeMillis());
        if (shaken) {
            listener.onShake();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed for shake detection.
    }
}
