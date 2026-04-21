package com.example.rubberinspection.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.rubberinspection.data.dao.ImageDao;
import com.example.rubberinspection.data.entity.InspectionImage;

@Database(
        entities = {InspectionImage.class},
        version = 2 // Increment from 1 to2
)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase INSTANCE;
    public abstract ImageDao imageDao();

    // Migration from version 1 to 2
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE inspection_images ADD COLUMN remarks TEXT");
        }
    };

    public static synchronized AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "inspection_db"
                    )
                    .addMigrations(MIGRATION_1_2) // Add this line
                    .fallbackToDestructiveMigration(true)
                    .build();
        }
        return INSTANCE;
    }
}
