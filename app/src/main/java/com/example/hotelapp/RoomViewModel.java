package com.example.hotelapp;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RoomViewModel extends ViewModel {
    private RoomRepository repository;
    private final MutableLiveData<List<HotelRoom>> roomsLiveData = new MutableLiveData<>();
    private final ExecutorService executorService;
    private Application application;

    public RoomViewModel(@NonNull Application application) {
        this.application = application;
        repository = new RoomRepository(application);
        executorService = Executors.newSingleThreadExecutor();
        loadRooms();
    }

    public LiveData<List<HotelRoom>> getRooms() {
        return roomsLiveData;
    }

    public void loadRooms() {
        executorService.execute(() -> {
            List<HotelRoom> list = repository.getAllRooms();
            roomsLiveData.postValue(list);
        });
    }

    public void updateRoom(HotelRoom room) {
        executorService.execute(() -> {
            repository.update(room);
            loadRooms();
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}