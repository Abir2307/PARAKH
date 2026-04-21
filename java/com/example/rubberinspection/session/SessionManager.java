package com.example.rubberinspection.session;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF = "app_session";
    private static final String KEY_LOGIN = "logged_in";

    public static void setLoggedIn(Context c, boolean value) {
        SharedPreferences.Editor editor =
                c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit();
        editor.putBoolean(KEY_LOGIN, value);
        editor.apply();
    }

    public static boolean isLoggedIn(Context c) {
        if (c == null) return false;
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .getBoolean(KEY_LOGIN, false);
    }

    public static void logout(Context c) {
        setLoggedIn(c, false);
    }
}

