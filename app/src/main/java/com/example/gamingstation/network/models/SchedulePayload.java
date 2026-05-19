package com.example.gamingstation.network.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class SchedulePayload {
    @SerializedName("location_id")
    public String locationId;

    @SerializedName("station_id")
    public String stationId;

    @SerializedName("schedule")
    public List<ScheduleDay> schedule;
}
