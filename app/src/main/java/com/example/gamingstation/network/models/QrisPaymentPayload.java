package com.example.gamingstation.network.models;

import com.google.gson.annotations.SerializedName;

public class QrisPaymentPayload {
    @SerializedName("expiry_time")
    public String expiryTime;

    @SerializedName("order_id")
    public String orderId;

    @SerializedName("payment_type")
    public String paymentType;

    @SerializedName("qr_url")
    public String qrUrl;
}
