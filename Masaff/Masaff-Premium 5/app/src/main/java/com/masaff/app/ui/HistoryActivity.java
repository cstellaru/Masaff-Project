package com.masaff.app.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.masaff.app.R;
import com.masaff.app.data.MasaffRepository;
import com.masaff.app.data.ParkingHistory;

import java.util.List;

public class HistoryActivity extends BaseActivity {
    private MasaffRepository repository;
    private HistoryAdapter adapter;
    private TextView empty;
    private MaterialButton clearButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        setTitle("History");
        repository = MasaffRepository.getInstance(this);
        empty = findViewById(R.id.text_empty);
        empty.setText("No completed parking sessions yet.");
        clearButton = findViewById(R.id.button_list_action);
        clearButton.setText("Clear History");
        clearButton.setOnClickListener(v -> confirmClear());
        RecyclerView recycler = findViewById(R.id.recycler_list);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoryAdapter();
        recycler.setAdapter(adapter);
    }

    @Override protected void onResume() { super.onResume(); refresh(); }

    private void refresh() {
        List<ParkingHistory> history = repository.getHistory();
        adapter.submitList(history);
        empty.setVisibility(history.isEmpty() ? View.VISIBLE : View.GONE);
        clearButton.setVisibility(history.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void confirmClear() {
        new AlertDialog.Builder(this).setTitle("Clear parking history?")
                .setMessage("This removes all completed sessions from this device.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Clear", (d, w) -> { repository.clearHistory(); refresh(); })
                .show();
    }
}
