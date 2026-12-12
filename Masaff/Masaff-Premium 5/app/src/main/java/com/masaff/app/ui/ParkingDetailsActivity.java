package com.masaff.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.masaff.app.R;
import com.masaff.app.data.MasaffRepository;
import com.masaff.app.data.ParkingArea;
import com.masaff.app.util.MapIntentHelper;
import com.masaff.app.util.RecommendationHelper;

import java.util.Calendar;

public class ParkingDetailsActivity extends BaseActivity {
    public static final String EXTRA_PARKING_ID = "parking_id";
    private MasaffRepository repository;
    private ParkingArea area;
    private MaterialButton favoriteButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parking_details);
        setTitle("Parking Details");
        repository = MasaffRepository.getInstance(this);
        area = repository.getParkingArea(getIntent().getIntExtra(EXTRA_PARKING_ID, 1));
        if (area == null) { finish(); return; }

        ((TextView) findViewById(R.id.text_detail_name)).setText(area.name);
        ((TextView) findViewById(R.id.text_detail_location)).setText(area.locationLabel);
        ((TextView) findViewById(R.id.text_detail_occupancy)).setText(area.baseOccupancyPercent + "% occupied");
        ((TextView) findViewById(R.id.text_detail_availability)).setText(area.availableSpaces() + " of " + area.totalSpaces + " spaces estimated available");
        ((ProgressBar) findViewById(R.id.progress_occupancy)).setProgress(area.baseOccupancyPercent);
        ((TextView) findViewById(R.id.text_detail_recommendation)).setText(
                "Expected occupancy now: " + RecommendationHelper.score(area, Calendar.getInstance()) + "%");

        findViewById(R.id.button_open_map).setOnClickListener(v -> MapIntentHelper.openMap(this, area.latitude, area.longitude, area.name));
        findViewById(R.id.button_save_car_here).setOnClickListener(v -> {
            Intent intent = new Intent(this, MyCarActivity.class);
            intent.putExtra(MyCarActivity.EXTRA_SELECTED_AREA_ID, area.id);
            startActivity(intent);
        });
        favoriteButton = findViewById(R.id.button_toggle_favorite);
        favoriteButton.setOnClickListener(v -> toggleFavorite());
        updateFavoriteButton();
    }

    private void toggleFavorite() {
        if (repository.isFavorite(area.id)) {
            repository.removeFavorite(area.id);
            Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT).show();
        } else {
            repository.addFavorite(area.id);
            Toast.makeText(this, "Added to favorites", Toast.LENGTH_SHORT).show();
        }
        updateFavoriteButton();
    }

    private void updateFavoriteButton() {
        favoriteButton.setText(repository.isFavorite(area.id) ? "Remove from Favorites" : "Add to Favorites");
    }
}
