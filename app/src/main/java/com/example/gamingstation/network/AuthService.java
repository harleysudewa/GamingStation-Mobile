package com.example.gamingstation.network;

import android.content.Context;

import com.example.gamingstation.R;
import com.example.gamingstation.network.models.ApiEnvelope;
import com.example.gamingstation.network.models.LoginRequest;
import com.example.gamingstation.network.models.LoginResponse;
import com.example.gamingstation.network.models.LogoutResponse;
import com.example.gamingstation.network.models.MeResponse;
import com.example.gamingstation.network.models.RegisterRequest;
import com.example.gamingstation.network.models.RegisterResponse;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public final class AuthService {
    private static final MediaType JSON_MEDIA = MediaType.get("application/json; charset=utf-8");

    private AuthService() {}

    public interface LoginCallback {
        void onSuccess(LoginResponse user);
        void onError(String message);
    }

    public interface RegisterCallback {
        void onSuccess(RegisterResponse user);
        void onError(String message);
    }

    public interface MeCallback {
        void onSuccess(MeResponse me);
        void onError(String message, int httpCode);
    }

    public interface LogoutCallback {
        void onSuccess();
        void onError(String message, int httpCode);
    }

    // Login Service
    public static void login(Context context, String username, String password, LoginCallback cb) {
        String baseUrl = context.getString(R.string.api_base_url);
        String url = baseUrl + "/auth/login";

        LoginRequest payload = new LoginRequest(username, password);
        String json = Json.get().toJson(payload);

        RequestBody body = RequestBody.create(json, JSON_MEDIA);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        ApiClient.get().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                cb.onError("Gagal terhubung ke server. Coba lagi.");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String raw = response.body() != null ? response.body().string() : "";
                Type type = TypeToken.getParameterized(ApiEnvelope.class, LoginResponse.class).getType();
                ApiEnvelope<LoginResponse> env = null;
                try {
                    env = Json.get().fromJson(raw, type);
                } catch (Exception ignored) {
                }

                if (!response.isSuccessful()) {
                    String msg = (env != null && env.message != null && !env.message.isEmpty())
                            ? env.message
                            : "Login gagal (" + response.code() + ")";
                    cb.onError(msg);
                    return;
                }

                if (env == null || env.payload == null || env.payload.sessionToken == null || env.payload.sessionToken.isEmpty()) {
                    cb.onError("Response server tidak valid.");
                    return;
                }

                cb.onSuccess(env.payload);
            }
        });
    }

    // Register Service
    public static void register(Context context, String email, String fullName, String username, String password, RegisterCallback cb) {
        String baseUrl = context.getString(R.string.api_base_url);
        String url = baseUrl + "/auth/register";

        RegisterRequest payload = new RegisterRequest(email, fullName, username, password);
        String json = Json.get().toJson(payload);

        RequestBody body = RequestBody.create(json, JSON_MEDIA);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        ApiClient.get().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                cb.onError("Gagal terhubung ke server. Coba lagi.");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String raw = response.body() != null ? response.body().string() : "";
                Type type = TypeToken.getParameterized(ApiEnvelope.class, RegisterResponse.class).getType();
                ApiEnvelope<RegisterResponse> env = null;
                try {
                    env = Json.get().fromJson(raw, type);
                } catch (Exception ignored) {
                }

                if (!response.isSuccessful()) {
                    String msg = (env != null && env.message != null && !env.message.isEmpty())
                            ? env.message
                            : "Register gagal (" + response.code() + ")";
                    cb.onError(msg);
                    return;
                }

                if (env == null || env.payload == null || env.payload.username == null || env.payload.username.isEmpty()) {
                    cb.onError("Response server tidak valid.");
                    return;
                }

                cb.onSuccess(env.payload);
            }
        });
    }

    // Profile Service
    public static void me(Context context, String username, String sessionToken, MeCallback cb) {
        String baseUrl = context.getString(R.string.api_base_url);
        String url = baseUrl + "/auth/me";

        RequestBody body = RequestBody.create("{}", JSON_MEDIA);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("X-Username", username)
                .addHeader("Authorization", "Bearer " + sessionToken)
                .build();

        ApiClient.get().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                cb.onError("Gagal terhubung ke server. Coba lagi.", -1);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String raw = response.body() != null ? response.body().string() : "";
                Type type = TypeToken.getParameterized(ApiEnvelope.class, MeResponse.class).getType();
                ApiEnvelope<MeResponse> env = null;
                try {
                    env = Json.get().fromJson(raw, type);
                } catch (Exception ignored) {
                }

                if (!response.isSuccessful()) {
                    String msg = (env != null && env.message != null && !env.message.isEmpty())
                            ? env.message
                            : "Gagal mengambil profil (" + response.code() + ")";
                    cb.onError(msg, response.code());
                    return;
                }

                if (env == null || env.payload == null || env.payload.username == null || env.payload.username.isEmpty()) {
                    cb.onError("Response server tidak valid.", response.code());
                    return;
                }

                cb.onSuccess(env.payload);
            }
        });
    }

    // Logout Service
    public static void logout(Context context, String username, String sessionToken, LogoutCallback cb) {
        String baseUrl = context.getString(R.string.api_base_url);
        String url = baseUrl + "/auth/logout";

        RequestBody body = RequestBody.create("{}", JSON_MEDIA);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("X-Username", username)
                .addHeader("Authorization", "Bearer " + sessionToken)
                .build();

        ApiClient.get().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                cb.onError("Gagal terhubung ke server. Coba lagi.", -1);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String raw = response.body() != null ? response.body().string() : "";
                Type type = TypeToken.getParameterized(ApiEnvelope.class, LogoutResponse.class).getType();
                ApiEnvelope<LogoutResponse> env = null;
                try {
                    env = Json.get().fromJson(raw, type);
                } catch (Exception ignored) {
                }

                if (!response.isSuccessful()) {
                    String msg = (env != null && env.message != null && !env.message.isEmpty())
                            ? env.message
                            : "Logout gagal (" + response.code() + ")";
                    cb.onError(msg, response.code());
                    return;
                }

                cb.onSuccess();
            }
        });
    }
}

