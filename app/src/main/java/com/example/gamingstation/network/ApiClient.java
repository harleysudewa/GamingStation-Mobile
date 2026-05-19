package com.example.gamingstation.network;

import okhttp3.OkHttpClient;

public final class ApiClient {
    private static OkHttpClient instance;

    private ApiClient() {}

    public static OkHttpClient get() {
        if (instance == null) {
            instance = new OkHttpClient.Builder()
                    .retryOnConnectionFailure(true)
                    .build();
        }
        return instance;
    }
}

