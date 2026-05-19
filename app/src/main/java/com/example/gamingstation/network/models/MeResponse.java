package com.example.gamingstation.network.models;

import com.google.gson.annotations.SerializedName;

public class MeResponse {
    @SerializedName("email")
    public String email;

    @SerializedName("full_name")
    public String fullName;

    @SerializedName("username")
    public String username;

    @SerializedName("role")
    public String role;

    // Bisa berupa timestamp/object/string tergantung backend
    @SerializedName("last_login")
    public Object lastLogin;
}

