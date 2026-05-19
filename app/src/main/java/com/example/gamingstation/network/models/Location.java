package com.example.gamingstation.network.models;

import com.google.gson.annotations.SerializedName;

public class Location {
    @SerializedName("id")
    public String id;

    @SerializedName("address")
    public String address;

    @SerializedName("location_name")
    public String locationName;

    @SerializedName("open_time")
    public String openTime;

    @SerializedName("close_time")
    public String closeTime;

    @SerializedName("active")
    public Boolean active;
}
