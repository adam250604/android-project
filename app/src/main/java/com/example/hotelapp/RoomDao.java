package com.example.hotelapp;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface RoomDao {
    @Query("SELECT * FROM rooms")
    List<HotelRoom> getAllRooms();

    @Query("SELECT * FROM rooms WHERE status = :status")
    List<HotelRoom> getRoomsByStatus(String status);

    @Query("SELECT * FROM rooms WHERE id = :id")
    HotelRoom getRoomById(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(HotelRoom room);

    @Update
    void update(HotelRoom room);

    @Delete
    void delete(HotelRoom room);
}