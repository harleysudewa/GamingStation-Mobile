package com.example.gamingstation.network.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class LocationsPayload {
    @SerializedName("locations")
    public List<Location> locations;
}
