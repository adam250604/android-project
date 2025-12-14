package com.example.hotelapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EditProfileActivity extends AppCompatActivity {
    private EditText etName, etEmail, etPhone;
    private Button btnSave;
    private UserRepository userRepository;
    private SessionManager sessionManager;
    private ExecutorService executorService;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        userRepository = new UserRepository(this);
        sessionManager = new SessionManager(this);
        executorService = Executors.newSingleThreadExecutor();

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        btnSave = findViewById(R.id.btnSave);

        loadUserData();

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void loadUserData() {
        executorService.execute(() -> {
            currentUser = userRepository.getUserById(sessionManager.getUserId());
            if (currentUser != null) {
                runOnUiThread(() -> {
                    etName.setText(currentUser.getName());
                    etEmail.setText(currentUser.getEmail());
                    etPhone.setText(currentUser.getPhone());
                });
            }
        });
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        executorService.execute(() -> {
            try {
                if (currentUser != null) {
                    // Check if email is being changed and if it already exists
                    if (!currentUser.getEmail().equalsIgnoreCase(email)) {
                        if (userRepository.emailExists(email)) {
                            runOnUiThread(() -> {
                                Toast.makeText(this, "Email already exists. Please use a different email.", Toast.LENGTH_LONG).show();
                            });
                            return;
                        }
                    }

                    // Update user information
                    currentUser.setName(name);
                    currentUser.setEmail(email);
                    currentUser.setPhone(phone);
                    
                    userRepository.updateUser(currentUser);
                    
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error updating profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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

