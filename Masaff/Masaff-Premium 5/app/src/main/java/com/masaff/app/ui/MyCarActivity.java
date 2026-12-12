package com.masaff.app.ui;

import android.content.Intent;
import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.app.AlertDialog;
import java.util.Date;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.masaff.app.R;
import com.masaff.app.data.MasaffRepository;
import com.masaff.app.data.ParkingArea;
import com.masaff.app.data.ParkingSessionEntity;
import com.masaff.app.reminder.ReminderScheduler;
import com.masaff.app.util.MapIntentHelper;
import com.masaff.app.util.PreferencesHelper;

import java.util.ArrayList;
import java.util.List;

public class MyCarActivity extends BaseActivity {
    public static final String EXTRA_SELECTED_AREA_ID = "selected_area_id";
    private MasaffRepository repository;
    private final List<ParkingArea> areas = new ArrayList<>();
    private Spinner areaSpinner;
    private EditText noteEdit;
    private LinearLayout savedPanel;
    private Location savedLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_car);
        setTitle("My Car");
        repository = MasaffRepository.getInstance(this);
        areas.addAll(repository.getParkingAreas());

        areaSpinner = findViewById(R.id.spinner_car_area);
        noteEdit = findViewById(R.id.edit_car_location_note);
        savedPanel = findViewById(R.id.panel_saved_car);
        List<String> names = new ArrayList<>();
        for (ParkingArea area : areas) names.add(area.name);
        areaSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));

        int selectedId = getIntent().getIntExtra(EXTRA_SELECTED_AREA_ID, -1);
        for (int i = 0; i < areas.size(); i++) if (areas.get(i).id == selectedId) areaSpinner.setSelection(i);

        findViewById(R.id.button_get_location).setOnClickListener(v -> getLocation());
        findViewById(R.id.button_start_session).setOnClickListener(v -> startSession());
        findViewById(R.id.button_navigate_car).setOnClickListener(v -> navigateToCar());
    }

    @Override
    protected void onResume() {
        super.onResume();
        showSavedCar();
    }

    private void startSession() {
        if (areas.isEmpty()) return;
        if (repository.getActiveSession() != null) {
            Toast.makeText(this, "End your current session first", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, ParkingSessionActivity.class));
            return;
        }
        ParkingArea area = areas.get(areaSpinner.getSelectedItemPosition());
        String note = noteEdit.getText().toString().trim();
        String location = note.isEmpty() ? area.locationLabel : area.locationLabel + " - " + note;
        if (savedLocation == null) {
            final String demoLocation = location;
            new AlertDialog.Builder(this).setTitle("Use parking area location?")
                .setMessage("Your phone's location was not added. Save the parking area's location instead?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> saveSession(area, demoLocation, area.latitude, area.longitude)).show();
            return;
        }
        saveSession(area, location + " (device location)", savedLocation.getLatitude(), savedLocation.getLongitude());
    }

    private void saveSession(ParkingArea area, String location, double latitude, double longitude) {
        repository.startSession(area, location, latitude, longitude);
        if (PreferencesHelper.notificationsEnabled(this)) {
            ReminderScheduler.schedule(this, PreferencesHelper.reminderMinutes(this), area.name);
        }
        Toast.makeText(this, "Car location saved and session started", Toast.LENGTH_LONG).show();
        startActivity(new Intent(this, ParkingSessionActivity.class));
    }

    private void getLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 12);
            return;
        }
        LocationManager manager = (LocationManager) getSystemService(LOCATION_SERVICE);
        savedLocation = null;
        for (String provider : manager.getProviders(true)) {
            try {
                Location candidate = manager.getLastKnownLocation(provider);
                if (candidate != null && (savedLocation == null || candidate.getTime() > savedLocation.getTime())) savedLocation = candidate;
            } catch (SecurityException ignored) { }
        }
        TextView status = findViewById(R.id.text_device_location);
        if (savedLocation == null) status.setText("No last known location. Enable location or set emulator location and try again.");
        else status.setText("Last known: " + savedLocation.getLatitude() + ", " + savedLocation.getLongitude() + "\n" + new Date(savedLocation.getTime()));
    }
    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 12) {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) getLocation();
            else Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
        }
    }
    private void showSavedCar() {
        ParkingSessionEntity active = repository.getActiveSession();
        savedPanel.setVisibility(active == null ? View.GONE : View.VISIBLE);
        if (active != null) {
            ((TextView) findViewById(R.id.text_saved_car)).setText(active.parkingAreaName + "\n" + active.parkedLocation);
        }
    }

    private void navigateToCar() {
        ParkingSessionEntity active = repository.getActiveSession();
        if (active != null) MapIntentHelper.openMap(this, active.latitude, active.longitude, active.parkingAreaName);
    }
}
