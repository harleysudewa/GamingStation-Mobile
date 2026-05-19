package com.example.gamingstation.network;

import android.content.Context;

import com.example.gamingstation.R;
import com.example.gamingstation.network.models.ApiEnvelope;
import com.example.gamingstation.network.models.PaymentStatusPayload;
import com.example.gamingstation.network.models.QrisPaymentPayload;
import com.example.gamingstation.network.models.QrisPaymentRequest;
import com.example.gamingstation.session.SessionManager;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class PaymentService {

    public interface ChargeQrisCallback {
        void onSuccess(QrisPaymentPayload payload);
        void onError(String message);
    }

    // Book Slot and QRIS Payment Service
    public static void chargeQris(Context context, QrisPaymentRequest requestBody, ChargeQrisCallback cb) {
        String baseUrl = context.getString(R.string.api_base_url);
        String url = baseUrl + "/payments/qris";

        String json = Json.get().toJson(requestBody);
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));

        Request request = new Request.Builder()
                .url(url)
                .addHeader("X-Username", SessionManager.getUsername(context) != null ? SessionManager.getUsername(context) : "")
                .addHeader("X-Session-Token", SessionManager.getSessionToken(context) != null ? SessionManager.getSessionToken(context) : "")
                .post(body)
                .build();

        ApiClient.get().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                cb.onError("Gagal terhubung ke server pembayaran.");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String raw = response.body() != null ? response.body().string() : "";
                Type type = TypeToken.getParameterized(ApiEnvelope.class, QrisPaymentPayload.class).getType();
                ApiEnvelope<QrisPaymentPayload> env = null;

                try {
                    env = Json.get().fromJson(raw, type);
                } catch (Exception ignored) {
                }

                if (!response.isSuccessful()) {
                    String msg = (env != null && env.message != null && !env.message.isEmpty())
                            ? env.message
                            : "Pembayaran gagal diproses (" + response.code() + ")";
                    cb.onError(msg);
                    return;
                }

                if (env == null || env.payload == null || env.payload.qrUrl == null) {
                    cb.onError("Response pembayaran tidak valid.");
                    return;
                }

                cb.onSuccess(env.payload);
            }
        });
    }

    public interface CheckStatusCallback {
        void onSuccess(PaymentStatusPayload payload);
        void onError(String message);
    }

    // Check Payment Status Service
    public static void checkPaymentStatus(Context context, String orderId, CheckStatusCallback cb) {
        String baseUrl = context.getString(R.string.api_base_url);
        String url = baseUrl + "/payments/status/" + orderId;

        Request request = new Request.Builder()
                .url(url)
                .addHeader("X-Username", SessionManager.getUsername(context) != null ? SessionManager.getUsername(context) : "")
                .addHeader("X-Session-Token", SessionManager.getSessionToken(context) != null ? SessionManager.getSessionToken(context) : "")
                .get()
                .build();

        ApiClient.get().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                cb.onError("Gagal mengecek status pembayaran.");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String raw = response.body() != null ? response.body().string() : "";
                Type type = TypeToken.getParameterized(ApiEnvelope.class, PaymentStatusPayload.class).getType();
                ApiEnvelope<PaymentStatusPayload> env = null;

                try {
                    env = Json.get().fromJson(raw, type);
                } catch (Exception ignored) {
                }

                if (!response.isSuccessful() || env == null || env.payload == null) {
                    cb.onError("Respon status pembayaran tidak valid.");
                    return;
                }

                cb.onSuccess(env.payload);
            }
        });
    }

    // Extend Rental Session Service
    public static void extendPlaytime(Context context, String parentOrderId, long paymentAmount, int durationMinutes, ChargeQrisCallback cb) {
        String baseUrl = context.getString(R.string.api_base_url);
        String url = baseUrl + "/payments/qris/extend";

        // Create an anonymous class/JSON string for simple body requirements
        String json = String.format(java.util.Locale.US, "{\"parent_order_id\":\"%s\", \"payment_amount\":%d, \"extension_duration\":%d}", 
                parentOrderId, paymentAmount, durationMinutes);
        
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request request = new Request.Builder()
                .url(url)
                .addHeader("X-Username", SessionManager.getUsername(context) != null ? SessionManager.getUsername(context) : "")
                .addHeader("X-Session-Token", SessionManager.getSessionToken(context) != null ? SessionManager.getSessionToken(context) : "")
                .post(body)
                .build();

        ApiClient.get().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                cb.onError("Gagal menghubungi server untuk perpanjangan waktu.");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String raw = response.body() != null ? response.body().string() : "";
                Type type = TypeToken.getParameterized(ApiEnvelope.class, QrisPaymentPayload.class).getType();
                ApiEnvelope<QrisPaymentPayload> env = null;

                try {
                    env = Json.get().fromJson(raw, type);
                } catch (Exception ignored) {
                }

                if (!response.isSuccessful()) {
                    String msg = (env != null && env.message != null && !env.message.isEmpty())
                            ? env.message
                            : "Gagal memproses perpanjangan (" + response.code() + ")";
                    cb.onError(msg);
                    return;
                }

                if (env == null || env.payload == null || env.payload.qrUrl == null) {
                    cb.onError("Data QR perpanjangan tidak valid.");
                    return;
                }

                cb.onSuccess(env.payload);
            }
        });
    }
}
