package com.example.hotelapp;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookingViewModel extends ViewModel {
    private BookingRepository repository;
    private final MutableLiveData<List<Booking>> bookingsLiveData = new MutableLiveData<>();
    private final ExecutorService executorService;
    private int currentUserId;
    private Application application;

    public BookingViewModel(@NonNull Application application) {
        this.application = application;
        repository = new BookingRepository(application);
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Booking>> getBookings() {
        return bookingsLiveData;
    }

    public void loadAllBookings() {
        executorService.execute(() -> {
            List<Booking> list = repository.getAllBookings();
            bookingsLiveData.postValue(list);
        });
    }

    public void loadBookingsByUser(int userId) {
        currentUserId = userId;
        executorService.execute(() -> {
            List<Booking> list = repository.getBookingsByUser(userId);
            bookingsLiveData.postValue(list);
        });
    }

    public void createBooking(Booking booking) {
        executorService.execute(() -> {
            repository.insert(booking);
            if (currentUserId > 0) {
                loadBookingsByUser(currentUserId);
            } else {
                loadAllBookings();
            }
        });
    }

    public void updateBooking(Booking booking) {
        executorService.execute(() -> {
            repository.update(booking);
            if (currentUserId > 0) {
                loadBookingsByUser(currentUserId);
            } else {
                loadAllBookings();
            }
        });
    }

    public void deleteBooking(Booking booking) {
        executorService.execute(() -> {
            repository.delete(booking);
            if (currentUserId > 0) {
                loadBookingsByUser(currentUserId);
            } else {
                loadAllBookings();
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}