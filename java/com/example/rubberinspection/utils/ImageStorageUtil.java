package com.example.rubberinspection.utils;

import android.content.Context;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ImageStorageUtil {

    public static String createImagePath(Context context) {
        File dir = new File(context.getFilesDir(), "inspection_images");
        if (!dir.exists()) dir.mkdirs();

        String timestamp = new SimpleDateFormat(
                "yyyyMMdd_HHmmss",
                Locale.getDefault()
        ).format(new Date());

        return new File(dir, "IMG_" + timestamp + ".jpg").getAbsolutePath();
    }
}
