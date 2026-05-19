package com.example.gamingstation.network.models;

import com.google.gson.annotations.SerializedName;

public class ApiEnvelope<T> {
    @SerializedName("payload")
    public T payload;

    @SerializedName("message")
    public String message;

    @SerializedName("status_code")
    public Integer statusCode;
}

