package com.example.hotelapp;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

public class ViewModelFactory implements ViewModelProvider.Factory {
    private Application application;

    public ViewModelFactory(Application application) {
        this.application = application;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(UserViewModel.class)) {
            return (T) new UserViewModel(application);
        } else if (modelClass.isAssignableFrom(RoomViewModel.class)) {
            return (T) new RoomViewModel(application);
        } else if (modelClass.isAssignableFrom(BookingViewModel.class)) {
            return (T) new BookingViewModel(application);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}

