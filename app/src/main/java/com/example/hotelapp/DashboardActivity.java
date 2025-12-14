package com.example.hotelapp;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DashboardActivity extends AppCompatActivity {
    private SessionManager sessionManager;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        sessionManager = new SessionManager(this);

        bottomNav = findViewById(R.id.bottomNavigation);
        // All roles can access rooms - clients can view and book, staff can manage

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();
            if (id == R.id.menu_dashboard) {
                selected = new DashboardFragment();
            } else if (id == R.id.menu_rooms) {
                selected = new RoomsFragment();
            } else if (id == R.id.menu_bookings) {
                selected = new BookingsFragment();
            } else if (id == R.id.menu_profile) {
                selected = new ProfileFragment();
            }
            if (selected != null) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, selected).commit();
            }
            return true;
        });

        // default
        bottomNav.setSelectedItemId(R.id.menu_dashboard);
    }

    public BottomNavigationView getBottomNav() {
        return bottomNav;
    }
}