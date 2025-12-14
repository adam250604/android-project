package com.example.hotelapp;

import android.content.Context;

import java.util.List;

public class RoomRepository {
    private final RoomDao roomDao;

    public RoomRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        roomDao = db.roomDao();
    }

    public List<HotelRoom> getAllRooms() {
        return roomDao.getAllRooms();
    }

    public List<HotelRoom> getRoomsByStatus(String status) {
        return roomDao.getRoomsByStatus(status);
    }

    public HotelRoom getRoomById(int id) {
        return roomDao.getRoomById(id);
    }

    public long insert(HotelRoom room) {
        return roomDao.insert(room);
    }

    public void update(HotelRoom room) {
        roomDao.update(room);
    }

    public void delete(HotelRoom room) {
        roomDao.delete(room);
    }
}