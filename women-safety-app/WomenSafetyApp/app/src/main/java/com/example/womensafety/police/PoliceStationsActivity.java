package com.example.womensafety.police;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.womensafety.InsetsUtil;
import com.example.womensafety.R;
import com.example.womensafety.sos.LocationHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.List;
import java.util.Locale;

/**
 * PoliceStationsActivity — shows police stations near the user (Week 4).
 *
 * Steps:
 *   1. Make sure we have location permission.
 *   2. Find the user's location (LocationHelper from Week 3).
 *   3. Search OpenStreetMap for police stations within 10 km (PoliceStationFinder).
 *   4. Show them in a list, nearest first, with "Directions" and "Call" buttons.
 *
 * The "Open in Google Maps" button at the top ALWAYS works, even if steps 2-4 fail
 * (no GPS, no internet, or no stations in OpenStreetMap). Safety first.
 */
public class PoliceStationsActivity extends AppCompatActivity
        implements PoliceStationAdapter.OnStationActionListener {

    private TextView tvStatus;
    private CircularProgressIndicator progress;
    private PoliceStationAdapter adapter;

    private LocationHelper locationHelper;
    private PoliceStationFinder finder;

    /** The user's location, once found. Used by the "Open in Google Maps" button. */
    @Nullable
    private Location userLocation;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    answers -> findLocation());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_police_stations);
        InsetsUtil.applySystemBarPadding(findViewById(R.id.main));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvStatus = findViewById(R.id.tvStatus);
        progress = findViewById(R.id.progress);
        findViewById(R.id.btnOpenMaps).setOnClickListener(v -> openGoogleMapsSearch());

        RecyclerView recycler = findViewById(R.id.recyclerStations);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PoliceStationAdapter(this);
        recycler.setAdapter(adapter);

        locationHelper = new LocationHelper(this);
        finder = new PoliceStationFinder(this);

        // Step 1: permission
        if (LocationHelper.hasLocationPermission(this)) {
            findLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    /** Step 2: find where the user is. */
    private void findLocation() {
        if (!LocationHelper.hasLocationPermission(this)) {
            showStatus(getString(R.string.police_no_permission), false);
            return;
        }
        showStatus(getString(R.string.sos_getting_location), true);
        locationHelper.getCurrentLocation(location -> {
            if (location == null) {
                showStatus(getString(R.string.police_no_location), false);
                return;
            }
            userLocation = location;
            searchStations(location);
        });
    }

    /** Step 3: ask OpenStreetMap. */
    private void searchStations(Location location) {
        showStatus(getString(R.string.police_searching), true);
        finder.findNear(location.getLatitude(), location.getLongitude(),
                new PoliceStationFinder.Callback() {
                    @Override
                    public void onStationsFound(List<PoliceStation> stations) {
                        showStations(stations);
                    }

                    @Override
                    public void onError() {
                        showStatus(getString(R.string.police_search_failed), false);
                    }
                });
    }

    /** Step 4: show the list. */
    private void showStations(List<PoliceStation> stations) {
        if (isFinishing()) {
            return; // the user left the screen while we were searching
        }
        adapter.setStations(stations);
        if (stations.isEmpty()) {
            showStatus(getString(R.string.police_none_found), false);
        } else {
            showStatus(getResources().getQuantityString(
                    R.plurals.police_found, stations.size(), stations.size()), false);
        }
    }

    private void showStatus(String text, boolean busy) {
        tvStatus.setText(text);
        progress.setVisibility(busy ? View.VISIBLE : View.GONE);
    }

    // =====================================================================
    // Buttons
    // =====================================================================

    /** "Directions": Google Maps shows the route from here to the station. */
    @Override
    public void onDirections(PoliceStation station) {
        String url = String.format(Locale.US,
                "https://www.google.com/maps/dir/?api=1&destination=%.6f,%.6f",
                station.latitude, station.longitude);
        openUri(Uri.parse(url));
    }

    /** "Call": opens the dialer with the station's number (no permission needed). */
    @Override
    public void onCall(PoliceStation station) {
        openUri(Uri.parse("tel:" + station.phone), Intent.ACTION_DIAL);
    }

    /**
     * "Open in Google Maps": searches "police station" in Google Maps.
     * If we know the location, the search is around it. If not, Google Maps
     * uses its own idea of where the phone is ("geo:0,0").
     */
    private void openGoogleMapsSearch() {
        String geo = (userLocation != null)
                ? String.format(Locale.US, "geo:%.6f,%.6f?q=police+station",
                userLocation.getLatitude(), userLocation.getLongitude())
                : "geo:0,0?q=police+station";
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(geo)));
        } catch (ActivityNotFoundException e) {
            // No maps app: open the Google Maps website in the browser instead.
            openUri(Uri.parse("https://www.google.com/maps/search/police+station"));
        }
    }

    private void openUri(Uri uri) {
        openUri(uri, Intent.ACTION_VIEW);
    }

    private void openUri(Uri uri, String action) {
        try {
            startActivity(new Intent(action, uri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show();
        }
    }
}
