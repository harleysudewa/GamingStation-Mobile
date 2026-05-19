package com.example.gamingstation.network.models;

public class RegisterRequest {
    public String email;
    public String full_name;
    public String username;
    public String password;

    public RegisterRequest(String email, String fullName, String username, String password) {
        this.email = email;
        this.full_name = fullName;
        this.username = username;
        this.password = password;
    }
}

