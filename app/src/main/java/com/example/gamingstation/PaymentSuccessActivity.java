package com.example.gamingstation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class PaymentSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_payment_success);

        String orderId = getIntent().getStringExtra("ORDER_ID");
        long amount = getIntent().getLongExtra("PAYMENT_AMOUNT", 0);

        TextView tvOrderId = findViewById(R.id.tvSuccessOrderId);
        TextView tvTotal = findViewById(R.id.tvSuccessTotal);

        if (orderId != null) {
            tvOrderId.setText(orderId);
        }
        
        tvTotal.setText(String.format(Locale.getDefault(), "Rp %,d", amount).replace(',', '.'));

        findViewById(R.id.btnSuccessNext).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PaymentSuccessActivity.this, HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });

        findViewById(R.id.btnViewHistory).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PaymentSuccessActivity.this, HomeActivity.class);
                intent.putExtra("NAVIGATE_TO", "HISTORY");
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });
    }
}

