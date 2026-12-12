package com.masaff.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.masaff.app.R;
import com.masaff.app.data.MasaffRepository;
import com.masaff.app.data.ParkingArea;

import java.util.List;

public class FavoritesActivity extends BaseActivity {
    private ParkingAreaAdapter adapter;
    private MasaffRepository repository;
    private TextView empty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        setTitle("Favorites");
        repository = MasaffRepository.getInstance(this);
        empty = findViewById(R.id.text_empty);
        empty.setText("No favorite parking areas yet. Add one from Parking Details.");
        adapter = new ParkingAreaAdapter(this::openDetails);
        RecyclerView recycler = findViewById(R.id.recycler_list);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<ParkingArea> favorites = repository.getFavorites();
        adapter.submitList(favorites);
        empty.setVisibility(favorites.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openDetails(ParkingArea area) {
        Intent intent = new Intent(this, ParkingDetailsActivity.class);
        intent.putExtra(ParkingDetailsActivity.EXTRA_PARKING_ID, area.id);
        startActivity(intent);
    }
}
