package com.example.hotelapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private Spinner spinnerRole;
    private Button btnLogin, btnRegister;
    private UserViewModel userViewModel;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        spinnerRole = findViewById(R.id.spinnerRole);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        // Setup role spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.user_roles, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);

        sessionManager = new SessionManager(this);
        ViewModelFactory factory = new ViewModelFactory(getApplication());
        userViewModel = new ViewModelProvider(this, factory).get(UserViewModel.class);

        userViewModel.getLoginResult().observe(this, user -> {
            // #region agent log
            String logEntry1 = "{\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"A\",\"location\":\"LoginActivity.java:43\",\"message\":\"observer triggered\",\"data\":{\"userFound\":\"" + (user != null ? "true" : "false") + "\",\"userRole\":\"" + (user != null && user.getRole() != null ? user.getRole().replace("\"", "'") : "null") + "\"},\"timestamp\":" + System.currentTimeMillis() + "}";
            Log.d("DEBUG_LOG", logEntry1);
            try { java.io.File logFile = new java.io.File(getExternalFilesDir(null), "debug.log"); java.io.FileWriter fw = new java.io.FileWriter(logFile, true); java.io.PrintWriter pw = new java.io.PrintWriter(fw); pw.println(logEntry1); pw.close(); } catch (Exception ex) {}
            // #endregion
            if (user != null) {
                // UserRepository already validated the role, so we can proceed directly
                // #region agent log
                String logEntry4 = "{\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"A\",\"location\":\"LoginActivity.java:50\",\"message\":\"navigating to dashboard\",\"data\":{\"userId\":\"" + user.getId() + "\",\"userRole\":\"" + (user.getRole() != null ? user.getRole().replace("\"", "'") : "null") + "\"},\"timestamp\":" + System.currentTimeMillis() + "}";
                Log.d("DEBUG_LOG", logEntry4);
                try { java.io.File logFile = new java.io.File(getExternalFilesDir(null), "debug.log"); java.io.FileWriter fw = new java.io.FileWriter(logFile, true); java.io.PrintWriter pw = new java.io.PrintWriter(fw); pw.println(logEntry4); pw.close(); } catch (Exception ex) {}
                // #endregion
                sessionManager.saveSession(user.getId(), user.getRole());
                Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                startActivity(intent);
                finish();
            } else {
                // #region agent log
                String logEntry5 = "{\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"A\",\"location\":\"LoginActivity.java:59\",\"message\":\"login failed - showing error\",\"data\":{},\"timestamp\":" + System.currentTimeMillis() + "}";
                Log.d("DEBUG_LOG", logEntry5);
                try { java.io.File logFile = new java.io.File(getExternalFilesDir(null), "debug.log"); java.io.FileWriter fw = new java.io.FileWriter(logFile, true); java.io.PrintWriter pw = new java.io.PrintWriter(fw); pw.println(logEntry5); pw.close(); } catch (Exception ex) {}
                // #endregion
                Toast.makeText(LoginActivity.this, "Invalid credentials. Please check your email, password, and role.", Toast.LENGTH_LONG).show();
            }
        });

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String selectedRole = spinnerRole.getSelectedItem().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            userViewModel.login(email, password, selectedRole);
        });

        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}
