package com.example.womensafety;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.womensafety.data.AppDatabase;
import com.example.womensafety.extras.ShakeSensor;
import com.example.womensafety.extras.SirenPlayer;
import com.example.womensafety.live.LocationSharingService;
import com.example.womensafety.police.PoliceStationsActivity;
import com.example.womensafety.sos.LocationHelper;
import com.example.womensafety.sos.SosManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;

import java.util.Date;

/**
 * MainActivity — the HOME screen of the Women Safety app.
 *
 * What this screen does:
 *   1. Shows a big SOS button. Pressing it asks "Send SOS alert?".
 *      WEEK 2: if no contacts are saved yet, it asks the user to add one first.
 *      WEEK 3: the REAL SOS: get the location, SMS every contact, open the dialer with 112.
 *   2. Shows three quick action buttons.
 *      WEEK 2: "Emergency Contacts" opens the contacts screen.
 *      WEEK 4: "Share Live Location" starts/stops LocationSharingService, and
 *              "Nearby Police Stations" opens PoliceStationsActivity.
 *   3. Shows helpline buttons (112, 1091, 181). They open the phone
 *      dialer with the number filled in.
 *   4. WEEK 2: Shows how many contacts will get the SOS alert.
 *   5. WEEK 3: Shows a card asking for permissions, and the result of the last SOS.
 *   6. WEEK 5: Shake the phone 3 times -> 5-second countdown -> SOS.
 *              A "Play Loud Siren" button.
 */
public class MainActivity extends AppCompatActivity {

    // ---- Helpline numbers (India). Kept in one place so they are easy to change. ----
    private static final String NUMBER_EMERGENCY = "112";
    private static final String NUMBER_WOMEN_HELPLINE_POLICE = "1091";
    private static final String NUMBER_WOMEN_HELPLINE = "181";

    /** Week 3: the permissions the SOS needs. We ask for all of them together. */
    private static final String[] SOS_PERMISSIONS = {
            Manifest.permission.SEND_SMS,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };

    // ---- Views on the screen (connected to the layout in findViews()) ----
    private MaterialButton btnSos;
    private MaterialButton btnContacts;
    private MaterialButton btnLiveLocation;
    private MaterialButton btnPoliceNearby;
    private MaterialButton btnCall112;
    private MaterialButton btnCall1091;
    private MaterialButton btnCall181;
    private TextView tvSosHint;
    private TextView tvSosStatus;
    private MaterialCardView cardPermissions;
    private MaterialButton btnAllowPermissions;
    private MaterialButton btnSiren;
    private MaterialSwitch switchShake;

    /** How many emergency contacts are saved. Kept up to date by watchContactCount(). */
    private int contactCount = 0;

    // ---- Week 3 helpers ----
    private LocationHelper locationHelper;
    private SosManager sosManager;

    /** True while an SOS is being sent (so the button can't start a second one). */
    private boolean sosInProgress = false;

    /** True if we asked for permissions BECAUSE the user pressed SOS (so we continue after). */
    private boolean sosWaitingForPermission = false;

    // ---- Week 4: live location ----
    /** The choices in the "Share live location for…" list, in minutes. */
    private static final int[] LIVE_MINUTES = {30, 60, 120};
    /** True while LocationSharingService is running (observed from the service). */
    private boolean liveSharing = false;
    /** The number of minutes the user chose, waiting for the permission answers. */
    private int chosenLiveMinutes = 60;

    // ---- Week 5: shake to SOS and siren ----
    /** The file where small settings are saved, and the key for the shake setting. */
    private static final String PREFS_NAME = "settings";
    private static final String KEY_SHAKE_ENABLED = "shake_enabled";
    /** How long the user has to cancel an SOS started by shaking. */
    private static final long SHAKE_COUNTDOWN_MILLIS = 5_000;

    private SharedPreferences prefs;
    private ShakeSensor shakeSensor;
    private SirenPlayer sirenPlayer;
    /** The countdown pop-up while it is showing (null otherwise). */
    @Nullable
    private AlertDialog countdownDialog;
    /** The countdown timer while it is running (null otherwise). */
    @Nullable
    private CountDownTimer countdownTimer;

    /**
     * Week 3: shows Android's permission pop-up(s) and gives us the answers.
     * It must be created here, before the screen starts.
     */
    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    answers -> onPermissionAnswers());

    /** Week 4: a second launcher, only for live location (its answers are handled differently). */
    private final ActivityResultLauncher<String[]> livePermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    answers -> onLivePermissionAnswers());

    /**
     * onCreate() is called by Android when this screen is first created.
     * It is the starting point of every Activity.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Let the app draw behind the status bar and navigation bar.
        EdgeToEdge.enable(this);

        // Load the design from res/layout/activity_main.xml.
        setContentView(R.layout.activity_main);

        // Add padding so our content is not hidden behind the system bars.
        // (Week 2: this code moved to InsetsUtil so every screen can use it.)
        InsetsUtil.applySystemBarPadding(findViewById(R.id.main));

        // Connect Java variables to the views in the layout.
        findViews();

        // Week 3: create the helpers that find the location and send the SMS.
        locationHelper = new LocationHelper(this);
        sosManager = new SosManager(this);

        // Tell each button what to do when it is tapped.
        setupSosButton();
        setupQuickActionButtons();
        setupHelplineButtons();
        btnAllowPermissions.setOnClickListener(v -> askForSosPermissions(false));

        // Week 2: keep the hint under the SOS button up to date.
        watchContactCount();

        // Week 4: change the live location button when sharing starts or stops.
        LocationSharingService.isRunning().observe(this, isRunning -> {
            liveSharing = Boolean.TRUE.equals(isRunning);
            btnLiveLocation.setText(liveSharing
                    ? R.string.btn_live_location_stop : R.string.btn_live_location);
        });

        // Week 5: shake to SOS and the siren.
        setupShakeAndSiren();
    }

    /**
     * onResume() runs every time this screen comes to the front again,
     * for example after the user comes back from the phone's Settings app.
     */
    @Override
    protected void onResume() {
        super.onResume();
        updatePermissionCard();
        // Week 5: listen for shakes only while this screen is open (saves battery).
        if (switchShake.isChecked()) {
            shakeSensor.start();
        }
    }

    /** Week 5: onPause() runs when this screen goes to the background. */
    @Override
    protected void onPause() {
        super.onPause();
        shakeSensor.stop();
    }

    /** Week 5: onDestroy() runs when this screen is closed for good. */
    @Override
    protected void onDestroy() {
        sirenPlayer.stop(); // never leave the siren playing with no way to stop it
        closeCountdown();   // stop a countdown that is running for a screen that is closing
        super.onDestroy();
    }

    /**
     * findViewById() finds a view in the layout using its id
     * (the android:id="@+id/..." value in the XML file).
     */
    private void findViews() {
        btnSos = findViewById(R.id.btnSos);
        btnContacts = findViewById(R.id.btnContacts);
        btnLiveLocation = findViewById(R.id.btnLiveLocation);
        btnPoliceNearby = findViewById(R.id.btnPoliceNearby);
        btnCall112 = findViewById(R.id.btnCall112);
        btnCall1091 = findViewById(R.id.btnCall1091);
        btnCall181 = findViewById(R.id.btnCall181);
        tvSosHint = findViewById(R.id.tvSosHint);
        tvSosStatus = findViewById(R.id.tvSosStatus);
        cardPermissions = findViewById(R.id.cardPermissions);
        btnAllowPermissions = findViewById(R.id.btnAllowPermissions);
        btnSiren = findViewById(R.id.btnSiren);
        switchShake = findViewById(R.id.switchShake);
    }

    // =====================================================================
    // 1. SOS BUTTON
    // =====================================================================

    private void setupSosButton() {
        // "v -> ..." is a lambda: a short way to write "when clicked, do this".
        btnSos.setOnClickListener(v -> showSosConfirmation());
    }

    /**
     * Shows a dialog asking the user to confirm. This stops an SOS from
     * being sent by mistake (for example, if the phone is touched in a pocket).
     */
    private void showSosConfirmation() {
        if (sosInProgress) {
            return; // an SOS is already being sent
        }
        // Week 2: there is no one to alert if no contacts are saved.
        if (contactCount == 0) {
            showNoContactsDialog();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sos_dialog_title)
                .setMessage(R.string.sos_dialog_message)
                .setPositiveButton(R.string.sos_dialog_send, (dialog, which) -> startSos())
                .setNegativeButton(R.string.sos_dialog_cancel, null) // null = just close
                .show();
    }

    /**
     * Week 3: the user confirmed the SOS.
     * First make sure we have permission, then send.
     */
    private void startSos() {
        if (hasSmsPermission() && LocationHelper.hasLocationPermission(this)) {
            sendSosNow();
        } else {
            // Ask first. onPermissionAnswers() will continue the SOS.
            askForSosPermissions(true);
        }
    }

    /**
     * Week 3: the real SOS, in three steps:
     *   1. find the location (this takes a few seconds),
     *   2. send the SMS to every contact (SosManager),
     *   3. show the result and open the dialer with 112.
     */
    private void sendSosNow() {
        setSosInProgress(true);
        tvSosHint.setText(R.string.sos_getting_location);

        // Step 1. The answer comes back LATER, in the lambda below (a "callback").
        locationHelper.getCurrentLocation(location -> {
            tvSosHint.setText(R.string.sos_sending);

            // Step 2. Even if location is null, we still send the SOS.
            sosManager.sendSos(location, result -> {
                // Step 3. Back on the main thread with the result.
                setSosInProgress(false);
                updateSosHint();
                showSosResult(result, location);
                openDialer(NUMBER_EMERGENCY);
            });
        });
    }

    /** Disables the SOS button while sending, so it can't be pressed twice. */
    private void setSosInProgress(boolean inProgress) {
        sosInProgress = inProgress;
        btnSos.setEnabled(!inProgress);
        btnSos.setAlpha(inProgress ? 0.6f : 1f); // look "faded" while busy
    }

    /** Week 3: shows what happened in the box under the SOS button. */
    private void showSosResult(SosManager.SosResult result, @Nullable Location location) {
        String time = DateFormat.getTimeFormat(this).format(new Date()); // for example "10:42"

        String text;
        int colour;
        if (result.sentCount == 0) {
            text = getString(R.string.sos_status_failed);
            colour = R.color.sos_red;
        } else {
            text = getString(R.string.sos_status_sent, time, result.sentCount, result.totalContacts)
                    + "\n"
                    + getString(location != null
                    ? R.string.sos_status_with_location
                    : R.string.sos_status_no_location);
            colour = R.color.text_primary;
        }
        tvSosStatus.setText(text);
        tvSosStatus.setTextColor(ContextCompat.getColor(this, colour));
        tvSosStatus.setVisibility(View.VISIBLE);
    }

    /** Week 2: asks the user to add a contact, with a button that opens the contacts screen. */
    private void showNoContactsDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.no_contacts_dialog_title)
                .setMessage(R.string.no_contacts_dialog_message)
                .setPositiveButton(R.string.add_contact_now, (dialog, which) -> openContactsScreen())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /**
     * Week 2: watches the number of saved contacts in the database.
     * This runs now, and again whenever a contact is added or deleted,
     * even while the user is on another screen.
     */
    private void watchContactCount() {
        AppDatabase.getInstance(this).contactDao().getContactCount().observe(this, count -> {
            contactCount = (count == null) ? 0 : count;
            if (!sosInProgress) {
                updateSosHint();
            }
        });
    }

    /** Shows a red warning if there are no contacts, or how many will be alerted. */
    private void updateSosHint() {
        if (contactCount == 0) {
            tvSosHint.setText(R.string.sos_hint_no_contacts);
            tvSosHint.setTextColor(ContextCompat.getColor(this, R.color.sos_red));
        } else {
            // getQuantityString picks "1 contact" or "2 contacts" from the plurals resource.
            tvSosHint.setText(getResources().getQuantityString(
                    R.plurals.sos_hint_with_contacts, contactCount, contactCount));
            tvSosHint.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        }
    }

    // =====================================================================
    // 2. PERMISSIONS (Week 3)
    // =====================================================================

    private boolean hasSmsPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** Shows the permission card only if a permission is still missing. */
    private void updatePermissionCard() {
        boolean allGranted = hasSmsPermission() && LocationHelper.hasLocationPermission(this);
        cardPermissions.setVisibility(allGranted ? View.GONE : View.VISIBLE);
    }

    /**
     * Shows Android's permission pop-ups.
     *
     * @param continueSosAfter true if the user pressed SOS, so the SOS should
     *                         continue as soon as the user answers.
     */
    private void askForSosPermissions(boolean continueSosAfter) {
        sosWaitingForPermission = continueSosAfter;
        permissionLauncher.launch(SOS_PERMISSIONS);
    }

    /** Called when the user has answered the permission pop-ups. */
    private void onPermissionAnswers() {
        updatePermissionCard();

        if (!sosWaitingForPermission) {
            return; // the user only tapped "Allow" on the card
        }
        sosWaitingForPermission = false;

        if (hasSmsPermission()) {
            // SMS is allowed: send now. (If location was refused, the SOS is
            // sent without the location link. That is still very useful.)
            sendSosNow();
        } else {
            showSmsPermissionNeededDialog();
        }
    }

    /**
     * The SOS can't work without SMS. Explain, and offer two ways forward:
     * open the app's Settings page, or call 112 straight away.
     */
    private void showSmsPermissionNeededDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sms_permission_title)
                .setMessage(R.string.sms_permission_message)
                .setPositiveButton(R.string.btn_open_settings, (dialog, which) -> openAppSettings())
                .setNeutralButton(R.string.btn_call_112, (dialog, which) -> openDialer(NUMBER_EMERGENCY))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /**
     * Opens this app's page in the phone's Settings, where the user can switch
     * permissions on. This is needed if the user chose "Don't allow" twice:
     * after that, Android does not show the pop-up any more.
     */
    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.fromParts("package", getPackageName(), null));
        startActivity(intent);
    }

    // =====================================================================
    // 3. QUICK ACTION BUTTONS
    // =====================================================================

    private void setupQuickActionButtons() {
        // Week 2: open the Emergency Contacts screen.
        btnContacts.setOnClickListener(v -> openContactsScreen());

        // Week 4: start or stop live location sharing.
        btnLiveLocation.setOnClickListener(v -> onLiveLocationClicked());

        // Week 4: show nearby police stations.
        btnPoliceNearby.setOnClickListener(v ->
                startActivity(new Intent(this, PoliceStationsActivity.class)));
    }

    /** Opens ContactsActivity. An Intent says "go from THIS screen to THAT screen". */
    private void openContactsScreen() {
        startActivity(new Intent(this, ContactsActivity.class));
    }

    // =====================================================================
    // 4. LIVE LOCATION (Week 4)
    // =====================================================================

    private void onLiveLocationClicked() {
        if (liveSharing) {
            // Already sharing: ask before stopping.
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.live_stop_dialog_title)
                    .setMessage(R.string.live_stop_dialog_message)
                    .setPositiveButton(R.string.live_stop, (dialog, which) ->
                            LocationSharingService.stop(this))
                    .setNegativeButton(R.string.cancel, null)
                    .show();
            return;
        }
        if (contactCount == 0) {
            showNoContactsDialog();
            return;
        }
        // Let the user choose for how long. The list shows the SMS cost too.
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.live_dialog_title)
                .setItems(R.array.live_durations, (dialog, which) -> {
                    chosenLiveMinutes = LIVE_MINUTES[which];
                    startLiveSharingIfAllowed();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** Checks the permissions, asks for the missing ones, then starts sharing. */
    private void startLiveSharingIfAllowed() {
        if (hasSmsPermission() && LocationHelper.hasLocationPermission(this)
                && hasNotificationPermission()) {
            startLiveSharing();
            return;
        }
        String[] permissions = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                ? new String[]{Manifest.permission.SEND_SMS, Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.POST_NOTIFICATIONS}
                : SOS_PERMISSIONS;
        livePermissionLauncher.launch(permissions);
    }

    /** SMS and location are required. The notification permission is nice to have. */
    private void onLivePermissionAnswers() {
        updatePermissionCard();
        if (hasSmsPermission() && LocationHelper.hasLocationPermission(this)) {
            startLiveSharing();
        } else {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.live_permission_title)
                    .setMessage(R.string.live_permission_message)
                    .setPositiveButton(R.string.btn_open_settings, (dialog, which) -> openAppSettings())
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        }
    }

    private void startLiveSharing() {
        LocationSharingService.start(this, chosenLiveMinutes);
        Toast.makeText(this, R.string.live_started, Toast.LENGTH_LONG).show();
    }

    /** Before Android 13 (TIRAMISU), notifications did not need a permission. */
    private boolean hasNotificationPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    // =====================================================================
    // 5. SHAKE TO SOS AND SIREN (Week 5)
    // =====================================================================

    private void setupShakeAndSiren() {
        // SharedPreferences: a small key-value file inside the phone for settings.
        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        shakeSensor = new ShakeSensor(this, this::onPhoneShaken);
        sirenPlayer = new SirenPlayer(this);

        // Show the saved choice (off the first time).
        switchShake.setChecked(prefs.getBoolean(KEY_SHAKE_ENABLED, false));
        switchShake.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked && !shakeSensor.isAvailable()) {
                Toast.makeText(this, R.string.shake_not_available, Toast.LENGTH_LONG).show();
                button.setChecked(false);
                return;
            }
            prefs.edit().putBoolean(KEY_SHAKE_ENABLED, isChecked).apply(); // save the choice
            if (isChecked) {
                shakeSensor.start();
            } else {
                shakeSensor.stop();
            }
        });

        btnSiren.setOnClickListener(v -> toggleSiren());
    }

    /** Called by ShakeSensor when the phone is shaken 3 times. */
    private void onPhoneShaken() {
        if (sosInProgress || countdownDialog != null) {
            return; // an SOS or a countdown is already running
        }
        vibrate(); // let the user feel that the shake was noticed
        if (contactCount == 0) {
            showNoContactsDialog();
            return;
        }
        showShakeCountdown();
    }

    /**
     * Shows "Sending SOS in 5 seconds..." and counts down. If the user does nothing,
     * the SOS is sent. "Cancel" stops it (for example if the phone was shaken by mistake).
     * No "Send SOS alert?" question here: in danger, the user may not be able to tap.
     */
    private void showShakeCountdown() {
        countdownDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.shake_dialog_title)
                .setMessage(countdownText(SHAKE_COUNTDOWN_MILLIS))
                .setCancelable(false) // tapping outside does not close it
                .setPositiveButton(R.string.send_now, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        // CountDownTimer calls onTick() every second, then onFinish() at the end.
        countdownTimer = new CountDownTimer(SHAKE_COUNTDOWN_MILLIS, 1000) {
            @Override
            public void onTick(long millisLeft) {
                if (countdownDialog != null) {
                    countdownDialog.setMessage(countdownText(millisLeft));
                }
            }

            @Override
            public void onFinish() {
                closeCountdown();
                startSos();
            }
        };

        countdownDialog.setOnShowListener(d -> {
            countdownDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                closeCountdown();
                startSos();
            });
            countdownDialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(v -> closeCountdown());
        });
        countdownDialog.show();
        countdownTimer.start();
    }

    /** "Sending SOS in 4 seconds..." (rounded up, so it shows 5, 4, 3, 2, 1). */
    private String countdownText(long millisLeft) {
        int seconds = (int) Math.ceil(millisLeft / 1000.0);
        return getResources().getQuantityString(R.plurals.shake_countdown, seconds, seconds);
    }

    /** Stops the timer and closes the pop-up. Safe to call more than once. */
    private void closeCountdown() {
        if (countdownTimer != null) {
            countdownTimer.cancel();
            countdownTimer = null;
        }
        if (countdownDialog != null) {
            countdownDialog.dismiss();
            countdownDialog = null;
        }
    }

    /** Vibrates for half a second. The way to do this changed in Android 8 and 12. */
    @SuppressWarnings("deprecation")
    private void vibrate() {
        Vibrator vibrator;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager manager = getSystemService(VibratorManager.class);
            vibrator = (manager != null) ? manager.getDefaultVibrator() : null;
        } else {
            vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        }
        if (vibrator == null || !vibrator.hasVibrator()) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(500);
        }
    }

    /** Starts or stops the siren, and changes the button text. */
    private void toggleSiren() {
        if (sirenPlayer.isPlaying()) {
            sirenPlayer.stop();
        } else {
            sirenPlayer.start();
        }
        btnSiren.setText(sirenPlayer.isPlaying() ? R.string.btn_siren_stop : R.string.btn_siren);
    }

    // =====================================================================
    // 6. HELPLINE BUTTONS
    // =====================================================================

    private void setupHelplineButtons() {
        btnCall112.setOnClickListener(v -> openDialer(NUMBER_EMERGENCY));
        btnCall1091.setOnClickListener(v -> openDialer(NUMBER_WOMEN_HELPLINE_POLICE));
        btnCall181.setOnClickListener(v -> openDialer(NUMBER_WOMEN_HELPLINE));
    }

    /**
     * Opens the phone's dialer app with the number already typed in.
     * The user only has to press the green call button.
     *
     * ACTION_DIAL does NOT need any permission, because the user makes
     * the final decision to call.
     *
     * Week 3 note: Android does NOT let apps call emergency numbers like 112
     * directly (ACTION_CALL). This protects against apps making false emergency
     * calls. So after an SOS we open the dialer with 112 ready: one tap to call.
     */
    private void openDialer(String phoneNumber) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            // Happens on devices without a phone app (for example, some tablets).
            Toast.makeText(this, R.string.no_dialer, Toast.LENGTH_SHORT).show();
        }
    }
}
