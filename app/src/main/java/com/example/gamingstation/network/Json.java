package com.example.gamingstation.network;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public final class Json {
    private static final Gson gson = new GsonBuilder().create();

    private Json() {}

    public static Gson get() {
        return gson;
    }
}

