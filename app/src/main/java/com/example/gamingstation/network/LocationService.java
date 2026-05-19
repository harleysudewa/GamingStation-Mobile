package com.example.gamingstation.network;

import android.content.Context;

import com.example.gamingstation.R;
import com.example.gamingstation.network.models.ApiEnvelope;
import com.example.gamingstation.network.models.LocationsPayload;
import com.example.gamingstation.network.models.SchedulePayload;
import com.example.gamingstation.network.models.StationsPayload;
import com.example.gamingstation.session.SessionManager;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Request;
import okhttp3.Response;

public final class LocationService {

    private LocationService() {}

    public interface GetLocationsCallback {
        void onSuccess(LocationsPayload payload);
        void onError(String message);
    }

    // Get Active Locations Service
    public static void getLocations(Context context, GetLocationsCallback cb) {
        String baseUrl = context.getString(R.string.api_base_url);
        String url = baseUrl + "/locations";

        Request request = new Request.Builder()
                .url(url)
                .addHeader("X-Username", SessionManager.getUsername(context) != null ? SessionManager.getUsername(context) : "")
                .addHeader("X-Session-Token", SessionManager.getSessionToken(context) != null ? SessionManager.getSessionToken(context) : "")
                .get()
                .build();

        ApiClient.get().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                cb.onError("Gagal terhubung ke server. Coba lagi.");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String raw = response.body() != null ? response.body().string() : "";
                Type type = TypeToken.getParameterized(ApiEnvelope.class, LocationsPayload.class).getType();
                ApiEnvelope<LocationsPayload> env = null;

                try {
                    env = Json.get().fromJson(raw, type);
                } catch (Exception ignored) {
                }

                if (!response.isSuccessful()) {
                    String msg = (env != null && env.message != null && !env.message.isEmpty())
                            ? env.message
                            : "Gagal mengambil daftar lokasi (" + response.code() + ")";
                    cb.onError(msg);
                    return;
                }

                if (env == null || env.payload == null || env.payload.locations == null) {
                    cb.onError("Response server tidak valid.");
                    return;
                }

                cb.onSuccess(env.payload);
            }
        });
    }

    public interface GetStationsCallback {
        void onSuccess(StationsPayload payload);
        void onError(String message);
    }

    // Get Active Stations Service
    public static void getStations(Context context, String locationId, GetStationsCallback cb) {
        String baseUrl = context.getString(R.string.api_base_url);
        String url = baseUrl + "/locations/" + locationId + "/stations";

        Request request = new Request.Builder()
                .url(url)
                .addHeader("X-Username", SessionManager.getUsername(context) != null ? SessionManager.getUsername(context) : "")
                .addHeader("X-Session-Token", SessionManager.getSessionToken(context) != null ? SessionManager.getSessionToken(context) : "")
                .get()
                .build();

        ApiClient.get().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                cb.onError("Gagal terhubung ke server. Coba lagi.");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String raw = response.body() != null ? response.body().string() : "";
                Type type = TypeToken.getParameterized(ApiEnvelope.class, StationsPayload.class).getType();
                ApiEnvelope<StationsPayload> env = null;

                try {
                    env = Json.get().fromJson(raw, type);
                } catch (Exception ignored) {
                }

                if (!response.isSuccessful()) {
                    String msg = (env != null && env.message != null && !env.message.isEmpty())
                            ? env.message
                            : "Gagal mengambil daftar station (" + response.code() + ")";
                    cb.onError(msg);
                    return;
                }

                if (env == null || env.payload == null || env.payload.stations == null) {
                    cb.onError("Response server tidak valid.");
                    return;
                }

                cb.onSuccess(env.payload);
            }
        });
    }

    public interface GetScheduleCallback {
        void onSuccess(SchedulePayload payload);
        void onError(String message);
    }

    // Get Station Schedule Service
    public static void getStationSchedule(Context context, String locationId, String stationId, GetScheduleCallback cb) {
        String baseUrl = context.getString(R.string.api_base_url);
        String url = baseUrl + "/locations/" + locationId + "/stations/" + stationId + "/schedule";

        Request request = new Request.Builder()
                .url(url)
                .addHeader("X-Username", SessionManager.getUsername(context) != null ? SessionManager.getUsername(context) : "")
                .addHeader("X-Session-Token", SessionManager.getSessionToken(context) != null ? SessionManager.getSessionToken(context) : "")
                .get()
                .build();

        ApiClient.get().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                cb.onError("Gagal terhubung ke server. Coba lagi.");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String raw = response.body() != null ? response.body().string() : "";
                Type type = TypeToken.getParameterized(ApiEnvelope.class, SchedulePayload.class).getType();
                ApiEnvelope<SchedulePayload> env = null;

                try {
                    env = Json.get().fromJson(raw, type);
                } catch (Exception ignored) {
                }

                if (!response.isSuccessful()) {
                    String msg = (env != null && env.message != null && !env.message.isEmpty())
                            ? env.message
                            : "Gagal mengambil jadwal station (" + response.code() + ")";
                    cb.onError(msg);
                    return;
                }

                if (env == null || env.payload == null || env.payload.schedule == null) {
                    cb.onError("Response server tidak valid.");
                    return;
                }

                cb.onSuccess(env.payload);
            }
        });
    }
}
