package com.example.gamingstation;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gamingstation.network.LocationService;
import com.example.gamingstation.network.models.ScheduleDay;
import com.example.gamingstation.network.models.SchedulePayload;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity {

    private TextView tvDate, tvStartTime, tvEndTime, tvTotalAmount;
    private TextView tvBaseFareValue, tvDurationSummary;
    private TextView tvDur30m, tvDur1h, tvDur2h, tvDur3h;
    private Button btnNextBooking;
    private ProgressBar progressBarBooking;
    private LinearLayout formBooking;
    private LinearLayout layoutBookingDate, layoutBookingTime;
    
    private String selectedDate = "";
    private int selectedStartHour = -1;
    private int selectedStartMin = -1;
    private int selectedDurationMinutes = -1;
    
    private String locationId;
    private String stationId;
    private String bookingType = "booking";
    private long pricePerHour = 0;
    
    private List<ScheduleDay> scheduleData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_booking);

        initViews();
        populateIntentData();
        setupListeners();
        
        applyBookingTypeMode();
    }
    
    private void initViews() {
        tvDate = findViewById(R.id.tvDate);
        tvStartTime = findViewById(R.id.tvStartTime);
        tvEndTime = findViewById(R.id.tvEndTime);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        
        tvBaseFareValue = findViewById(R.id.tvBaseFareValue);
        tvDurationSummary = findViewById(R.id.tvDurationSummary);
        
        tvDur30m = findViewById(R.id.tvDur30m);
        tvDur1h = findViewById(R.id.tvDur1h);
        tvDur2h = findViewById(R.id.tvDur2h);
        tvDur3h = findViewById(R.id.tvDur3h);
        
        btnNextBooking = findViewById(R.id.btnNextBooking);
        btnNextBooking.setEnabled(false);
        btnNextBooking.setAlpha(0.5f);
        
        progressBarBooking = findViewById(R.id.progressBarBooking);
        formBooking = findViewById(R.id.formBooking);
        layoutBookingDate = findViewById(R.id.layoutBookingDate);
        layoutBookingTime = findViewById(R.id.layoutBookingTime);
    }
    
    private void populateIntentData() {
        Intent intent = getIntent();
        locationId = intent.getStringExtra("LOCATION_ID");
        stationId = intent.getStringExtra("STATION_ID");
        bookingType = intent.getStringExtra("BOOKING_TYPE");
        if (bookingType == null) bookingType = "booking";
        
        String locName = intent.getStringExtra("LOCATION_NAME");
        String consoleType = intent.getStringExtra("CONSOLE_TYPE");
        String stationName = intent.getStringExtra("STATION_NAME");
        pricePerHour = intent.getLongExtra("PRICE_PER_HOUR", 0);

        TextView tvLoc = findViewById(R.id.tvSummaryLocation);
        TextView tvConsole = findViewById(R.id.tvSummaryConsole);
        TextView tvStation = findViewById(R.id.tvSummaryStation);
        
        if (locName != null) tvLoc.setText(locName);
        if (consoleType != null) tvConsole.setText(consoleType);
        if (stationName != null) tvStation.setText(stationName);
        
        if (tvBaseFareValue != null) {
            tvBaseFareValue.setText(String.format(Locale.getDefault(), "Rp %,.0f", (double)pricePerHour).replace(',', '.'));
        }
    }

    private void applyBookingTypeMode() {
        if ("walk-in".equalsIgnoreCase(bookingType)) {
            // Hide Pickers immediately
            layoutBookingDate.setVisibility(View.GONE);
            layoutBookingTime.setVisibility(View.GONE);
            progressBarBooking.setVisibility(View.GONE);
            formBooking.setVisibility(View.VISIBLE);
        } else {
            fetchSchedule();
        }
    }

    private void fetchSchedule() {
        if (locationId == null || stationId == null) {
            Toast.makeText(this, "Data station tidak lengkap", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        LocationService.getStationSchedule(this, locationId, stationId, new LocationService.GetScheduleCallback() {
            @Override
            public void onSuccess(SchedulePayload payload) {
                runOnUiThread(() -> {
                    progressBarBooking.setVisibility(View.GONE);
                    if (payload != null && payload.schedule != null && !payload.schedule.isEmpty()) {
                        scheduleData = payload.schedule;
                        formBooking.setVisibility(View.VISIBLE);
                    } else {
                        Toast.makeText(BookingActivity.this, "Jadwal kosong", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    Toast.makeText(BookingActivity.this, message, Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }

    private void setupListeners() {
        findViewById(R.id.btnBackBooking).setOnClickListener(v -> finish());
        
        tvDate.setOnClickListener(v -> showDatePicker());
        tvStartTime.setOnClickListener(v -> showTimePicker());
        
        tvDur30m.setOnClickListener(v -> selectDuration(30, tvDur30m));
        tvDur1h.setOnClickListener(v -> selectDuration(60, tvDur1h));
        tvDur2h.setOnClickListener(v -> selectDuration(120, tvDur2h));
        tvDur3h.setOnClickListener(v -> selectDuration(180, tvDur3h));

        btnNextBooking.setOnClickListener(v -> {
            Intent intent = new Intent(BookingActivity.this, QrisActivity.class);
            intent.putExtras(getIntent());
            
            if ("walk-in".equalsIgnoreCase(bookingType)) {
                intent.putExtra("BOOKING_DATE", "");
                intent.putExtra("BOOKING_START", "");
            } else {
                intent.putExtra("BOOKING_DATE", selectedDate);
                intent.putExtra("BOOKING_START", String.format(Locale.getDefault(), "%02d:%02d", selectedStartHour, selectedStartMin));
            }
            
            intent.putExtra("BOOKING_DURATION", selectedDurationMinutes);
            startActivity(intent);
        });
    }

    // Fungsi pemilihan tanggal booking (7 hari ke depan)
    private void showDatePicker() {
        if (scheduleData == null) return;
        
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String pickedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);

            boolean available = false;
            for (ScheduleDay day : scheduleData) {
                if (day.date != null && day.date.equals(pickedDate)) {
                    available = true;
                    break;
                }
            }
            
            if (available) {
                if (!selectedDate.equals(pickedDate)) {
                    // Reset time if date changes
                    selectedStartHour = -1;
                    selectedStartMin = -1;
                    tvStartTime.setText("Pilih Waktu");
                    updateEndTime();
                }
                selectedDate = pickedDate;
                tvDate.setText(selectedDate);
                validateNextButton();
            } else {
                Toast.makeText(BookingActivity.this, "Tanggal tidak tersedia di jadwal", Toast.LENGTH_SHORT).show();
            }
            
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));

        long today = cal.getTimeInMillis();
        long sevenDays = 7L * 24 * 60 * 60 * 1000;
        dialog.getDatePicker().setMinDate(today);
        dialog.getDatePicker().setMaxDate(today + sevenDays);
        dialog.show();
    }

    // Fungsi untuk pemilihan waktu booking
    private void showTimePicker() {
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Pilih tanggal terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }
        
        List<String> availableTimes = null;
        for (ScheduleDay day : scheduleData) {
            if (day.date.equals(selectedDate)) {
                availableTimes = day.availableTimes;
                break;
            }
        }
        
        if (availableTimes == null || availableTimes.isEmpty()) {
            Toast.makeText(this, "Tidak ada waktu tersedia", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] timesArray = availableTimes.toArray(new String[0]);
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pilih Waktu Mulai");
        builder.setItems(timesArray, (dialog, which) -> {
            String timeStr = timesArray[which];
            String[] parts = timeStr.split(":");
            if (parts.length == 2) {
                selectedStartHour = Integer.parseInt(parts[0]);
                selectedStartMin = Integer.parseInt(parts[1]);
                tvStartTime.setText(timeStr);
                updateEndTime();
                validateNextButton();
            }
        });
        builder.show();
    }

    private void selectDuration(int minutes, TextView selectedView) {
        selectedDurationMinutes = minutes;
        
        tvDur30m.setBackgroundResource(R.drawable.bg_input);
        tvDur1h.setBackgroundResource(R.drawable.bg_input);
        tvDur2h.setBackgroundResource(R.drawable.bg_input);
        tvDur3h.setBackgroundResource(R.drawable.bg_input);
        
        selectedView.setBackgroundResource(R.drawable.bg_location_selected);
        
        updateEndTime();
        updateTotalAmount(minutes);
        validateNextButton();
    }

    private void updateEndTime() {
        if (selectedStartHour == -1 || selectedStartMin == -1 || selectedDurationMinutes <= 0) {
            tvEndTime.setText("-");
            return;
        }
        
        int totalMins = (selectedStartHour * 60) + selectedStartMin + selectedDurationMinutes;
        int endHour = (totalMins / 60) % 24;
        int endMin = totalMins % 60;
        
        tvEndTime.setText(String.format(Locale.getDefault(), "%02d:%02d", endHour, endMin));
    }
    
    private void updateTotalAmount(int durationMinutes) {
        if (tvDurationSummary != null) {
            tvDurationSummary.setText(durationMinutes + " Menit");
        }
        if (pricePerHour > 0) {
            double multiplier = durationMinutes / 60.0;
            double total = pricePerHour * multiplier;
            tvTotalAmount.setText(String.format(Locale.getDefault(), "Rp %,.0f", total).replace(',', '.'));
        } else {
            tvTotalAmount.setText("Rp 0");
        }
    }

    private void validateNextButton() {
        boolean valid = false;
        if ("walk-in".equalsIgnoreCase(bookingType)) {
            valid = selectedDurationMinutes > 0;
        } else {
            valid = !selectedDate.isEmpty() 
                    && selectedStartHour != -1 
                    && selectedDurationMinutes > 0;
        }
            
        btnNextBooking.setEnabled(valid);
        btnNextBooking.setAlpha(valid ? 1.0f : 0.5f);
    }
}
