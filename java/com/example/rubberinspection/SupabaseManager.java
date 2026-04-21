package com.example.rubberinspection;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;

public class SupabaseManager {

    public static final String SUPABASE_URL =
            "https://qzpuhoisobkywursdclc.supabase.co";

    public static final String SUPABASE_KEY =
            "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InF6cHVob2lzb2JreXd1cnNkY2xjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjkwNjI4NjYsImV4cCI6MjA4NDYzODg2Nn0.vwVPywGaj6iUhaqzyGxnkr2A08pqbnH9q-dYwCLIpHk";
    public static final String SUPABASE_SERVICE_ROLE_KEY =
            "sb_secret_ZoysRNM3KTFpyzKPcCR6MA_0WUKPAfm";
    public static final OkHttpClient client = new OkHttpClient();

    public static final MediaType JSON
            = MediaType.parse("application/json");

    public static final MediaType JPEG
            = MediaType.parse("image/jpeg");
}
