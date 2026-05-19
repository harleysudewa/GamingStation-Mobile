package com.example.gamingstation;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gamingstation.network.ApiClient;
import com.example.gamingstation.network.PaymentService;
import com.example.gamingstation.network.models.PaymentStatusPayload;
import com.example.gamingstation.network.models.QrisPaymentPayload;
import com.example.gamingstation.network.models.QrisPaymentRequest;
import com.example.gamingstation.session.SessionManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Request;
import okhttp3.Response;

public class QrisActivity extends AppCompatActivity {

    private ProgressBar progressBarQris;
    private LinearLayout qrisContent;
    private TextView tvOrderId;
    private TextView tvExpiryTime;
    private ImageView imgQris;
    private TextView tvQrisTotal;
    private Button btnCheckStatus;

    private QrisPaymentRequest paymentRequest;
    
    private String currentOrderId;
    private Timer pollingTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_qris);

        initViews();
        buildPaymentRequestFromIntent();
        setupListeners();
        
        Intent intent = getIntent();
        if (intent.getBooleanExtra("PRE_GENERATED_QR", false)) {
            currentOrderId = intent.getStringExtra("PRE_ORDER_ID");
            tvOrderId.setText(currentOrderId);
            startCountdownTimer(intent.getStringExtra("PRE_EXPIRY_TIME"));
            downloadAndDisplayQrCode(intent.getStringExtra("PRE_QR_URL"));
        } else {
            processPayment();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopPolling();
        if (expiryTimer != null) {
            expiryTimer.cancel();
            expiryTimer = null;
        }
    }
    
    private void initViews() {
        progressBarQris = findViewById(R.id.progressBarQris);
        qrisContent = findViewById(R.id.qrisContent);
        tvOrderId = findViewById(R.id.tvOrderId);
        tvExpiryTime = findViewById(R.id.tvExpiryTime);
        imgQris = findViewById(R.id.imgQris);
        tvQrisTotal = findViewById(R.id.tvQrisTotal);
        btnCheckStatus = findViewById(R.id.btnCheckStatus);
    }
    
    private void buildPaymentRequestFromIntent() {
        Intent intent = getIntent();
        paymentRequest = new QrisPaymentRequest();
        
        paymentRequest.locationId = intent.getStringExtra("LOCATION_ID");
        paymentRequest.stationId = intent.getStringExtra("STATION_ID");
        
        long amountFromIntent = intent.getLongExtra("PAYMENT_AMOUNT", 0);
        if (amountFromIntent > 0) {
            paymentRequest.paymentAmount = amountFromIntent;
            paymentRequest.bookingDuration = intent.getIntExtra("BOOKING_DURATION", 0);
        } else {
            long pricePerHour = intent.getLongExtra("PRICE_PER_HOUR", 0);
            paymentRequest.bookingDuration = intent.getIntExtra("BOOKING_DURATION", 0);
            
            double multiplier = paymentRequest.bookingDuration / 60.0;
            paymentRequest.paymentAmount = (long) (pricePerHour * multiplier);
        }
        
        paymentRequest.consoleType = intent.getStringExtra("CONSOLE_TYPE");
        paymentRequest.customerName = SessionManager.getFullName(this);
        if (paymentRequest.customerName == null || paymentRequest.customerName.isEmpty()) {
            paymentRequest.customerName = "Guest";
        }

        paymentRequest.username = SessionManager.getUsername(this);
        
        String bookingType = intent.getStringExtra("BOOKING_TYPE");
        paymentRequest.type = bookingType != null ? bookingType : "booking";
        
        paymentRequest.bookingDate = intent.getStringExtra("BOOKING_DATE");
        paymentRequest.bookingTime = intent.getStringExtra("BOOKING_START");
        
        tvQrisTotal.setText(String.format(Locale.getDefault(), "Rp %,d", paymentRequest.paymentAmount).replace(',', '.'));
    }
    private CountDownTimer expiryTimer;
    
    private void processPayment() {
        if (paymentRequest.paymentAmount <= 0) {
            Toast.makeText(this, "Jumlah pembayaran tidak valid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        PaymentService.chargeQris(this, paymentRequest, new PaymentService.ChargeQrisCallback() {
            @Override
            public void onSuccess(QrisPaymentPayload payload) {
                runOnUiThread(() -> {
                    currentOrderId = payload.orderId;
                    tvOrderId.setText(payload.orderId);
                    
                    startCountdownTimer(payload.expiryTime);
                    
                    downloadAndDisplayQrCode(payload.qrUrl);
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    Toast.makeText(QrisActivity.this, message, Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }
    
    private void startCountdownTimer(String expiryTimeString) {
        if (expiryTimeString == null || expiryTimeString.isEmpty()) return;
        
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            java.util.Date expiryDate = sdf.parse(expiryTimeString);
            
            if (expiryDate != null) {
                long timeLeftInMillis = expiryDate.getTime() - System.currentTimeMillis();
                
                if (timeLeftInMillis > 0) {
                    if (expiryTimer != null) expiryTimer.cancel();
                    
                    expiryTimer = new android.os.CountDownTimer(timeLeftInMillis, 1000) {
                        @Override
                        public void onTick(long millisUntilFinished) {
                            long totalSeconds = millisUntilFinished / 1000;
                            long minutes = totalSeconds / 60;
                            long seconds = totalSeconds % 60;
                            tvExpiryTime.setText(String.format(Locale.getDefault(), "Waktu tersisa: %02d:%02d", minutes, seconds));
                        }

                        @Override
                        public void onFinish() {
                            tvExpiryTime.setText("Waktu pembayaran telah habis.");
                            stopPolling();
                            
                            android.content.Intent fallbackIntent = new android.content.Intent(QrisActivity.this, com.example.gamingstation.PaymentFailedActivity.class);
                            startActivity(fallbackIntent);
                            finish();
                        }
                    }.start();
                } else {
                    tvExpiryTime.setText("Waktu pembayaran telah habis.");
                }
            }
        } catch (java.text.ParseException e) {
            e.printStackTrace();
            tvExpiryTime.setText("Berlaku hingga: " + expiryTimeString);
        }
    }
    
    private void downloadAndDisplayQrCode(String qrUrl) {
        if (qrUrl == null || qrUrl.isEmpty()) {
            progressBarQris.setVisibility(View.GONE);
            qrisContent.setVisibility(View.VISIBLE);
            return;
        }

        Request request = new Request.Builder().url(qrUrl).build();
        ApiClient.get().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    progressBarQris.setVisibility(View.GONE);
                    qrisContent.setVisibility(View.VISIBLE);
                    Toast.makeText(QrisActivity.this, "Gagal memuat gambar QR.", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    InputStream inputStream = response.body().byteStream();
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                    runOnUiThread(() -> {
                        imgQris.setImageBitmap(bitmap);
                        progressBarQris.setVisibility(View.GONE);
                        qrisContent.setVisibility(View.VISIBLE);
                        
                        startPolling();
                    });
                } else {
                    runOnUiThread(() -> {
                        progressBarQris.setVisibility(View.GONE);
                        qrisContent.setVisibility(View.VISIBLE);
                    });
                }
            }
        });
    }

    private void startPolling() {
        stopPolling();
        pollingTimer = new Timer();
        pollingTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                checkStatus(false);
            }
        }, 5000, 5000);
    }
    
    private void stopPolling() {
        if (pollingTimer != null) {
            pollingTimer.cancel();
            pollingTimer = null;
        }
    }

    private void checkStatus(boolean showToast) {
        if (currentOrderId == null) return;
        
        PaymentService.checkPaymentStatus(this, currentOrderId, new PaymentService.CheckStatusCallback() {
            @Override
            public void onSuccess(PaymentStatusPayload payload) {
                runOnUiThread(() -> {
                    if ("success".equalsIgnoreCase(payload.paymentStatus) || "settlement".equalsIgnoreCase(payload.paymentStatus)) {
                        stopPolling();
                        Toast.makeText(QrisActivity.this, "Pembayaran Berhasil!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(QrisActivity.this, PaymentSuccessActivity.class);
                        intent.putExtra("ORDER_ID", currentOrderId);
                        intent.putExtra("PAYMENT_AMOUNT", payload.paymentAmount > 0 ? payload.paymentAmount : paymentRequest.paymentAmount);
                        intent.putExtra("STATION_ID", paymentRequest.stationId);
                        intent.putExtra("DURATION", paymentRequest.bookingDuration);
                        startActivity(intent);
                        finish();
                    } else if (showToast) {
                        Toast.makeText(QrisActivity.this, "Status: " + payload.paymentStatus, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String message) {
                if (showToast) {
                    runOnUiThread(() -> Toast.makeText(QrisActivity.this, message, Toast.LENGTH_SHORT).show());
                }
            }
        });
    }

    private void setupListeners() {
        btnCheckStatus.setOnClickListener(v -> checkStatus(true));
    }
}

