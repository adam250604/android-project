package com.example.hotelapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DashboardFragment extends Fragment {
    private SessionManager sessionManager;
    private View rootView;
    private StaffAdapter staffAdapter;
    private ActivityResultLauncher<Intent> addStaffLauncher;
    private ExecutorService refreshExecutor;

    public DashboardFragment() {}

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Initialize ExecutorService for refresh operations
        refreshExecutor = Executors.newSingleThreadExecutor();
        // Initialize ActivityResultLauncher for AddStaffActivity
        addStaffLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK) {
                    // Refresh staff list when receptionist is added successfully
                    refreshStaffList();
                }
            }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        sessionManager = new SessionManager(requireContext());
        String role = sessionManager.getRole();
        
        if (role != null && role.equalsIgnoreCase("CLIENT")) {
            rootView = inflater.inflate(R.layout.fragment_dashboard_client, container, false);
            setupClientDashboard();
        } else if (role != null && role.equalsIgnoreCase("RECEPTIONIST")) {
            rootView = inflater.inflate(R.layout.fragment_dashboard_receptionist, container, false);
            setupReceptionistDashboard();
        } else {
            rootView = inflater.inflate(R.layout.fragment_dashboard_manager, container, false);
            setupManagerDashboard();
        }
        return rootView;
    }

    private void setupClientDashboard() {
        Button btnBookRoom = rootView.findViewById(R.id.btnBookRoom);
        Button btnMyBooking = rootView.findViewById(R.id.btnMyBooking);
        Button btnHistory = rootView.findViewById(R.id.btnHistory);
        TextView tvWelcome = rootView.findViewById(R.id.tvClientWelcome);

        // Load user data on background thread
        UserRepository userRepo = new UserRepository(requireContext());
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            User user = userRepo.getUserById(sessionManager.getUserId());
            if (user != null) {
                requireActivity().runOnUiThread(() -> {
                    tvWelcome.setText("Welcome, " + user.getName());
                });
            }
        });

        btnBookRoom.setOnClickListener(v -> {
            // Navigate to rooms to book a room
            ((DashboardActivity) requireActivity()).getBottomNav().setSelectedItemId(R.id.menu_rooms);
        });

        btnMyBooking.setOnClickListener(v -> {
            ((DashboardActivity) requireActivity()).getBottomNav().setSelectedItemId(R.id.menu_bookings);
        });

        btnHistory.setOnClickListener(v -> {
            ((DashboardActivity) requireActivity()).getBottomNav().setSelectedItemId(R.id.menu_bookings);
        });
    }

    private void setupReceptionistDashboard() {
        refreshReceptionistDashboard();
        
        Button btnManageRooms = rootView.findViewById(R.id.btnManageRooms);
        Button btnManageBookings = rootView.findViewById(R.id.btnManageBookings);

        btnManageRooms.setOnClickListener(v -> {
            ((DashboardActivity) requireActivity()).getBottomNav().setSelectedItemId(R.id.menu_rooms);
        });

        btnManageBookings.setOnClickListener(v -> {
            ((DashboardActivity) requireActivity()).getBottomNav().setSelectedItemId(R.id.menu_bookings);
        });
    }
    
    private void refreshReceptionistDashboard() {
        if (rootView == null || !isAdded()) {
            return;
        }
        
        TextView tvAvailableRooms = rootView.findViewById(R.id.tvAvailableRooms);
        TextView tvCheckIns = rootView.findViewById(R.id.tvCheckIns);
        TextView tvCheckOuts = rootView.findViewById(R.id.tvCheckOuts);
        
        if (tvAvailableRooms == null || tvCheckIns == null || tvCheckOuts == null) {
            return;
        }
        
        RoomRepository roomRepo = new RoomRepository(requireContext());
        BookingRepository bookingRepo = new BookingRepository(requireContext());
        ExecutorService executor = Executors.newSingleThreadExecutor();
        
        executor.execute(() -> {
            List<HotelRoom> available = roomRepo.getRoomsByStatus("Available");
            List<Booking> allBookings = bookingRepo.getAllBookings();
            
            // Calculate today's check-ins and check-outs
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            String today = sdf.format(new java.util.Date());
            
            int checkInsToday = 0;
            int checkOutsToday = 0;
            
            for (Booking booking : allBookings) {
                // Check-ins: bookings scheduled for today (Pending/Confirmed) OR already checked in today
                if (booking.getStartDate() != null && booking.getStartDate().equals(today)) {
                    String status = booking.getStatus();
                    if (status != null && (status.equals("Pending") || status.equals("Confirmed") || status.equals("Checked-In"))) {
                        checkInsToday++;
                    }
                }
                
                // Check-outs: bookings ending today that are checked in
                if (booking.getEndDate() != null && booking.getEndDate().equals(today)) {
                    String status = booking.getStatus();
                    if (status != null && (status.equals("Checked-In") || status.equals("Confirmed"))) {
                        checkOutsToday++;
                    }
                }
            }
            
            final int finalCheckIns = checkInsToday;
            final int finalCheckOuts = checkOutsToday;
            
            if (isAdded() && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (isAdded() && rootView != null) {
                        tvAvailableRooms.setText(String.valueOf(available.size()));
                        tvCheckIns.setText(String.valueOf(finalCheckIns));
                        tvCheckOuts.setText(String.valueOf(finalCheckOuts));
                    }
                });
            }
        });
    }

    private void setupManagerDashboard() {
        TextView tvOccupancyRate = rootView.findViewById(R.id.tvOccupancyRate);
        TextView tvTotalBookings = rootView.findViewById(R.id.tvTotalBookings);
        TextView tvHotelName = rootView.findViewById(R.id.tvHotelName);
        TextView tvHotelAddress = rootView.findViewById(R.id.tvHotelAddress);
        TextView tvHotelContact = rootView.findViewById(R.id.tvHotelContact);
        TextView tvHotelEmail = rootView.findViewById(R.id.tvHotelEmail);
        TextView tvNoHotelInfo = rootView.findViewById(R.id.tvNoHotelInfo);
        Button btnHotelConfiguration = rootView.findViewById(R.id.btnHotelConfiguration);
        Button btnAddReceptionist = rootView.findViewById(R.id.btnAddReceptionist);
        RecyclerView recyclerStaff = rootView.findViewById(R.id.recyclerStaff);

        UserRepository userRepo = new UserRepository(requireContext());
        HotelRepository hotelRepo = new HotelRepository(requireContext());
        ExecutorService executor = Executors.newSingleThreadExecutor();
        
        // Load hotel information
        loadHotelInformation(tvHotelName, tvHotelAddress, tvHotelContact, tvHotelEmail, tvNoHotelInfo, hotelRepo, executor);

        // Setup staff list with custom layout manager that measures all items
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext()) {
            @Override
            public boolean canScrollVertically() {
                return false; // Disable RecyclerView scrolling since parent ScrollView handles it
            }
        };
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerStaff.setLayoutManager(layoutManager);
        recyclerStaff.setHasFixedSize(false);
        recyclerStaff.setNestedScrollingEnabled(false);
        recyclerStaff.setItemViewCacheSize(20); // Cache more items to ensure proper measurement
        staffAdapter = new StaffAdapter(new ArrayList<>(), staff -> {
            // Show confirmation dialog before deleting
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Delete Staff")
                    .setMessage("Are you sure you want to delete " + staff.getName() + "? This action cannot be undone.")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        executor.execute(() -> {
                            userRepo.deleteUser(staff);
                            // Reload staff list
                            List<User> receptionists = userRepo.getAllReceptionists();
                            requireActivity().runOnUiThread(() -> {
                                if (staffAdapter != null) {
                                    staffAdapter.updateList(receptionists);
                                }
                                android.widget.Toast.makeText(requireContext(), "Staff member deleted", android.widget.Toast.LENGTH_SHORT).show();
                            });
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        recyclerStaff.setAdapter(staffAdapter);
        
        // Load staff list immediately
        executor.execute(() -> {
            try {
                List<User> receptionists = userRepo.getAllReceptionists();
                android.util.Log.d("DashboardFragment", "Loaded " + receptionists.size() + " receptionists");
                if (isAdded() && getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (staffAdapter != null && recyclerStaff != null) {
                            staffAdapter.updateList(receptionists);
                            // Force RecyclerView to remeasure all items
                            recyclerStaff.requestLayout();
                            recyclerStaff.invalidate();
                            android.util.Log.d("DashboardFragment", "Updated adapter with " + receptionists.size() + " items");
                        }
                    });
                }
            } catch (Exception e) {
                android.util.Log.e("DashboardFragment", "Error loading receptionists: " + e.getMessage(), e);
            }
        });

        // Calculate occupancy and bookings
        executor.execute(() -> {
            RoomRepository roomRepo = new RoomRepository(requireContext());
            BookingRepository bookingRepo = new BookingRepository(requireContext());
            
            List<HotelRoom> allRooms = roomRepo.getAllRooms();
            List<HotelRoom> occupied = roomRepo.getRoomsByStatus("Occupied");
            List<Booking> allBookings = bookingRepo.getAllBookings();
            
            int occupancy = allRooms.isEmpty() ? 0 : (occupied.size() * 100 / allRooms.size());
            
            requireActivity().runOnUiThread(() -> {
                tvOccupancyRate.setText(occupancy + "%");
                tvTotalBookings.setText(String.valueOf(allBookings.size()));
            });
        });

        btnHotelConfiguration.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), HotelConfigurationActivity.class);
            startActivityForResult(intent, 100); // Request code 100 for hotel configuration
        });

        btnAddReceptionist.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddStaffActivity.class);
            if (addStaffLauncher != null) {
                addStaffLauncher.launch(intent);
            } else {
                startActivity(intent);
            }
        });
    }
    
    private void refreshStaffList() {
        // Check if fragment is still attached and view exists
        if (!isAdded() || rootView == null || refreshExecutor == null || refreshExecutor.isShutdown()) {
            return;
        }
        
        try {
            SessionManager sessionManager = new SessionManager(requireContext());
            String role = sessionManager.getRole();
            if (role != null && role.equalsIgnoreCase("MANAGER")) {
                RecyclerView recyclerStaff = rootView.findViewById(R.id.recyclerStaff);
                if (recyclerStaff != null) {
                    UserRepository userRepo = new UserRepository(requireContext());
                    refreshExecutor.execute(() -> {
                        // Double-check fragment is still attached before accessing database
                        if (!isAdded()) {
                            return;
                        }
                        try {
                            List<User> receptionists = userRepo.getAllReceptionists();
                            android.util.Log.d("DashboardFragment", "Refresh: Loaded " + receptionists.size() + " receptionists");
                            // Check again before updating UI
                            if (isAdded() && getActivity() != null) {
                                getActivity().runOnUiThread(() -> {
                                    if (isAdded() && rootView != null && recyclerStaff != null) {
                                        // Always use the class field staffAdapter if it exists
                                        if (staffAdapter != null) {
                                            staffAdapter.updateList(receptionists);
                                            // Force RecyclerView to remeasure all items
                                            recyclerStaff.requestLayout();
                                            recyclerStaff.invalidate();
                                            android.util.Log.d("DashboardFragment", "Refresh: Updated adapter with " + receptionists.size() + " items");
                                        } else {
                                            // If staffAdapter is null, get from recycler and update
                                            StaffAdapter adapter = (StaffAdapter) recyclerStaff.getAdapter();
                                            if (adapter != null) {
                                                adapter.updateList(receptionists);
                                                // Force RecyclerView to remeasure all items
                                                recyclerStaff.requestLayout();
                                                recyclerStaff.invalidate();
                                                android.util.Log.d("DashboardFragment", "Refresh: Updated adapter from recycler with " + receptionists.size() + " items");
                                            } else {
                                                android.util.Log.w("DashboardFragment", "Refresh: No adapter found!");
                                            }
                                        }
                                    }
                                });
                            }
                        } catch (Exception e) {
                            android.util.Log.e("DashboardFragment", "Error refreshing receptionists: " + e.getMessage(), e);
                        }
                    });
                }
            }
        } catch (IllegalStateException e) {
            // Fragment is not attached, ignore
            android.util.Log.w("DashboardFragment", "Fragment not attached during refresh");
        }
    }

    private void loadHotelInformation(TextView tvHotelName, TextView tvHotelAddress, 
                                     TextView tvHotelContact, TextView tvHotelEmail, 
                                     TextView tvNoHotelInfo, HotelRepository hotelRepo, 
                                     ExecutorService executor) {
        executor.execute(() -> {
            try {
                Hotel hotel = hotelRepo.getHotel();
                if (isAdded() && getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (isAdded() && rootView != null) {
                            if (hotel != null && hotel.getName() != null && !hotel.getName().isEmpty()) {
                                // Display hotel information
                                tvHotelName.setText(hotel.getName());
                                tvNoHotelInfo.setVisibility(View.GONE);
                                
                                // Build address string
                                StringBuilder addressBuilder = new StringBuilder();
                                if (hotel.getAddress() != null && !hotel.getAddress().isEmpty()) {
                                    addressBuilder.append(hotel.getAddress());
                                }
                                if (hotel.getCity() != null && !hotel.getCity().isEmpty()) {
                                    if (addressBuilder.length() > 0) addressBuilder.append(", ");
                                    addressBuilder.append(hotel.getCity());
                                }
                                if (hotel.getState() != null && !hotel.getState().isEmpty()) {
                                    if (addressBuilder.length() > 0) addressBuilder.append(", ");
                                    addressBuilder.append(hotel.getState());
                                }
                                if (hotel.getZipCode() != null && !hotel.getZipCode().isEmpty()) {
                                    if (addressBuilder.length() > 0) addressBuilder.append(" ");
                                    addressBuilder.append(hotel.getZipCode());
                                }
                                if (hotel.getCountry() != null && !hotel.getCountry().isEmpty()) {
                                    if (addressBuilder.length() > 0) addressBuilder.append(", ");
                                    addressBuilder.append(hotel.getCountry());
                                }
                                
                                String address = addressBuilder.toString();
                                if (address.isEmpty()) {
                                    tvHotelAddress.setVisibility(View.GONE);
                                } else {
                                    tvHotelAddress.setText(address);
                                    tvHotelAddress.setVisibility(View.VISIBLE);
                                }
                                
                                // Display contact information
                                if (hotel.getPhone() != null && !hotel.getPhone().isEmpty()) {
                                    tvHotelContact.setText("Phone: " + hotel.getPhone());
                                    tvHotelContact.setVisibility(View.VISIBLE);
                                } else {
                                    tvHotelContact.setVisibility(View.GONE);
                                }
                                
                                if (hotel.getEmail() != null && !hotel.getEmail().isEmpty()) {
                                    tvHotelEmail.setText("Email: " + hotel.getEmail());
                                    tvHotelEmail.setVisibility(View.VISIBLE);
                                } else {
                                    tvHotelEmail.setVisibility(View.GONE);
                                }
                                
                                tvHotelName.setVisibility(View.VISIBLE);
                            } else {
                                // No hotel information configured
                                tvHotelName.setVisibility(View.GONE);
                                tvHotelAddress.setVisibility(View.GONE);
                                tvHotelContact.setVisibility(View.GONE);
                                tvHotelEmail.setVisibility(View.GONE);
                                tvNoHotelInfo.setVisibility(View.VISIBLE);
                            }
                        }
                    });
                }
            } catch (Exception e) {
                android.util.Log.e("DashboardFragment", "Error loading hotel information: " + e.getMessage(), e);
            }
        });
    }
    
    private void refreshHotelInformation() {
        if (rootView == null || !isAdded()) {
            return;
        }
        
        SessionManager sessionManager = new SessionManager(requireContext());
        String role = sessionManager.getRole();
        if (role != null && role.equalsIgnoreCase("MANAGER")) {
            TextView tvHotelName = rootView.findViewById(R.id.tvHotelName);
            TextView tvHotelAddress = rootView.findViewById(R.id.tvHotelAddress);
            TextView tvHotelContact = rootView.findViewById(R.id.tvHotelContact);
            TextView tvHotelEmail = rootView.findViewById(R.id.tvHotelEmail);
            TextView tvNoHotelInfo = rootView.findViewById(R.id.tvNoHotelInfo);
            
            if (tvHotelName != null && tvHotelAddress != null && tvHotelContact != null && 
                tvHotelEmail != null && tvNoHotelInfo != null) {
                HotelRepository hotelRepo = new HotelRepository(requireContext());
                ExecutorService executor = Executors.newSingleThreadExecutor();
                loadHotelInformation(tvHotelName, tvHotelAddress, tvHotelContact, tvHotelEmail, tvNoHotelInfo, hotelRepo, executor);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh dashboard based on role
        if (rootView != null) {
            SessionManager sessionManager = new SessionManager(requireContext());
            String role = sessionManager.getRole();
            if (role != null && role.equalsIgnoreCase("MANAGER")) {
                // Refresh manager dashboard
                refreshStaffList();
                refreshHotelInformation();
            } else if (role != null && role.equalsIgnoreCase("RECEPTIONIST")) {
                // Refresh receptionist dashboard
                refreshReceptionistDashboard();
            }
        }
    }
    
    @Override
    public void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == android.app.Activity.RESULT_OK) {
            // Hotel configuration was saved, refresh hotel information
            refreshHotelInformation();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Shutdown executor to prevent thread leaks
        if (refreshExecutor != null && !refreshExecutor.isShutdown()) {
            refreshExecutor.shutdown();
        }
    }
}