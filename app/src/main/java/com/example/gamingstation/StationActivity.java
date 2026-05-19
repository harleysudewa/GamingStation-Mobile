package com.example.gamingstation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gamingstation.adapters.StationAdapter;
import com.example.gamingstation.network.LocationService;
import com.example.gamingstation.network.models.Station;
import com.example.gamingstation.network.models.StationsPayload;

import java.util.ArrayList;
import java.util.List;

public class StationActivity extends AppCompatActivity {

    private String locationId;
    private String locationName;
    
    private RecyclerView rvStations;
    private ProgressBar progressBar;
    private Button btnNextStation;
    
    private StationAdapter adapter;
    private List<Station> stationList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_station);

        // Mengambil data dari intent
        Intent intent = getIntent();
        locationId = intent.getStringExtra("LOCATION_ID");
        locationName = intent.getStringExtra("LOCATION_NAME");

        rvStations = findViewById(R.id.rvStations);
        progressBar = findViewById(R.id.progressBar);
        btnNextStation = findViewById(R.id.btnNextStation);

        // Initialize next button state
        btnNextStation.setEnabled(false);
        btnNextStation.setAlpha(0.5f);

        // Set up list and adapter
        rvStations.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StationAdapter(stationList, new StationAdapter.OnStationClickListener() {
            @Override
            public void onStationClick(Station station) {
                btnNextStation.setEnabled(true);
                btnNextStation.setAlpha(1.0f);
            }
        });
        
        String bookingType = intent.getStringExtra("BOOKING_TYPE");
        adapter.setBookingType(bookingType);
        rvStations.setAdapter(adapter);

        findViewById(R.id.btnBackStation).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnNextStation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Station selected = adapter.getSelectedStation();
                if (selected != null) {
                    Intent bookingIntent = new Intent(StationActivity.this, BookingActivity.class);
                    bookingIntent.putExtra("LOCATION_ID", locationId);
                    bookingIntent.putExtra("LOCATION_NAME", locationName);
                    bookingIntent.putExtra("STATION_ID", selected.id);
                    bookingIntent.putExtra("STATION_NAME", selected.stationName);
                    bookingIntent.putExtra("CONSOLE_TYPE", selected.consoleType);
                    bookingIntent.putExtra("BOOKING_TYPE", bookingType);
                    if (selected.pricePerHour != null) {
                        bookingIntent.putExtra("PRICE_PER_HOUR", selected.pricePerHour);
                    }
                    startActivity(bookingIntent);
                }
            }
        });

        if (locationId != null) {
            fetchStations();
        } else {
            Toast.makeText(this, "Lokasi tidak valid", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchStations() {
        progressBar.setVisibility(View.VISIBLE);
        rvStations.setVisibility(View.GONE);

        LocationService.getStations(this, locationId, new LocationService.GetStationsCallback() {
            @Override
            public void onSuccess(StationsPayload payload) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    rvStations.setVisibility(View.VISIBLE);

                    stationList.clear();
                    if (payload != null && payload.stations != null) {
                        for (Station station : payload.stations) {
                            if (Boolean.TRUE.equals(station.active)) {
                                stationList.add(station);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(StationActivity.this, message, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}

