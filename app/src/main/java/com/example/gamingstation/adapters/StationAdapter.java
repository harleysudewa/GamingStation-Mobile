package com.example.gamingstation.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gamingstation.R;
import com.example.gamingstation.network.models.Station;

import java.util.List;

public class StationAdapter extends RecyclerView.Adapter<StationAdapter.ViewHolder> {

    private List<Station> stations;
    private OnStationClickListener listener;
    private int selectedPosition = -1;
    private String bookingType = "booking";

    public interface OnStationClickListener {
        void onStationClick(Station station);
    }

    public StationAdapter(List<Station> stations, OnStationClickListener listener) {
        this.stations = stations;
        this.listener = listener;
    }

    public void setBookingType(String bookingType) {
        this.bookingType = bookingType != null ? bookingType : "booking";
        notifyDataSetChanged();
    }

    public void setStations(List<Station> stations) {
        this.stations = stations;
        notifyDataSetChanged();
    }

    public Station getSelectedStation() {
        if (selectedPosition >= 0 && selectedPosition < stations.size()) {
            return stations.get(selectedPosition);
        }
        return null;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_station, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Station station = stations.get(position);
        
        // Handle field yang kemungkinan kosong
        String name = station.stationName != null ? station.stationName : "Station";
        String console = station.consoleType != null ? station.consoleType : "Unknown Console";

        holder.tvStationName.setText(name);
        holder.tvConsoleType.setText("Console: " + console);
        
        if (station.pricePerHour != null) {
            // Performatan rupiah
            holder.tvStationPrice.setText(String.format("Rp %,d/jam", station.pricePerHour).replace(',', '.'));
            holder.tvStationPrice.setVisibility(View.VISIBLE);
        } else {
            holder.tvStationPrice.setVisibility(View.GONE);
        }

        // Handle status untuk pemesanan Walk-In
        boolean isOccupied = "occupied".equalsIgnoreCase(station.status);
        if (isOccupied) {
            holder.tvStationStatus.setText("Occupied");
            holder.tvStationStatus.setBackgroundColor(Color.parseColor("#E53935")); // Red
        } else {
            holder.tvStationStatus.setText("Available");
            holder.tvStationStatus.setBackgroundColor(Color.parseColor("#4CAF50")); // Green
        }

        // Hide status untuk pemesanan Booking
        if ("booking".equalsIgnoreCase(bookingType)) {
            holder.tvStationStatus.setVisibility(View.GONE);
        } else {
            holder.tvStationStatus.setVisibility(View.VISIBLE);
        }

        boolean isWalkInAndOccupied = "walk-in".equalsIgnoreCase(bookingType) && isOccupied;

        if (isWalkInAndOccupied) {
            holder.itemView.setEnabled(false);
            holder.itemView.setAlpha(0.4f);
            holder.itemView.setBackgroundResource(R.drawable.bg_input);
        } else {
            holder.itemView.setEnabled(true);
            holder.itemView.setAlpha(1.0f);
            // Highlight selection
            if (selectedPosition == position) {
                holder.itemView.setBackgroundResource(R.drawable.bg_location_selected);
            } else {
                holder.itemView.setBackgroundResource(R.drawable.bg_input);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (isWalkInAndOccupied) return;

            int previousSelected = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(previousSelected);
            notifyItemChanged(selectedPosition);

            if (listener != null) {
                listener.onStationClick(station);
            }
        });
    }

    @Override
    public int getItemCount() {
        return stations != null ? stations.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStationName;
        TextView tvConsoleType;
        TextView tvStationPrice;
        TextView tvStationStatus;

        ViewHolder(View itemView) {
            super(itemView);
            tvStationName = itemView.findViewById(R.id.tvStationName);
            tvConsoleType = itemView.findViewById(R.id.tvConsoleType);
            tvStationPrice = itemView.findViewById(R.id.tvStationPrice);
            tvStationStatus = itemView.findViewById(R.id.tvStationStatus);
        }
    }
}
