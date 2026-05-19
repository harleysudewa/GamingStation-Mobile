package com.example.gamingstation.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gamingstation.R;
import com.example.gamingstation.network.models.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private List<Transaction> transactions = new ArrayList<>();

    public void setTransactions(List<Transaction> trxData) {
        this.transactions = trxData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction tx = transactions.get(position);

        // Location name: use locationName if available, fallback to locationId
        String locDisplay = tx.locationName != null && !tx.locationName.isEmpty()
                ? tx.locationName : (tx.locationId != null ? tx.locationId : "Location");
        holder.tvHistLocation.setText(locDisplay);
        
        // Console + station: use stationName if available, fallback to stationId
        String console = tx.consoleType != null ? tx.consoleType : "Console";
        String stationDisplay = tx.stationName != null && !tx.stationName.isEmpty()
                ? tx.stationName : (tx.stationId != null ? tx.stationId : "Station");
        holder.tvHistConsoleStation.setText(console + " - " + stationDisplay);

        if (tx.paymentAmount != null) {
            holder.tvHistPrice.setText(String.format(Locale.getDefault(), "Rp %,d", tx.paymentAmount).replace(',', '.'));
        } else {
            holder.tvHistPrice.setText("Rp 0");
        }

        holder.tvHistOrderId.setText(tx.orderId != null ? tx.orderId : "-");
        
        // Status badge
        String stat = tx.status != null ? tx.status : "";
        holder.tvHistTxStatus.setText(stat.toUpperCase());
        if ("completed".equalsIgnoreCase(stat)) {
            holder.tvHistTxStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"));
        } else if ("cancelled".equalsIgnoreCase(stat) || "failed".equalsIgnoreCase(stat)) {
            holder.tvHistTxStatus.setTextColor(android.graphics.Color.parseColor("#F44336"));
        } else if ("upcoming".equalsIgnoreCase(stat) || "ongoing".equalsIgnoreCase(stat)) {
            holder.tvHistTxStatus.setTextColor(android.graphics.Color.parseColor("#2196F3"));
        } else {
            holder.tvHistTxStatus.setTextColor(android.graphics.Color.parseColor("#FF9800"));
        }

        // Booking type badge
        boolean isWalkIn = "walk-in".equalsIgnoreCase(tx.type);
        holder.tvHistTypeBadge.setText(isWalkIn ? "Walk-In" : "Booking");

        // Date and time display (always show date + start-end range)
        int dur = tx.bookingDuration != null ? tx.bookingDuration : 0;
        String bDate = tx.bookingDate != null ? tx.bookingDate : "-";
        String bTime = tx.bookingTime != null ? tx.bookingTime : null;
        String timeRange = computeTimeRange(bTime, dur);
        
        if (isWalkIn) {
            // Walk-in: show date + time range (date/time filled from actual start)
            if (bDate.equals("-") || bDate.isEmpty()) {
                holder.tvHistDate.setText("Walk-In · " + timeRange);
            } else {
                holder.tvHistDate.setText(bDate + " · " + timeRange);
            }
        } else {
            holder.tvHistDate.setText(bDate + " · " + timeRange);
        }

        holder.itemView.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(v.getContext(), com.example.gamingstation.HistoryDetailActivity.class);
            intent.putExtra("ORDER_ID", tx.orderId);
            intent.putExtra("LOCATION_ID", tx.locationId);
            intent.putExtra("LOCATION_NAME", tx.locationName);
            intent.putExtra("STATION_ID", tx.stationId);
            intent.putExtra("STATION_NAME", tx.stationName);
            intent.putExtra("CONSOLE_TYPE", tx.consoleType);
            intent.putExtra("TYPE", tx.type);
            intent.putExtra("STATUS", tx.status);
            intent.putExtra("PAYMENT_AMOUNT", tx.paymentAmount != null ? tx.paymentAmount : 0L);
            intent.putExtra("PRICE_PER_HOUR", tx.pricePerHour != null ? tx.pricePerHour.longValue() : 0L);
            intent.putExtra("BOOKING_DURATION", tx.bookingDuration != null ? tx.bookingDuration : 0);
            intent.putExtra("BOOKING_DATE", tx.bookingDate);
            intent.putExtra("BOOKING_TIME", tx.bookingTime);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    /**
     * Computes "HH:mm - HH:mm" range given a start time string and duration in minutes.
     * Returns "-" if start time is null/unparseable.
     */
    private String computeTimeRange(String startTime, int durationMinutes) {
        if (startTime == null || startTime.trim().isEmpty()) {
            return durationMinutes > 0 ? (durationMinutes + " mnt") : "-";
        }
        try {
            String[] parts = startTime.split(":");
            int startH = Integer.parseInt(parts[0]);
            int startM = Integer.parseInt(parts[1]);
            int totalMins = startH * 60 + startM + durationMinutes;
            int endH = (totalMins / 60) % 24;
            int endM = totalMins % 60;
            return String.format(Locale.getDefault(), "%02d:%02d - %02d:%02d", startH, startM, endH, endM);
        } catch (Exception e) {
            return startTime;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvHistConsoleStation;
        TextView tvHistTypeBadge;
        TextView tvHistPrice;
        TextView tvHistLocation;
        TextView tvHistDate;
        TextView tvHistOrderId;
        TextView tvHistTxStatus;

        ViewHolder(View itemView) {
            super(itemView);
            tvHistConsoleStation = itemView.findViewById(R.id.tvHistConsoleStation);
            tvHistTypeBadge = itemView.findViewById(R.id.tvHistTypeBadge);
            tvHistPrice = itemView.findViewById(R.id.tvHistPrice);
            tvHistLocation = itemView.findViewById(R.id.tvHistLocation);
            tvHistDate = itemView.findViewById(R.id.tvHistDate);
            tvHistOrderId = itemView.findViewById(R.id.tvHistOrderId);
            tvHistTxStatus = itemView.findViewById(R.id.tvHistTxStatus);
        }
    }
}
