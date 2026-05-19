package com.example.gamingstation.network.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ScheduleDay {
    @SerializedName("date")
    public String date;

    @SerializedName("available_times")
    public List<String> availableTimes;
}
