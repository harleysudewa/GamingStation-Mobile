package com.example.gamingstation.network.models;

import com.google.gson.annotations.SerializedName;

public class QrisPaymentRequest {
    @SerializedName("location_id")
    public String locationId;

    @SerializedName("station_id")
    public String stationId;

    @SerializedName("payment_amount")
    public long paymentAmount;

    @SerializedName("type")
    public String type;

    @SerializedName("console_type")
    public String consoleType;

    @SerializedName("customer_name")
    public String customerName;

    @SerializedName("booking_date")
    public String bookingDate;

    @SerializedName("booking_duration")
    public int bookingDuration;

    @SerializedName("booking_time")
    public String bookingTime;

    @SerializedName("username")
    public String username;
}
