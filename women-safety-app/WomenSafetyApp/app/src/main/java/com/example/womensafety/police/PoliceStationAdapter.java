package com.example.womensafety.police;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.womensafety.R;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * PoliceStationAdapter — fills the list of police stations.
 * It works exactly like ContactAdapter from Week 2.
 */
public class PoliceStationAdapter extends RecyclerView.Adapter<PoliceStationAdapter.StationViewHolder> {

    /** The screen decides what "Directions" and "Call" do. */
    public interface OnStationActionListener {
        void onDirections(PoliceStation station);

        void onCall(PoliceStation station);
    }

    private final List<PoliceStation> stations = new ArrayList<>();
    private final OnStationActionListener listener;

    public PoliceStationAdapter(OnStationActionListener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setStations(List<PoliceStation> newStations) {
        stations.clear();
        stations.addAll(newStations);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_police_station, parent, false);
        return new StationViewHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull StationViewHolder holder, int position) {
        PoliceStation station = stations.get(position);

        holder.tvName.setText(station.name);
        holder.tvDistance.setText(holder.itemView.getContext().getString(
                R.string.station_distance, GeoUtils.formatDistance(station.distanceKm)));

        holder.btnDirections.setOnClickListener(v -> listener.onDirections(station));

        // Show the Call button only if OpenStreetMap has a phone number.
        if (station.phone != null) {
            holder.btnCall.setVisibility(View.VISIBLE);
            holder.btnCall.setOnClickListener(v -> listener.onCall(station));
        } else {
            holder.btnCall.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return stations.size();
    }

    static class StationViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvDistance;
        final MaterialButton btnDirections;
        final MaterialButton btnCall;

        StationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvStationName);
            tvDistance = itemView.findViewById(R.id.tvStationDistance);
            btnDirections = itemView.findViewById(R.id.btnDirections);
            btnCall = itemView.findViewById(R.id.btnCallStation);
        }
    }
}
