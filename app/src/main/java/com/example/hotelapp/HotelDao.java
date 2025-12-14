package com.example.hotelapp;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface HotelDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Hotel hotel);

    @Update
    void update(Hotel hotel);

    @Query("SELECT * FROM hotel WHERE id = 1")
    Hotel getHotel();

    @Query("SELECT COUNT(*) FROM hotel WHERE id = 1")
    int getHotelCount();
}

