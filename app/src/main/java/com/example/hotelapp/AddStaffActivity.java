package com.example.hotelapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddStaffActivity extends AppCompatActivity {
    private EditText etName, etEmail, etPhone, etPassword;
    private Button btnAdd;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_staff);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        btnAdd = findViewById(R.id.btnAdd);

        executorService = Executors.newSingleThreadExecutor();

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            UserRepository repo = new UserRepository(this);
            executorService.execute(() -> {
                try {
                    // Check for duplicate email
                    if (repo.emailExists(email)) {
                        runOnUiThread(() -> {
                            Toast.makeText(this, "Email already exists. Please use a different email.", Toast.LENGTH_LONG).show();
                        });
                        return;
                    }

                    // Check for duplicate name
                    if (repo.nameExists(name)) {
                        runOnUiThread(() -> {
                            Toast.makeText(this, "Name already exists. Please use a different name.", Toast.LENGTH_LONG).show();
                        });
                        return;
                    }

                    // Check for duplicate email and password combination
                    if (repo.emailAndPasswordExist(email, password)) {
                        runOnUiThread(() -> {
                            Toast.makeText(this, "This email and password combination already exists.", Toast.LENGTH_LONG).show();
                        });
                        return;
                    }

                    // All validations passed, add the receptionist
                    repo.addReceptionist(new User(name, email, phone, "", "RECEPTIONIST"), password);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Receptionist added successfully", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    });
                } catch (android.database.sqlite.SQLiteConstraintException e) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Error: This account already exists.", Toast.LENGTH_LONG).show();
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

