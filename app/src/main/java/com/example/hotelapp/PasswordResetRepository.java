package com.example.hotelapp;

import android.content.Context;

import java.util.List;

public class PasswordResetRepository {
    private final PasswordResetDao resetDao;

    public PasswordResetRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        resetDao = db.passwordResetDao();
    }

    public List<PasswordResetRequest> getRequestsByStatus(String status) {
        return resetDao.getRequestsByStatus(status);
    }

    public List<PasswordResetRequest> getAllRequests() {
        return resetDao.getAllRequests();
    }

    public long insert(PasswordResetRequest request) {
        return resetDao.insert(request);
    }

    public void update(PasswordResetRequest request) {
        resetDao.update(request);
    }

    public void delete(PasswordResetRequest request) {
        resetDao.delete(request);
    }
}

