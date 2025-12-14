package com.example.hotelapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HotelConfigurationActivity extends AppCompatActivity {
    private EditText etName, etAddress, etCity, etState, etZipCode, etCountry;
    private EditText etPhone, etEmail, etWebsite, etDescription;
    private Button btnSave;
    private HotelRepository hotelRepository;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_configuration);

        hotelRepository = new HotelRepository(this);
        executorService = Executors.newSingleThreadExecutor();

        // Initialize views
        etName = findViewById(R.id.etHotelName);
        etAddress = findViewById(R.id.etAddress);
        etCity = findViewById(R.id.etCity);
        etState = findViewById(R.id.etState);
        etZipCode = findViewById(R.id.etZipCode);
        etCountry = findViewById(R.id.etCountry);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etWebsite = findViewById(R.id.etWebsite);
        etDescription = findViewById(R.id.etDescription);
        btnSave = findViewById(R.id.btnSave);

        // Load existing hotel data
        loadHotelData();

        btnSave.setOnClickListener(v -> saveHotelData());
    }

    private void loadHotelData() {
        executorService.execute(() -> {
            Hotel hotel = hotelRepository.getHotel();
            if (hotel != null) {
                runOnUiThread(() -> {
                    etName.setText(hotel.getName());
                    etAddress.setText(hotel.getAddress());
                    etCity.setText(hotel.getCity());
                    etState.setText(hotel.getState());
                    etZipCode.setText(hotel.getZipCode());
                    etCountry.setText(hotel.getCountry());
                    etPhone.setText(hotel.getPhone());
                    etEmail.setText(hotel.getEmail());
                    etWebsite.setText(hotel.getWebsite());
                    etDescription.setText(hotel.getDescription());
                });
            }
        });
    }

    private void saveHotelData() {
        String name = etName.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String state = etState.getText().toString().trim();
        String zipCode = etZipCode.getText().toString().trim();
        String country = etCountry.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String website = etWebsite.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        // Validate required fields
        if (name.isEmpty()) {
            Toast.makeText(this, "Hotel name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        executorService.execute(() -> {
            try {
                Hotel hotel = new Hotel(name, address, city, state, zipCode, country, 
                                       phone, email, website, description);
                    hotelRepository.saveHotel(hotel);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Hotel information saved successfully", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error saving hotel information: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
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

