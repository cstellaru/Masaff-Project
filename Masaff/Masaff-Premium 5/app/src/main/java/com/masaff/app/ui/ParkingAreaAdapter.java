package com.masaff.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.masaff.app.R;
import com.masaff.app.data.ParkingArea;

import java.util.ArrayList;
import java.util.List;

public class ParkingAreaAdapter extends RecyclerView.Adapter<ParkingAreaAdapter.Holder> {
    public interface Listener { void onParkingAreaClick(ParkingArea area); }

    private final Listener listener;
    private List<ParkingArea> items = new ArrayList<>();

    public ParkingAreaAdapter(Listener listener) { this.listener = listener; }

    public void submitList(List<ParkingArea> newItems) {
        items = new ArrayList<>(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_parking_area, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ParkingArea area = items.get(position);
        holder.name.setText(area.name);
        holder.location.setText(area.locationLabel);
        holder.status.setText(area.availableSpaces() + " available - " + area.baseOccupancyPercent + "% occupied");
        if (area.baseOccupancyPercent < 60) {
            holder.status.setBackgroundResource(R.drawable.bg_status_good);
            holder.status.setTextColor(holder.itemView.getContext().getColor(R.color.green));
        } else if (area.baseOccupancyPercent < 85) {
            holder.status.setBackgroundResource(R.drawable.bg_status_busy);
            holder.status.setTextColor(holder.itemView.getContext().getColor(R.color.amber));
        } else {
            holder.status.setBackgroundResource(R.drawable.bg_status_full);
            holder.status.setTextColor(holder.itemView.getContext().getColor(R.color.red));
        }
        holder.itemView.setOnClickListener(v -> listener.onParkingAreaClick(area));
    }

    @Override public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        TextView name, location, status;
        Holder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.text_parking_name);
            location = itemView.findViewById(R.id.text_parking_location);
            status = itemView.findViewById(R.id.text_parking_status);
        }
    }
}
