package com.masaff.app.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.masaff.app.R;
import com.masaff.app.data.MasaffRepository;
import com.masaff.app.data.ParkingSessionEntity;
import com.masaff.app.reminder.ReminderScheduler;
import com.masaff.app.util.FormatHelper;
import com.masaff.app.util.MapIntentHelper;
import com.masaff.app.util.PreferencesHelper;

public class ParkingSessionActivity extends BaseActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private MasaffRepository repository;
    private ParkingSessionEntity session;
    private TextView timer;
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (session != null) timer.setText(FormatHelper.duration(System.currentTimeMillis() - session.startTime));
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parking_session);
        setTitle("Parking Session");
        repository = MasaffRepository.getInstance(this);
        timer = findViewById(R.id.text_timer);
        findViewById(R.id.button_session_map).setOnClickListener(v -> openMap());
        findViewById(R.id.button_schedule_reminder).setOnClickListener(v -> scheduleReminder());
        findViewById(R.id.button_end_session).setOnClickListener(v -> confirmEnd());
    }

    @Override
    protected void onResume() {
        super.onResume();
        session = repository.getActiveSession();
        boolean active = session != null;
        ((TextView) findViewById(R.id.text_session_area)).setText(active ? session.parkingAreaName : "No active parking session");
        ((TextView) findViewById(R.id.text_session_started)).setText(active ? "Started " + FormatHelper.dateTime(session.startTime) + "\n" + session.parkedLocation : "Start a session from My Car.");
        timer.setText(active ? FormatHelper.duration(System.currentTimeMillis() - session.startTime) : "00:00:00");
        findViewById(R.id.button_session_map).setEnabled(active);
        findViewById(R.id.button_schedule_reminder).setEnabled(active);
        findViewById(R.id.button_end_session).setEnabled(active);
        handler.removeCallbacks(tick);
        if (active) handler.post(tick);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(tick);
    }

    private void openMap() {
        if (session != null) MapIntentHelper.openMap(this, session.latitude, session.longitude, session.parkingAreaName);
    }

    private void scheduleReminder() {
        if (session == null) return;
        if (!PreferencesHelper.notificationsEnabled(this)) {
            Toast.makeText(this, "Enable notifications in Settings first.", Toast.LENGTH_LONG).show();
            return;
        }
        int minutes = PreferencesHelper.reminderMinutes(this);
        ReminderScheduler.schedule(this, minutes, session.parkingAreaName);
        Toast.makeText(this, "Reminder scheduled in " + minutes + " minutes", Toast.LENGTH_LONG).show();
    }

    private void confirmEnd() {
        new AlertDialog.Builder(this)
                .setTitle("End parking session?")
                .setMessage("The completed session will be saved in History.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("End session", (dialog, which) -> {
                    repository.endSession();
                    ReminderScheduler.cancel(this);
                    Toast.makeText(this, "Session saved to history", Toast.LENGTH_SHORT).show();
                    onResume();
                }).show();
    }
}
