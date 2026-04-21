package com.example.rubberinspection.auth;

import android.content.Context;
import android.content.SharedPreferences;

public class AttemptManager {

    private static final String PREF = "ATTEMPT_PREF";
    private static final String COUNT = "COUNT";
    private static final String LOCK_TIME = "LOCK_TIME";

    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_DURATION = 30 * 1000; // 30 seconds

    public static boolean isLocked(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        long lockUntil = sp.getLong(LOCK_TIME, 0);
        return System.currentTimeMillis() < lockUntil;
    }

    public static void registerFailure(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        int count = sp.getInt(COUNT, 0) + 1;

        if (count >= MAX_ATTEMPTS) {
            sp.edit()
                    .putLong(LOCK_TIME, System.currentTimeMillis() + LOCK_DURATION)
                    .putInt(COUNT, 0)
                    .apply();
        } else {
            sp.edit().putInt(COUNT, count).apply();
        }
    }

    public static void reset(Context context) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit().clear().apply();
    }
}

