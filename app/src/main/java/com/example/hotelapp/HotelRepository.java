package com.example.hotelapp;

import android.content.Context;

public class HotelRepository {
    private final HotelDao hotelDao;

    public HotelRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        hotelDao = db.hotelDao();
    }

    public Hotel getHotel() {
        return hotelDao.getHotel();
    }

    public void saveHotel(Hotel hotel) {
        hotel.setId(1); // Ensure ID is always 1
        if (hotelDao.getHotelCount() == 0) {
            hotelDao.insert(hotel);
        } else {
            hotelDao.update(hotel);
        }
    }

    public boolean hotelExists() {
        return hotelDao.getHotelCount() > 0;
    }
}

