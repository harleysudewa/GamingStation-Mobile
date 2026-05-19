package com.example.gamingstation.network;

import android.content.Context;

import com.example.gamingstation.R;
import com.example.gamingstation.network.models.ApiEnvelope;
import com.example.gamingstation.network.models.Transaction;
import com.example.gamingstation.session.SessionManager;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Request;
import okhttp3.Response;

public class UserService {

    public interface GetBookingsCallback {
        void onSuccess(List<Transaction> transactions);
        void onError(String message);
    }

    // User Bookings Service
    public static void getUserBookings(Context context, GetBookingsCallback cb) {
        String baseUrl = context.getString(R.string.api_base_url);
        String url = baseUrl + "/user/bookings";

        String username = SessionManager.getUsername(context);
        String sessionToken = SessionManager.getSessionToken(context);

        if (username == null) username = "";
        if (sessionToken == null) sessionToken = "";

        Request request = new Request.Builder()
                .url(url)
                .header("X-Username", username)
                .header("X-Session-Token", sessionToken)
                .get()
                .build();

        ApiClient.get().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                cb.onError("Gagal terhubung ke server riwayat.");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String raw = response.body() != null ? response.body().string() : "";

                Type type = TypeToken.getParameterized(ApiEnvelope.class, TypeToken.getParameterized(List.class, Transaction.class).getType()).getType();
                ApiEnvelope<List<Transaction>> env = null;

                try {
                    env = Json.get().fromJson(raw, type);
                } catch (Exception ignored) {
                }

                if (!response.isSuccessful()) {
                    String msg = (env != null && env.message != null && !env.message.isEmpty())
                            ? env.message
                            : "Gagal mengambil riwayat (" + response.code() + ")";
                    cb.onError(msg);
                    return;
                }

                if (env == null || env.payload == null) {
                    cb.onError("Format riwayat tidak valid.");
                    return;
                }

                cb.onSuccess(env.payload);
            }
        });
    }
}
