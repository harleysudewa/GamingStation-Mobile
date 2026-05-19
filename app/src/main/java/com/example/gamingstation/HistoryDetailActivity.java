package com.example.gamingstation;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gamingstation.network.PaymentService;
import com.example.gamingstation.network.models.QrisPaymentPayload;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HistoryDetailActivity extends AppCompatActivity {

    private TextView tvDetailLocation, tvDetailConsole, tvDetailStation;
    private TextView tvDetailOrderId, tvDetailType, tvDetailDate, tvDetailTime, tvDetailDuration, tvDetailStatus, tvDetailAmount;
    private TextView tvRemainingTitle, tvRemainingTime;
    private Button btnExtendTime;
    private CountDownTimer countDownTimer;

    private String orderId, locationId, stationId, consoleType, type, status, bookingDate, bookingTime;
    private long paymentAmount;
    private long pricePerHour;
    private int bookingDuration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history_detail);

        initViews();
        getIntentData();
        setupUI();
        setupListeners();
    }

    private void initViews() {
        tvDetailLocation = findViewById(R.id.tvDetailLocation);
        tvDetailConsole = findViewById(R.id.tvDetailConsole);
        tvDetailStation = findViewById(R.id.tvDetailStation);
        tvDetailOrderId = findViewById(R.id.tvDetailOrderId);
        tvDetailType = findViewById(R.id.tvDetailType);
        tvDetailDate = findViewById(R.id.tvDetailDate);
        tvDetailTime = findViewById(R.id.tvDetailTime);
        tvDetailDuration = findViewById(R.id.tvDetailDuration);
        tvDetailStatus = findViewById(R.id.tvDetailStatus);
        tvDetailAmount = findViewById(R.id.tvDetailAmount);
        tvRemainingTitle = findViewById(R.id.tvRemainingTitle);
        tvRemainingTime = findViewById(R.id.tvRemainingTime);
        btnExtendTime = findViewById(R.id.btnExtendTime);
    }

    private void getIntentData() {
        Intent intent = getIntent();
        orderId = intent.getStringExtra("ORDER_ID");
        locationId = intent.getStringExtra("LOCATION_ID");
        String locationName = intent.getStringExtra("LOCATION_NAME");
        stationId = intent.getStringExtra("STATION_ID");
        String stationName = intent.getStringExtra("STATION_NAME");
        consoleType = intent.getStringExtra("CONSOLE_TYPE");
        type = intent.getStringExtra("TYPE");
        status = intent.getStringExtra("STATUS");
        paymentAmount = intent.getLongExtra("PAYMENT_AMOUNT", 0);
        pricePerHour = intent.getLongExtra("PRICE_PER_HOUR", 0);
        bookingDuration = intent.getIntExtra("BOOKING_DURATION", 0);
        bookingDate = intent.getStringExtra("BOOKING_DATE");
        bookingTime = intent.getStringExtra("BOOKING_TIME");
        // Use name if available, fallback to ID
        if (locationName != null && !locationName.isEmpty()) locationId = locationName;
        if (stationName != null && !stationName.isEmpty()) stationId = stationName;
    }

    private void setupUI() {
        tvDetailOrderId.setText(orderId != null ? orderId : "-");
        tvDetailLocation.setText(locationId != null ? locationId : "-");
        tvDetailConsole.setText(consoleType != null ? consoleType : "-");
        tvDetailStation.setText(stationId != null ? stationId : "-");
        tvDetailType.setText("walk-in".equalsIgnoreCase(type) ? "Walk-In" : "Booking");

        // Date
        tvDetailDate.setText(bookingDate != null && !bookingDate.isEmpty() ? bookingDate : "-");

        // Time range
        tvDetailTime.setText(computeTimeRange(bookingTime, bookingDuration));

        // Duration
        int h = bookingDuration / 60;
        int m = bookingDuration % 60;
        if (h > 0 && m > 0) tvDetailDuration.setText(h + " Jam " + m + " Menit");
        else if (h > 0) tvDetailDuration.setText(h + " Jam");
        else tvDetailDuration.setText(m + " Menit");

        // Status with color
        tvDetailStatus.setText(status != null ? status.toUpperCase() : "-");
        if ("completed".equalsIgnoreCase(status)) {
            tvDetailStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"));
        } else if ("cancelled".equalsIgnoreCase(status) || "failed".equalsIgnoreCase(status)) {
            tvDetailStatus.setTextColor(android.graphics.Color.parseColor("#F44336"));
        } else if ("upcoming".equalsIgnoreCase(status) || "ongoing".equalsIgnoreCase(status)) {
            tvDetailStatus.setTextColor(android.graphics.Color.parseColor("#2196F3"));
        }

        // Amount
        tvDetailAmount.setText(String.format(Locale.getDefault(), "Rp %,d", paymentAmount).replace(',', '.'));

        // Timer countdown untuk rental yang sedang ongoing (Walk-in/Booking)
        boolean isOngoingRental = "ongoing".equalsIgnoreCase(status);
        if (isOngoingRental && bookingDate != null && bookingTime != null && !bookingDate.isEmpty() && !bookingTime.isEmpty()) {
            startLiveCountdown();
        } else {
            tvRemainingTitle.setVisibility(View.GONE);
            tvRemainingTime.setVisibility(View.GONE);
            btnExtendTime.setVisibility(View.GONE);
        }
    }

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

    // Fungsi timer countdown lokal aplikasi
    private void startLiveCountdown() {
        try {
            SimpleDateFormat sdf;
            if (bookingTime != null && bookingTime.matches("\\d{2}:\\d{2}:\\d{2}")) {
                sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            } else {
                sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            }
            sdf.setLenient(false);
            Date startDate = sdf.parse(bookingDate + " " + bookingTime);
            if (startDate != null) {
                long endMillis = startDate.getTime() + (bookingDuration * 60L * 1000L);
                long leftMillis = endMillis - System.currentTimeMillis();

                if (leftMillis > 0) {
                    countDownTimer = new CountDownTimer(leftMillis, 1000) {
                        @Override
                        public void onTick(long millisUntilFinished) {
                            long totalSecs = millisUntilFinished / 1000;
                            long hours = totalSecs / 3600;
                            long minutes = (totalSecs % 3600) / 60;
                            long seconds = totalSecs % 60;
                            tvRemainingTime.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds));
                        }

                        @Override
                        public void onFinish() {
                            tvRemainingTime.setText("00:00:00");
                            btnExtendTime.setEnabled(false);
                            tvRemainingTitle.setText("Waktu habis, terima kasih telah bermain!");
                        }
                    }.start();
                } else {
                    tvRemainingTime.setText("00:00:00");
                    btnExtendTime.setEnabled(false);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            tvRemainingTime.setText("--:--:--");
        }
    }

    private void setupListeners() {
        findViewById(R.id.btnBackHistoryDetail).setOnClickListener(v -> finish());

        btnExtendTime.setOnClickListener(v -> showExtensionDialog());
    }

    private void showExtensionDialog() {
        long hourlyPrice;
        if (pricePerHour > 0) {
            hourlyPrice = pricePerHour;
        } else if (paymentAmount > 0 && bookingDuration > 0) {
            double multiplier = bookingDuration / 60.0;
            hourlyPrice = (long) (paymentAmount / multiplier);
        } else {
            hourlyPrice = 40000; // Fallback Default
        }

        final long basePrice = hourlyPrice;
        String[] options = {"1 Jam (Rp " + String.format(Locale.getDefault(), "%,d", basePrice).replace(',', '.') + ")", 
                            "2 Jam (Rp " + String.format(Locale.getDefault(), "%,d", basePrice * 2).replace(',', '.') + ")"};
        final int[] durations = {60, 120};

        new AlertDialog.Builder(this)
                .setTitle("Pilih Durasi Tambahan")
                .setItems(options, (dialog, which) -> {
                    processExtension(durations[which], basePrice * (which + 1));
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void processExtension(int extendMinutes, long costAmount) {
        btnExtendTime.setEnabled(false);
        Toast.makeText(this, "Memproses data..", Toast.LENGTH_SHORT).show();

        PaymentService.extendPlaytime(this, orderId, costAmount, extendMinutes, new PaymentService.ChargeQrisCallback() {
            @Override
            public void onSuccess(QrisPaymentPayload payload) {
                runOnUiThread(() -> {
                    btnExtendTime.setEnabled(true);
                    Intent intent = new Intent(HistoryDetailActivity.this, QrisActivity.class);
                    // Inject variabel untuk langsung ke halaman pembayaran QRIS
                    intent.putExtra("PRE_GENERATED_QR", true);
                    intent.putExtra("PRE_ORDER_ID", payload.orderId);
                    intent.putExtra("PRE_QR_URL", payload.qrUrl);
                    intent.putExtra("PRE_EXPIRY_TIME", payload.expiryTime);
                    intent.putExtra("PAYMENT_AMOUNT", costAmount);
                    intent.putExtra("STATION_ID", stationId);
                    intent.putExtra("BOOKING_DURATION", extendMinutes);
                    startActivity(intent);
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    btnExtendTime.setEnabled(true);
                    Toast.makeText(HistoryDetailActivity.this, message, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}

