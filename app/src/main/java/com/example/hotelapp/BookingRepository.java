package com.example.hotelapp;

import android.content.Context;

import java.util.List;

public class BookingRepository {
    private final BookingDao bookingDao;

    public BookingRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        bookingDao = db.bookingDao();
    }

    public List<Booking> getAllBookings() {
        return bookingDao.getAllBookings();
    }

    public List<Booking> getBookingsByUser(int userId) {
        return bookingDao.getBookingsByUser(userId);
    }

    public long insert(Booking booking) {
        return bookingDao.insert(booking);
    }

    public void update(Booking booking) {
        bookingDao.update(booking);
    }

    public void delete(Booking booking) {
        bookingDao.delete(booking);
    }
}