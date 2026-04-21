package com.example.rubberinspection;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;

public class SupabaseManager {

    public static final String SUPABASE_URL =
            "";

    public static final String SUPABASE_KEY =
            "";
    public static final String SUPABASE_SERVICE_ROLE_KEY =
            "";
    public static final OkHttpClient client = new OkHttpClient();

    public static final MediaType JSON
            = MediaType.parse("application/json");

    public static final MediaType JPEG
            = MediaType.parse("image/jpeg");
}
