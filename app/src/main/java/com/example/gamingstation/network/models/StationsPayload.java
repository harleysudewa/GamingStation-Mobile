package com.example.gamingstation.network.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class StationsPayload {
    @SerializedName("location_id")
    public String locationId;

    @SerializedName("stations")
    public List<Station> stations;
}
