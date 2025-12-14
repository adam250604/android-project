package com.example.hotelapp;

import android.app.Application;
import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserViewModel extends ViewModel {
    private UserRepository repository;
    private final MutableLiveData<User> loginResult = new MutableLiveData<>();
    private final ExecutorService executorService;
    private Application application;

    public UserViewModel(@NonNull Application application) {
        this.application = application;
        repository = new UserRepository(application);
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<User> getLoginResult() {
        return loginResult;
    }

    public void login(String email, String password, String role) {
        // #region agent log
        String logEntry1 = "{\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"F\",\"location\":\"UserViewModel.java:29\",\"message\":\"login called\",\"data\":{\"email\":\"" + (email != null ? email.replace("\"", "'") : "null") + "\",\"role\":\"" + (role != null ? role.replace("\"", "'") : "null") + "\"},\"timestamp\":" + System.currentTimeMillis() + "}";
        Log.d("DEBUG_LOG", logEntry1);
        try { java.io.File logFile = new java.io.File(application.getExternalFilesDir(null), "debug.log"); java.io.FileWriter fw = new java.io.FileWriter(logFile, true); java.io.PrintWriter pw = new java.io.PrintWriter(fw); pw.println(logEntry1); pw.close(); } catch (Exception ex) {}
        // #endregion
        executorService.execute(() -> {
            User user = repository.login(email, password, role);
            // #region agent log
            String logEntry2 = "{\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"F\",\"location\":\"UserViewModel.java:34\",\"message\":\"posting to LiveData\",\"data\":{\"userFound\":\"" + (user != null ? "true" : "false") + "\",\"userRole\":\"" + (user != null && user.getRole() != null ? user.getRole().replace("\"", "'") : "null") + "\"},\"timestamp\":" + System.currentTimeMillis() + "}";
            Log.d("DEBUG_LOG", logEntry2);
            try { java.io.File logFile = new java.io.File(application.getExternalFilesDir(null), "debug.log"); java.io.FileWriter fw = new java.io.FileWriter(logFile, true); java.io.PrintWriter pw = new java.io.PrintWriter(fw); pw.println(logEntry2); pw.close(); } catch (Exception ex) {}
            // #endregion
            loginResult.postValue(user);
        });
    }

    public void register(User user, String password) {
        executorService.execute(() -> {
            repository.register(user, password);
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}