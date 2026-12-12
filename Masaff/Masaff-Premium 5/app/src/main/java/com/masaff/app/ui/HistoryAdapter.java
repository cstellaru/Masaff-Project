package com.masaff.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.masaff.app.R;
import com.masaff.app.data.ParkingHistory;
import com.masaff.app.util.FormatHelper;

import java.util.ArrayList;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.Holder> {
    private List<ParkingHistory> items = new ArrayList<>();
    public void submitList(List<ParkingHistory> values) { items = new ArrayList<>(values); notifyDataSetChanged(); }

    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false));
    }

    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        ParkingHistory item = items.get(position);
        holder.name.setText(item.parkingAreaName + "\n" + item.parkedLocation);
        holder.time.setText(FormatHelper.dateTime(item.startTime) + " - " + FormatHelper.dateTime(item.endTime));
        holder.duration.setText("Duration: " + FormatHelper.duration(item.endTime - item.startTime));
    }
    @Override public int getItemCount() { return items.size(); }
    static class Holder extends RecyclerView.ViewHolder {
        TextView name, time, duration;
        Holder(View v) { super(v); name = v.findViewById(R.id.text_history_name); time = v.findViewById(R.id.text_history_time); duration = v.findViewById(R.id.text_history_duration); }
    }
}
