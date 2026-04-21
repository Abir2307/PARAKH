package com.example.rubberinspection.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.rubberinspection.data.entity.InspectionImage;

import java.util.List;

@Dao
public interface ImageDao {

    @Insert
    void insert(InspectionImage image);

    @Update
    void update(InspectionImage image);

    @Delete
    void delete(InspectionImage image);

    @Query("SELECT * FROM inspection_images WHERE imagePath = :path LIMIT 1")
    InspectionImage getByPath(String path);

    @Query("SELECT COUNT(*) FROM inspection_images")
    int getTotalCount();

    @Query("SELECT * FROM inspection_images ORDER BY timestamp DESC")
    List<InspectionImage> getAllImages();

}
