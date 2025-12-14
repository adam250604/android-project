package com.example.hotelapp;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {User.class, HotelRoom.class, Booking.class, PasswordResetRequest.class, Hotel.class}, version = 5)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    public abstract UserDao userDao();
    public abstract RoomDao roomDao();
    public abstract BookingDao bookingDao();
    public abstract PasswordResetDao passwordResetDao();
    public abstract HotelDao hotelDao();

    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // Migration handled by fallbackToDestructiveMigration for now
        }
    };

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "hotel_db")
                            .fallbackToDestructiveMigration()
                            .addCallback(new RoomDatabase.Callback() {
                                @Override
                                public void onCreate(SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    seedDatabase(db);
                                }
                                
                                @Override
                                public void onOpen(SupportSQLiteDatabase db) {
                                    super.onOpen(db);
                                    // Ensure manager account exists (in case database was created before seeding)
                                    try {
                                        android.database.Cursor cursor = db.query("SELECT COUNT(*) as count FROM users WHERE LOWER(email) = LOWER('manager@hotel.com')");
                                        boolean managerExists = false;
                                        if (cursor != null && cursor.moveToFirst()) {
                                            managerExists = cursor.getInt(0) > 0;
                                            cursor.close();
                                        }
                                        if (!managerExists) {
                                            String managerHash = HashUtil.sha256("admin123");
                                            db.execSQL("INSERT INTO users (name, email, phone, password_hash, role) VALUES (?, ?, ?, ?, ?)",
                                                    new Object[]{"Hotel Manager", "manager@hotel.com", "1234567890", managerHash, "MANAGER"});
                                        }
                                    } catch (Exception e) {
                                        // If table doesn't exist yet, onCreate will handle it
                                        e.printStackTrace();
                                    }
                                }
                                
                                private void seedDatabase(SupportSQLiteDatabase db) {
                                    // Seed default manager account on first launch
                                    String managerHash = HashUtil.sha256("admin123");
                                    db.execSQL("INSERT INTO users (name, email, phone, password_hash, role) VALUES (?, ?, ?, ?, ?)",
                                            new Object[]{"Hotel Manager", "manager@hotel.com", "1234567890", managerHash, "MANAGER"});
                                    
                                    // Seed sample rooms
                                    db.execSQL("INSERT INTO rooms (number, type, status) VALUES (?, ?, ?)",
                                            new Object[]{"101", "Deluxe", "Available"});
                                    db.execSQL("INSERT INTO rooms (number, type, status) VALUES (?, ?, ?)",
                                            new Object[]{"102", "Deluxe", "Available"});
                                    db.execSQL("INSERT INTO rooms (number, type, status) VALUES (?, ?, ?)",
                                            new Object[]{"103", "Standard", "Available"});
                                    db.execSQL("INSERT INTO rooms (number, type, status) VALUES (?, ?, ?)",
                                            new Object[]{"104", "Standard", "Available"});
                                    db.execSQL("INSERT INTO rooms (number, type, status) VALUES (?, ?, ?)",
                                            new Object[]{"201", "Suite", "Available"});
                                    db.execSQL("INSERT INTO rooms (number, type, status) VALUES (?, ?, ?)",
                                            new Object[]{"202", "Suite", "Available"});
                                    db.execSQL("INSERT INTO rooms (number, type, status) VALUES (?, ?, ?)",
                                            new Object[]{"203", "Deluxe", "Occupied"});
                                    db.execSQL("INSERT INTO rooms (number, type, status) VALUES (?, ?, ?)",
                                            new Object[]{"204", "Standard", "Maintenance"});
                                    db.execSQL("INSERT INTO rooms (number, type, status) VALUES (?, ?, ?)",
                                            new Object[]{"301", "Deluxe", "Available"});
                                    db.execSQL("INSERT INTO rooms (number, type, status) VALUES (?, ?, ?)",
                                            new Object[]{"302", "Standard", "Available"});
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}