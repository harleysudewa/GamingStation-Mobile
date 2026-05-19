package com.example.gamingstation.network.models;

import com.google.gson.annotations.SerializedName;

public class Station {
    @SerializedName("id")
    public String id;

    @SerializedName("station_name")
    public String stationName;

    @SerializedName("console_type")
    public String consoleType;

    @SerializedName("active")
    public Boolean active;

    @SerializedName("price_per_hour")
    public Long pricePerHour;

    @SerializedName("status")
    public String status;
}
