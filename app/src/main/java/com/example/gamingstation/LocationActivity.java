package com.example.gamingstation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gamingstation.adapters.LocationAdapter;
import com.example.gamingstation.network.LocationService;
import com.example.gamingstation.network.models.Location;
import com.example.gamingstation.network.models.LocationsPayload;

import java.util.ArrayList;
import java.util.List;

public class LocationActivity extends AppCompatActivity {

    private RecyclerView rvLocations;
    private ProgressBar progressBar;
    private Button btnNextLocation;
    private LocationAdapter adapter;
    private List<Location> locationList = new ArrayList<>();
    
    private String bookingType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_location);

        bookingType = getIntent().getStringExtra("BOOKING_TYPE");
        if (bookingType == null) bookingType = "booking";

        rvLocations = findViewById(R.id.rvLocations);
        progressBar = findViewById(R.id.progressBarLoc);
        btnNextLocation = findViewById(R.id.btnNextLocation);

        btnNextLocation.setEnabled(false);
        btnNextLocation.setAlpha(0.5f);

        rvLocations.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LocationAdapter(locationList, new LocationAdapter.OnLocationClickListener() {
            @Override
            public void onLocationClick(Location location) {
                btnNextLocation.setEnabled(true);
                btnNextLocation.setAlpha(1.0f);
            }
        });
        rvLocations.setAdapter(adapter);

        findViewById(R.id.btnBackLocation).setOnClickListener(v -> finish());

        btnNextLocation.setOnClickListener(v -> {
            Location selected = adapter.getSelectedLocation();
            if (selected != null) {
                Intent intent = new Intent(LocationActivity.this, StationActivity.class);
                intent.putExtra("LOCATION_ID", selected.id);
                intent.putExtra("LOCATION_NAME", selected.locationName);
                intent.putExtra("BOOKING_TYPE", bookingType);
                startActivity(intent);
            }
        });

        fetchLocations();
    }

    private void fetchLocations() {
        progressBar.setVisibility(View.VISIBLE);
        rvLocations.setVisibility(View.GONE);

        LocationService.getLocations(this, new LocationService.GetLocationsCallback() {
            @Override
            public void onSuccess(LocationsPayload payload) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    rvLocations.setVisibility(View.VISIBLE);

                    locationList.clear();
                    if (payload != null && payload.locations != null) {
                        for (Location loc : payload.locations) {
                            if (Boolean.TRUE.equals(loc.active)) {
                                locationList.add(loc);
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
                    Toast.makeText(LocationActivity.this, message, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}
