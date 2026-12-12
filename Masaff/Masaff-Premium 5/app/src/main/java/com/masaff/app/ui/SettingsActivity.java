package com.masaff.app.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.masaff.app.R;
import com.masaff.app.util.PreferencesHelper;

import java.util.Arrays;
import java.util.List;

public class SettingsActivity extends BaseActivity {
    private static final int NOTIFICATION_PERMISSION_REQUEST = 52;
    private final List<Integer> minuteValues = Arrays.asList(15, 30, 60, 120);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        setTitle("Settings");
        findViewById(R.id.button_logout).setOnClickListener(v -> {
            getSharedPreferences("student", MODE_PRIVATE).edit().clear().apply();
            android.content.Intent intent = new android.content.Intent(this, LoginActivity.class);
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        SwitchMaterial notificationSwitch = findViewById(R.id.switch_notifications);
        notificationSwitch.setChecked(PreferencesHelper.notificationsEnabled(this));
        notificationSwitch.setOnCheckedChangeListener((buttonView, isChecked) ->
                PreferencesHelper.setNotificationsEnabled(this, isChecked));

        Spinner spinner = findViewById(R.id.spinner_reminder_minutes);
        List<String> labels = Arrays.asList("15 minutes", "30 minutes", "60 minutes", "120 minutes");
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));
        int current = PreferencesHelper.reminderMinutes(this);
        int index = minuteValues.indexOf(current);
        spinner.setSelection(index < 0 ? 2 : index);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                PreferencesHelper.setReminderMinutes(SettingsActivity.this, minuteValues.get(position));
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        findViewById(R.id.button_request_notification_permission).setOnClickListener(v -> requestNotifications());
    }

    private void requestNotifications() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(this, "Notifications are available on this Android version.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Notification permission is already allowed.", Toast.LENGTH_SHORT).show();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_REQUEST);
        }
    }
}
