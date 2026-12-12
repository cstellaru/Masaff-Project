package com.masaff.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.masaff.app.R;
import com.masaff.app.data.MasaffRepository;
import com.masaff.app.data.ParkingArea;
import com.masaff.app.data.ParkingSessionEntity;
import com.masaff.app.util.RecommendationHelper;

import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private MasaffRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_main);
        setTitle("Dashboard");
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        findViewById(R.id.button_plan).setOnClickListener(v -> planParking());
        ((TextView) findViewById(R.id.welcome_student)).setText("Welcome, " + getSharedPreferences("student", MODE_PRIVATE).getString("name", "Student"));
        repository = MasaffRepository.getInstance(this);

        open(R.id.button_find_parking, FindParkingActivity.class);
        open(R.id.button_my_car, MyCarActivity.class);
        open(R.id.button_session, ParkingSessionActivity.class);
        open(R.id.button_favorites, FavoritesActivity.class);
        open(R.id.button_history, HistoryActivity.class);
        open(R.id.button_report, ReportIncidentActivity.class);
        open(R.id.button_settings, SettingsActivity.class);
    }

    private void open(int viewId, Class<?> activityClass) {
        findViewById(viewId).setOnClickListener(v -> startActivity(new Intent(this, activityClass)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!getSharedPreferences("student", MODE_PRIVATE).getBoolean("signed_in", false)) { finish(); return; }
        List<ParkingArea> areas = repository.getParkingAreas();
        android.widget.LinearLayout overview = findViewById(R.id.parking_overview);
        overview.removeAllViews();
        for (ParkingArea area : areas) {
            TextView label = new TextView(this);
            label.setText(area.name + "  •  " + area.baseOccupancyPercent + "%");
            label.setTextColor(getColor(R.color.navy));
            label.setTextSize(14);
            overview.addView(label);
            android.widget.ProgressBar bar = new android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            bar.setMax(100);
            bar.setProgress(area.baseOccupancyPercent);
            int color = area.baseOccupancyPercent < 70 ? R.color.teal : area.baseOccupancyPercent < 85 ? R.color.amber : R.color.red;
            bar.setProgressTintList(android.content.res.ColorStateList.valueOf(getColor(color)));
            android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(-1, (int)(8 * getResources().getDisplayMetrics().density));
            params.setMargins(0, 4, 0, (int)(12 * getResources().getDisplayMetrics().density));
            overview.addView(bar, params);
        }
        ParkingArea recommendation = RecommendationHelper.recommend(areas, Calendar.getInstance());
        ((TextView) findViewById(R.id.text_recommendation)).setText(recommendation == null ? "No parking data" : recommendation.name + " • " + recommendation.baseOccupancyPercent + "% occupied");

        ParkingSessionEntity active = repository.getActiveSession();
        ((TextView) findViewById(R.id.text_active_session)).setText(active == null
                ? "No active parking session"
                : "Active session: " + active.parkingAreaName + " - " + active.parkedLocation);
    }
    private void planParking() {
        String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Choose your class day")
            .setItems(days, (dialog, day) -> {
                Calendar selected = Calendar.getInstance();
                selected.set(Calendar.DAY_OF_WEEK, day + 1);
                new android.app.TimePickerDialog(this, (picker, hour, minute) -> {
                    selected.set(Calendar.HOUR_OF_DAY, hour);
                    selected.set(Calendar.MINUTE, minute);
                    ParkingArea area = RecommendationHelper.recommend(repository.getParkingAreas(), selected);
                    new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Parking plan")
                        .setMessage(area == null ? "No parking data" : days[day] + String.format(java.util.Locale.US, " at %02d:%02d", hour, minute) + "\n\nRecommended: " + area.name + "\nExpected occupancy: " + RecommendationHelper.score(area, selected) + "%")
                        .setPositiveButton("OK", null).show();
                }, 8, 0, false).show();
            }).show();
    }
}
