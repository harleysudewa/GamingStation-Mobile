package com.example.gamingstation.session;

import android.content.Context;
import android.content.SharedPreferences;

public final class SessionManager {
    private static final String PREFS = "gamingstation_prefs";
    private static final String KEY_SESSION_TOKEN = "session_token";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_EMAIL = "email";

    private SessionManager() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void saveSession(Context context, String sessionToken, String username, String fullName, String email) {
        prefs(context).edit()
                .putString(KEY_SESSION_TOKEN, sessionToken)
                .putString(KEY_USERNAME, username)
                .putString(KEY_FULL_NAME, fullName)
                .putString(KEY_EMAIL, email)
                .apply();
    }

    public static String getSessionToken(Context context) {
        return prefs(context).getString(KEY_SESSION_TOKEN, null);
    }

    public static String getUsername(Context context) {
        return prefs(context).getString(KEY_USERNAME, null);
    }

    public static String getFullName(Context context) {
        return prefs(context).getString(KEY_FULL_NAME, null);
    }

    public static String getEmail(Context context) {
        return prefs(context).getString(KEY_EMAIL, null);
    }

    public static boolean isLoggedIn(Context context) {
        String token = getSessionToken(context);
        return token != null && !token.trim().isEmpty();
    }

    public static void clear(Context context) {
        prefs(context).edit().clear().apply();
    }
}

