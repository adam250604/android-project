package com.example.hotelapp;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface PasswordResetDao {
    @Query("SELECT * FROM password_reset_requests WHERE status = :status")
    List<PasswordResetRequest> getRequestsByStatus(String status);

    @Query("SELECT * FROM password_reset_requests")
    List<PasswordResetRequest> getAllRequests();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(PasswordResetRequest request);

    @Update
    void update(PasswordResetRequest request);

    @Delete
    void delete(PasswordResetRequest request);
}

