package com.example.gamingstation.network.models;

import com.google.gson.annotations.SerializedName;

public class PaymentStatusPayload {
    @SerializedName("order_id")
    public String orderId;

    @SerializedName("payment_status")
    public String paymentStatus;

    @SerializedName("status")
    public String status;

    @SerializedName("payment_amount")
    public long paymentAmount;
}
