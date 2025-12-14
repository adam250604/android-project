package com.example.hotelapp;

import android.content.Context;
import android.util.Log;
import java.io.FileWriter;
import java.io.PrintWriter;

public class UserRepository {
    private final UserDao userDao;
    private final Context context;

    public UserRepository(Context context) {
        this.context = context;
        AppDatabase db = AppDatabase.getInstance(context);
        userDao = db.userDao();
    }
    
    private void logDebug(String hypothesisId, String location, String message, String data) {
        String logEntry = "{\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"" + hypothesisId + "\",\"location\":\"" + location + "\",\"message\":\"" + message + "\",\"data\":" + data + ",\"timestamp\":" + System.currentTimeMillis() + "}";
        Log.d("DEBUG_LOG", logEntry);
        try {
            java.io.File logFile = new java.io.File(context.getExternalFilesDir(null), "debug.log");
            java.io.FileWriter fw = new java.io.FileWriter(logFile, true);
            java.io.PrintWriter pw = new java.io.PrintWriter(fw);
            pw.println(logEntry);
            pw.close();
        } catch (Exception ex) {
            Log.e("DEBUG_LOG", "Failed to write to external files: " + ex.getMessage());
        }
        try {
            java.io.File expectedLog = new java.io.File("c:\\Users\\farha\\AndroidStudioProjects\\App\\.cursor\\debug.log");
            java.io.File parent = expectedLog.getParentFile();
            if (parent != null && parent.exists()) {
                java.io.FileWriter fw2 = new java.io.FileWriter(expectedLog, true);
                java.io.PrintWriter pw2 = new java.io.PrintWriter(fw2);
                pw2.println(logEntry);
                pw2.close();
            }
        } catch (Exception ex) {
            Log.e("DEBUG_LOG", "Failed to write to expected log: " + ex.getMessage());
        }
    }

    public long register(User user, String password) {
        user.setPasswordHash(HashUtil.sha256(password));
        return userDao.insert(user);
    }

    public User login(String email, String password, String role) {
        // #region agent log
        logDebug("A", "UserRepository.java:20", "login entry", "{\"email\":\"" + (email != null ? email.replace("\"", "'") : "null") + "\",\"role\":\"" + (role != null ? role.replace("\"", "'") : "null") + "\",\"passwordLength\":\"" + (password != null ? password.length() : 0) + "\"}");
        // #endregion
        try {
            String hash = HashUtil.sha256(password);
            // #region agent log
            logDebug("D", "UserRepository.java:25", "hash calculated", "{\"hashLength\":\"" + (hash != null ? hash.length() : 0) + "\",\"hashPrefix\":\"" + (hash != null && hash.length() > 10 ? hash.substring(0, 10).replace("\"", "'") : "null") + "\"}");
            // #endregion
            User user = userDao.login(email, hash);
            // #region agent log
            logDebug("C", "UserRepository.java:29", "db query result", "{\"userFound\":\"" + (user != null ? "true" : "false") + "\",\"userId\":\"" + (user != null ? user.getId() : "null") + "\",\"userRole\":\"" + (user != null && user.getRole() != null ? user.getRole().replace("\"", "'") : "null") + "\"}");
            // #endregion
            if (user != null) {
                // Normalize role comparison
                String userRole = user.getRole() != null ? user.getRole().toUpperCase().trim() : "";
                String normalizedRole = role != null ? role.toUpperCase().trim() : "";
                // #region agent log
                logDebug("B", "UserRepository.java:35", "role comparison", "{\"userRole\":\"" + userRole.replace("\"", "'") + "\",\"normalizedRole\":\"" + normalizedRole.replace("\"", "'") + "\",\"match\":\"" + userRole.equals(normalizedRole) + "\"}");
                // #endregion
                if (userRole.equals(normalizedRole)) {
                    // #region agent log
                    logDebug("A", "UserRepository.java:40", "login success", "{\"userId\":\"" + user.getId() + "\"}");
                    // #endregion
                    return user;
                }
            }
        } catch (Exception e) {
            // #region agent log
            logDebug("E", "UserRepository.java:47", "exception caught", "{\"exceptionType\":\"" + e.getClass().getSimpleName() + "\",\"message\":\"" + (e.getMessage() != null ? e.getMessage().replace("\"", "'").replace("\n", " ") : "null") + "\"}");
            // #endregion
            // Log error if needed
            e.printStackTrace();
        }
        // #region agent log
        logDebug("A", "UserRepository.java:54", "login returning null", "{}");
        // #endregion
        return null;
    }

    public User getUserById(int id) {
        return userDao.getUserById(id);
    }

    public User getUserByEmail(String email) {
        return userDao.getUserByEmail(email);
    }

    public void resetPassword(int userId, String newPassword) {
        User user = userDao.getUserById(userId);
        if (user != null) {
            user.setPasswordHash(HashUtil.sha256(newPassword));
            userDao.update(user);
        }
    }

    public void updateUser(User user) {
        userDao.update(user);
    }

    public java.util.List<User> getAllReceptionists() {
        // Query for receptionists (role is already normalized)
        return userDao.getUsersByRole("RECEPTIONIST");
    }

    public boolean emailExists(String email) {
        return userDao.getUserByEmail(email) != null;
    }

    public boolean nameExists(String name) {
        return userDao.getUserByName(name) != null;
    }

    public boolean emailAndPasswordExist(String email, String password) {
        String hash = HashUtil.sha256(password);
        return userDao.getUserByEmailAndPassword(email, hash) != null;
    }

    public long addReceptionist(User user, String password) {
        // Ensure role is set to RECEPTIONIST
        user.setRole("RECEPTIONIST");
        user.setPasswordHash(HashUtil.sha256(password));
        return userDao.insert(user);
    }

    public void deleteUser(User user) {
        userDao.delete(user);
    }
}