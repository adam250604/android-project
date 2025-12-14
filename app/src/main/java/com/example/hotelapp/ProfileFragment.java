package com.example.hotelapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class ProfileFragment extends Fragment {
    private TextView tvName, tvEmail, tvPhone, tvRole;
    private Button btnLogout, btnManageStaff, btnEditProfile;
    private SessionManager sessionManager;
    private UserRepository userRepository;

    public ProfileFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvPhone = view.findViewById(R.id.tvPhone);
        tvRole = view.findViewById(R.id.tvRole);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnManageStaff = view.findViewById(R.id.btnManageStaff);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        
        sessionManager = new SessionManager(requireContext());
        userRepository = new UserRepository(requireContext());
        
        if (sessionManager.getUserId() != -1) {
            // Load user data on background thread
            java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newSingleThreadExecutor();
            executor.execute(() -> {
                User user = userRepository.getUserById(sessionManager.getUserId());
                if (user != null) {
                    requireActivity().runOnUiThread(() -> {
                        tvName.setText(user.getName());
                        tvEmail.setText(user.getEmail());
                        tvPhone.setText(user.getPhone());
                        tvRole.setText("Role: " + user.getRole());
                        
                        // Show edit profile button for Client
                        if (user.getRole().equalsIgnoreCase("CLIENT")) {
                            btnEditProfile.setVisibility(View.VISIBLE);
                            btnEditProfile.setOnClickListener(v -> {
                                Intent intent = new Intent(requireContext(), EditProfileActivity.class);
                                startActivity(intent);
                            });
                        } else {
                            btnEditProfile.setVisibility(View.GONE);
                        }
                        
                        // Show staff management only for Manager
                        if (user.getRole().equalsIgnoreCase("MANAGER")) {
                            btnManageStaff.setVisibility(View.VISIBLE);
                            btnManageStaff.setOnClickListener(v -> {
                                Intent intent = new Intent(requireContext(), AddStaffActivity.class);
                                startActivity(intent);
                            });
                        } else {
                            btnManageStaff.setVisibility(View.GONE);
                        }
                    });
                }
            });
        }
        
        btnLogout.setOnClickListener(v -> {
            sessionManager.clearSession();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);
            getActivity().finish();
        });
        return view;
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Refresh profile data when returning from EditProfileActivity
        if (sessionManager.getUserId() != -1) {
            java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newSingleThreadExecutor();
            executor.execute(() -> {
                User user = userRepository.getUserById(sessionManager.getUserId());
                if (user != null) {
                    requireActivity().runOnUiThread(() -> {
                        tvName.setText(user.getName());
                        tvEmail.setText(user.getEmail());
                        tvPhone.setText(user.getPhone());
                        tvRole.setText("Role: " + user.getRole());
                    });
                }
            });
        }
    }
}