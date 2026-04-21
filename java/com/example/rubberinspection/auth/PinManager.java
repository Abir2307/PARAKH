package com.example.rubberinspection.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.annotation.RequiresApi;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PinManager {

    private static final String PREF_NAME = "secure_prefs";
    private static final String KEY_PIN = "user_pin";
    private static final String KEY_SECRET = "user_secret";

    private static SharedPreferences getPrefs(Context context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                MasterKey masterKey = new MasterKey.Builder(context)
                        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                        .build();

                return EncryptedSharedPreferences.create(
                        context,
                        PREF_NAME,
                        masterKey,
                        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                );
            } else {
                // fallback to normal SharedPreferences for older devices
                return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
    }

    private static String hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return input; // fallback (not secure)
        }
    }

    /** PIN methods **/

    public static void savePin(Context context, String pin) {
        String hashedPin = hash(pin);
        getPrefs(context).edit().putString(KEY_PIN, hashedPin).apply();
    }

    public static boolean verifyPin(Context context, String pin) {
        String hashedPin = hash(pin);
        String savedPin = getPrefs(context).getString(KEY_PIN, null);
        return hashedPin.equals(savedPin);
    }

    public static boolean isPinSet(Context context) {
        return getPrefs(context).contains(KEY_PIN);
    }

    /** Secret Code methods **/

    public static void saveSecret(Context context, String secret) {
        String hashedSecret = hash(secret);
        getPrefs(context).edit().putString(KEY_SECRET, hashedSecret).apply();
    }

    public static boolean verifySecret(Context context, String secret) {
        String hashedSecret = hash(secret);
        String savedSecret = getPrefs(context).getString(KEY_SECRET, null);
        return hashedSecret.equals(savedSecret);
    }
}
