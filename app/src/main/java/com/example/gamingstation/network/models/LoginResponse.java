package com.example.gamingstation.network.models;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    @SerializedName("email")
    public String email;

    @SerializedName("full_name")
    public String fullName;

    @SerializedName("username")
    public String username;

    @SerializedName("role")
    public String role;

    @SerializedName("session_token")
    public String sessionToken;

    @SerializedName("session_expires_at")
    public String sessionExpiresAt;
}

