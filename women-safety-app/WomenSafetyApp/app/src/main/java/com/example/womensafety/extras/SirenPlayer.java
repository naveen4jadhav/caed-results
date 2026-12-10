package com.example.womensafety.extras;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.util.Log;

import com.example.womensafety.R;

/**
 * SirenPlayer — plays a loud, repeating siren (Week 5).
 *
 * A siren can scare away an attacker and make people nearby look.
 * The sound file is res/raw/siren.wav (a 1-second "hi-lo" tone that repeats).
 *
 * We play it as an ALARM sound, and turn the alarm volume up to the maximum while
 * it plays. When it stops, the user's old volume is put back.
 */
public class SirenPlayer {

    private static final String TAG = "SirenPlayer";

    private final Context appContext;
    private final AudioManager audioManager;
    private MediaPlayer mediaPlayer;
    /** The alarm volume before the siren started (-1 = not saved). */
    private int savedVolume = -1;

    public SirenPlayer(Context context) {
        appContext = context.getApplicationContext();
        audioManager = (AudioManager) appContext.getSystemService(Context.AUDIO_SERVICE);
    }

    public boolean isPlaying() {
        return mediaPlayer != null;
    }

    public void start() {
        if (mediaPlayer != null) {
            return; // already playing
        }
        setAlarmVolumeToMax();

        // ALARM usage: plays through the loudspeaker on the alarm volume.
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        mediaPlayer = MediaPlayer.create(appContext, R.raw.siren, attributes,
                audioManager.generateAudioSessionId());
        if (mediaPlayer == null) {
            Log.e(TAG, "Could not load the siren sound");
            restoreVolume();
            return;
        }
        mediaPlayer.setLooping(true); // repeat until stop() is called
        mediaPlayer.start();
    }

    public void stop() {
        if (mediaPlayer == null) {
            return;
        }
        mediaPlayer.stop();
        mediaPlayer.release(); // free the memory and the speaker
        mediaPlayer = null;
        restoreVolume();
    }

    private void setAlarmVolumeToMax() {
        try {
            savedVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM);
            int max = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM);
            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, max, 0);
        } catch (SecurityException e) {
            // Some phones don't allow this in "Do Not Disturb" mode. The siren still plays.
            savedVolume = -1;
        }
    }

    private void restoreVolume() {
        if (savedVolume >= 0) {
            try {
                audioManager.setStreamVolume(AudioManager.STREAM_ALARM, savedVolume, 0);
            } catch (SecurityException e) {
                Log.w(TAG, "Could not restore the alarm volume", e);
            }
            savedVolume = -1;
        }
    }
}
