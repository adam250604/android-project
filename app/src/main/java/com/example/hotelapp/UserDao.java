package com.example.hotelapp;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(User user);

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email)")
    User getUserByEmail(String email);

    @Query("SELECT * FROM users WHERE id = :id")
    User getUserById(int id);

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) AND password_hash = :passwordHash")
    User login(String email, String passwordHash);

    @Query("SELECT * FROM users WHERE LOWER(TRIM(role)) = LOWER(TRIM(:role))")
    java.util.List<User> getUsersByRole(String role);

    @Query("SELECT * FROM users WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name))")
    User getUserByName(String name);

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) AND password_hash = :passwordHash")
    User getUserByEmailAndPassword(String email, String passwordHash);

    @Update
    void update(User user);

    @Delete
    void delete(User user);
}