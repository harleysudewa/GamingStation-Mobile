package com.example.gamingstation.network.models;

import com.google.gson.annotations.SerializedName;

public class Transaction {

    @SerializedName("order_id")
    public String orderId;

    @SerializedName("location_id")
    public String locationId;

    @SerializedName("station_id")
    public String stationId;
    
    @SerializedName("console_type")
    public String consoleType;

    @SerializedName("type")
    public String type;

    @SerializedName("status")
    public String status;

    @SerializedName("payment_status")
    public String paymentStatus;

    @SerializedName("payment_amount")
    public Long paymentAmount;

    @SerializedName("booking_date")
    public String bookingDate;

    @SerializedName("booking_time")
    public String bookingTime;

    @SerializedName("booking_duration")
    public Integer bookingDuration;

    @SerializedName("location_name")
    public String locationName;
    
    @SerializedName("station_name")
    public String stationName;

    @SerializedName("price_per_hour")
    public Double pricePerHour;
}
