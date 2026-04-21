package com.example.rubberinspection.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "inspection_images")
public class InspectionImage {

    @PrimaryKey(autoGenerate = true)
    public int id;
    public String grade;
    public String imagePath;     // local file path
    public long timestamp;       // capture time
    public String remarks;
}
