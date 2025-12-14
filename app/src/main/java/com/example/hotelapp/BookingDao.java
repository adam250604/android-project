package com.example.hotelapp;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BookingDao {
    @Query("SELECT * FROM bookings WHERE user_id = :userId")
    List<Booking> getBookingsByUser(int userId);

    @Query("SELECT * FROM bookings")
    List<Booking> getAllBookings();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Booking booking);

    @Update
    void update(Booking booking);

    @Delete
    void delete(Booking booking);
}