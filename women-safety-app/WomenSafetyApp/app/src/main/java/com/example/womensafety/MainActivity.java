package com.example.womensafety;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * MainActivity — the HOME screen of the Women Safety app.
 *
 * WEEK 1 — what this screen does:
 *   1. Shows a big SOS button. Pressing it asks "Send SOS alert?".
 *      (The real SMS sending will be added in Week 3.)
 *   2. Shows three quick action buttons. For now they show a
 *      "coming soon" message. (Built in Weeks 2 and 4.)
 *   3. Shows helpline buttons (112, 1091, 181). These ALREADY WORK:
 *      they open the phone dialer with the number filled in.
 */
public class MainActivity extends AppCompatActivity {

    // ---- Helpline numbers (India). Kept in one place so they are easy to change. ----
    private static final String NUMBER_EMERGENCY = "112";
    private static final String NUMBER_WOMEN_HELPLINE_POLICE = "1091";
    private static final String NUMBER_WOMEN_HELPLINE = "181";

    // ---- Buttons on the screen (connected to the layout in findViews()) ----
    private MaterialButton btnSos;
    private MaterialButton btnContacts;
    private MaterialButton btnLiveLocation;
    private MaterialButton btnPoliceNearby;
    private MaterialButton btnCall112;
    private MaterialButton btnCall1091;
    private MaterialButton btnCall181;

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
        applySystemBarPadding();

        // Connect Java variables to the buttons in the layout.
        findViews();

        // Tell each button what to do when it is tapped.
        setupSosButton();
        setupQuickActionButtons();
        setupHelplineButtons();
    }

    /**
     * Adds padding at the top and bottom of the screen equal to the size of the
     * status bar and navigation bar, so no button goes under them.
     */
    private void applySystemBarPadding() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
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
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sos_dialog_title)
                .setMessage(R.string.sos_dialog_message)
                .setPositiveButton(R.string.sos_dialog_send, (dialog, which) -> sendSosAlert())
                .setNegativeButton(R.string.sos_dialog_cancel, null) // null = just close
                .show();
    }

    /**
     * Sends the SOS alert.
     *
     * WEEK 1: only shows a message (Toast) so we can test the button.
     * TODO (Week 3): get the location, then send an SMS to every
     *                saved emergency contact, then call 112.
     */
    private void sendSosAlert() {
        Toast.makeText(this, R.string.sos_sent_demo, Toast.LENGTH_LONG).show();
    }

    // =====================================================================
    // 2. QUICK ACTION BUTTONS
    // =====================================================================

    private void setupQuickActionButtons() {
        // TODO (Week 2): open the Emergency Contacts screen.
        btnContacts.setOnClickListener(v -> showComingSoon(R.string.btn_contacts, 2));

        // TODO (Week 4): start live location sharing.
        btnLiveLocation.setOnClickListener(v -> showComingSoon(R.string.btn_live_location, 4));

        // TODO (Week 4): show nearby police stations on the map.
        btnPoliceNearby.setOnClickListener(v -> showComingSoon(R.string.btn_police_nearby, 4));
    }

    /**
     * Shows a short "will be added in Week X" message at the bottom of the screen.
     *
     * @param featureNameId the feature name from strings.xml
     * @param week          the week in which the feature will be built
     */
    private void showComingSoon(int featureNameId, int week) {
        String featureName = getString(featureNameId);
        String message = getString(R.string.coming_soon, featureName, week);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    // =====================================================================
    // 3. HELPLINE BUTTONS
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
     * the final decision to call. (In Week 3 we will use ACTION_CALL,
     * which calls directly and needs the CALL_PHONE permission.)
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
