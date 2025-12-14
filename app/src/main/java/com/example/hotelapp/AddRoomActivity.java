package com.example.hotelapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddRoomActivity extends AppCompatActivity {
    private EditText etRoomNumber;
    private Spinner spinnerRoomType, spinnerRoomStatus;
    private Button btnAdd;
    private ExecutorService executorService;
    private android.widget.TextView tvRoomStatusLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_room);

        etRoomNumber = findViewById(R.id.etRoomNumber);
        spinnerRoomType = findViewById(R.id.spinnerRoomType);
        spinnerRoomStatus = findViewById(R.id.spinnerRoomStatus);
        tvRoomStatusLabel = findViewById(R.id.tvRoomStatusLabel);
        btnAdd = findViewById(R.id.btnAdd);

        // Setup room type spinner
        android.widget.ArrayAdapter<CharSequence> typeAdapter = android.widget.ArrayAdapter.createFromResource(this,
                R.array.room_types, android.R.layout.simple_spinner_item);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRoomType.setAdapter(typeAdapter);

        // Managers cannot set room status - always set to "Available"
        // Hide the room status spinner and label for managers
        spinnerRoomStatus.setVisibility(android.view.View.GONE);
        tvRoomStatusLabel.setVisibility(android.view.View.GONE);

        executorService = Executors.newSingleThreadExecutor();

        btnAdd.setOnClickListener(v -> {
            String roomNumber = etRoomNumber.getText().toString().trim();
            String roomType = spinnerRoomType.getSelectedItem().toString();
            // Managers cannot set room status - always "Available"
            String roomStatus = "Available";

            if (roomNumber.isEmpty()) {
                Toast.makeText(this, "Please enter room number", Toast.LENGTH_SHORT).show();
                return;
            }

            RoomRepository repo = new RoomRepository(this);
            executorService.execute(() -> {
                try {
                    // Check if room number already exists
                    java.util.List<HotelRoom> allRooms = repo.getAllRooms();
                    boolean exists = false;
                    for (HotelRoom room : allRooms) {
                        if (room.getNumber().equals(roomNumber)) {
                            exists = true;
                            break;
                        }
                    }
                    
                    if (exists) {
                        runOnUiThread(() -> {
                            Toast.makeText(this, "Room number already exists", Toast.LENGTH_SHORT).show();
                        });
                        return;
                    }

                    HotelRoom newRoom = new HotelRoom(roomNumber, roomType, roomStatus);
                    repo.insert(newRoom);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Room added successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}

