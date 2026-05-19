package com.example.gamingstation.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gamingstation.R;
import com.example.gamingstation.network.models.Location;

import java.util.List;

public class LocationAdapter extends RecyclerView.Adapter<LocationAdapter.ViewHolder> {

    private List<Location> locations;
    private OnLocationClickListener listener;
    private int selectedPosition = -1;

    public interface OnLocationClickListener {
        void onLocationClick(Location location);
    }

    public LocationAdapter(List<Location> locations, OnLocationClickListener listener) {
        this.locations = locations;
        this.listener = listener;
    }

    public void setLocations(List<Location> locations) {
        this.locations = locations;
        notifyDataSetChanged();
    }

    public Location getSelectedLocation() {
        if (selectedPosition >= 0 && selectedPosition < locations.size()) {
            return locations.get(selectedPosition);
        }
        return null;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_location, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Location location = locations.get(position);
        holder.tvLocationName.setText(location.locationName);
        if (location.address != null && !location.address.isEmpty()) {
            holder.tvLocationAddress.setText(location.address);
            holder.tvLocationAddress.setVisibility(View.VISIBLE);
        } else {
            holder.tvLocationAddress.setVisibility(View.GONE);
        }
        
        if (location.openTime != null && location.closeTime != null) {
            holder.tvLocationHours.setText("Buka: " + location.openTime + " - " + location.closeTime);
            holder.tvLocationHours.setVisibility(View.VISIBLE);
        } else {
            holder.tvLocationHours.setVisibility(View.GONE);
        }

        // Highlight selection
        if (selectedPosition == position) {
            holder.itemView.setBackgroundResource(R.drawable.bg_location_selected);
        } else {
            holder.itemView.setBackgroundResource(R.drawable.bg_input);
        }

        holder.itemView.setOnClickListener(v -> {
            int previousSelected = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(previousSelected);
            notifyItemChanged(selectedPosition);

            if (listener != null) {
                listener.onLocationClick(location);
            }
        });
    }

    @Override
    public int getItemCount() {
        return locations != null ? locations.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvLocationName;
        TextView tvLocationAddress;
        TextView tvLocationHours;

        ViewHolder(View itemView) {
            super(itemView);
            tvLocationName = itemView.findViewById(R.id.tvLocationName);
            tvLocationAddress = itemView.findViewById(R.id.tvLocationAddress);
            tvLocationHours = itemView.findViewById(R.id.tvLocationHours);
        }
    }
}
