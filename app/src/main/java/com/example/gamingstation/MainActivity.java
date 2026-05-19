package com.example.gamingstation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.gamingstation.network.AuthService;
import com.example.gamingstation.network.models.LoginResponse;
import com.example.gamingstation.session.SessionManager;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);
        ProgressBar progress = findViewById(R.id.loginProgress);
        View btnLogin = findViewById(R.id.btnLogin);

        if (SessionManager.isLoggedIn(this)) {
            progress.setVisibility(View.VISIBLE);
            etUsername.setEnabled(false);
            etPassword.setEnabled(false);
            btnLogin.setEnabled(false);
            
            String user = SessionManager.getUsername(this);
            String token = SessionManager.getSessionToken(this);
            
            AuthService.me(this, user, token, new AuthService.MeCallback() {
                @Override
                public void onSuccess(com.example.gamingstation.network.models.MeResponse me) {
                    runOnUiThread(() -> {
                        if ("manager".equalsIgnoreCase(me.role)) {
                            SessionManager.clear(MainActivity.this);
                            progress.setVisibility(View.GONE);
                            etUsername.setEnabled(true);
                            etPassword.setEnabled(true);
                            btnLogin.setEnabled(true);
                            Toast.makeText(MainActivity.this, "Aplikasi ini hanya khusus pelanggan.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        progress.setVisibility(View.GONE);
                        Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                        startActivity(intent);
                        finish();
                    });
                }

                @Override
                public void onError(String message, int httpCode) {
                    runOnUiThread(() -> {
                        progress.setVisibility(View.GONE);
                        SessionManager.clear(MainActivity.this);
                        etUsername.setEnabled(true);
                        etPassword.setEnabled(true);
                        btnLogin.setEnabled(true);
                        Toast.makeText(MainActivity.this, "Sesi kedaluwarsa, silakan login kembali.", Toast.LENGTH_SHORT).show();
                    });
                }
            });
        }

        findViewById(R.id.btnLogin).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Username dan password wajib diisi.", Toast.LENGTH_SHORT).show();
                    return;
                }

                progress.setVisibility(View.VISIBLE);
                v.setEnabled(false);

                AuthService.login(MainActivity.this, username, password, new AuthService.LoginCallback() {
                    @Override
                    public void onSuccess(LoginResponse user) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if ("manager".equalsIgnoreCase(user.role)) {
                                    progress.setVisibility(View.GONE);
                                    v.setEnabled(true);
                                    Toast.makeText(MainActivity.this, "Aplikasi ini hanya khusus pelanggan.", Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                progress.setVisibility(View.GONE);
                                v.setEnabled(true);

                                SessionManager.saveSession(
                                        MainActivity.this,
                                        user.sessionToken,
                                        user.username,
                                        user.fullName,
                                        user.email
                                );

                                Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                                startActivity(intent);
                                finish();
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                progress.setVisibility(View.GONE);
                                v.setEnabled(true);
                                Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                });
            }
        });

        TextView tvGoToRegister = findViewById(R.id.tvGoToRegister);
        tvGoToRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }
}