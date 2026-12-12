package com.masaff.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.masaff.app.R;
import com.masaff.app.data.MasaffRepository;
import com.masaff.app.data.ParkingArea;
import com.masaff.app.util.RecommendationHelper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class FindParkingActivity extends BaseActivity {
    private final List<ParkingArea> allAreas = new ArrayList<>();
    private ParkingAreaAdapter adapter;
    private EditText search;
    private CheckBox lessCrowded;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_parking);
        setTitle("Find Parking");


        adapter = new ParkingAreaAdapter(this::openDetails);
        RecyclerView recycler = findViewById(R.id.recycler_parking);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        search = findViewById(R.id.edit_search);
        lessCrowded = findViewById(R.id.check_less_crowded);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filter(); }
            @Override public void afterTextChanged(Editable s) {}
        });
        lessCrowded.setOnCheckedChangeListener((buttonView, isChecked) -> filter());
        new LoadParkingTask().execute();
    }

    // Lab 11: load the local parking list in the background.
    private class LoadParkingTask extends android.os.AsyncTask<Void, Void, List<ParkingArea>> {
        @Override protected List<ParkingArea> doInBackground(Void... params) {
            return MasaffRepository.getInstance(getApplicationContext()).getParkingAreas();
        }
        @Override protected void onPostExecute(List<ParkingArea> result) {
            if (isFinishing() || isDestroyed()) return;
            allAreas.clear();
            allAreas.addAll(result);
            ParkingArea recommended = RecommendationHelper.recommend(allAreas, Calendar.getInstance());
            ((TextView) findViewById(R.id.text_find_recommendation)).setText(
                    "Recommended now: " + (recommended == null ? "Unavailable" : recommended.name));
            filter();
        }
    }

    private void filter() {
        String query = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<ParkingArea> filtered = new ArrayList<>();
        for (ParkingArea area : allAreas) {
            boolean matchesText = area.name.toLowerCase(Locale.ROOT).contains(query)
                    || area.locationLabel.toLowerCase(Locale.ROOT).contains(query);
            boolean matchesCrowding = !lessCrowded.isChecked() || area.baseOccupancyPercent < 70;
            if (matchesText && matchesCrowding) filtered.add(area);
        }
        adapter.submitList(filtered);
    }

    private void openDetails(ParkingArea area) {
        Intent intent = new Intent(this, ParkingDetailsActivity.class);
        intent.putExtra(ParkingDetailsActivity.EXTRA_PARKING_ID, area.id);
        startActivity(intent);
    }
}
