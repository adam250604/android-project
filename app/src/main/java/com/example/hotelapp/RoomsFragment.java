package com.example.hotelapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class RoomsFragment extends Fragment {
    private RecyclerView recyclerView;
    private RoomAdapter adapter;
    private RoomViewModel roomViewModel;
    private BookingViewModel bookingViewModel;
    private SessionManager sessionManager;
    private Button btnAddRoom;
    private LinearLayout llFilterSection;
    private Spinner spinnerStatusFilter;
    private String userRole;
    private String selectedFilter = "All";
    private Calendar startDateCalendar = Calendar.getInstance();
    private Calendar endDateCalendar = Calendar.getInstance();

    public RoomsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_rooms, container, false);
        recyclerView = view.findViewById(R.id.recyclerRooms);
        btnAddRoom = view.findViewById(R.id.btnAddRoom);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        sessionManager = new SessionManager(requireContext());
        userRole = sessionManager.getRole();
        
        llFilterSection = view.findViewById(R.id.llFilterSection);
        spinnerStatusFilter = view.findViewById(R.id.spinnerStatusFilter);
        
        // Show Add Room button only for Manager
        if (userRole != null && userRole.equalsIgnoreCase("MANAGER")) {
            btnAddRoom.setVisibility(View.VISIBLE);
            btnAddRoom.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), AddRoomActivity.class);
                startActivity(intent);
            });
        } else {
            btnAddRoom.setVisibility(View.GONE);
        }
        
        // Show filter section only for Receptionist
        if (userRole != null && userRole.equalsIgnoreCase("RECEPTIONIST")) {
            setupFilterSpinner();
            llFilterSection.setVisibility(View.VISIBLE);
        } else {
            llFilterSection.setVisibility(View.GONE);
        }
        
        adapter = new RoomAdapter(new ArrayList<>(), room -> {
            // Handle room click based on user role
            if (userRole != null && userRole.equalsIgnoreCase("CLIENT")) {
                // Show booking dialog for clients
                if (room.getStatus().equalsIgnoreCase("Available")) {
                    showBookingDialog(room);
                } else {
                    Toast.makeText(requireContext(), "This room is not available for booking", Toast.LENGTH_SHORT).show();
                }
            } else if (userRole != null && userRole.equalsIgnoreCase("RECEPTIONIST")) {
                // Only Receptionist can change room status
                showRoomStatusDialog(room);
            }
            // Manager can only view - no action on click
        }, userRole, room -> {
            // Handle room deletion for Manager
            showDeleteRoomDialog(room);
        });
        recyclerView.setAdapter(adapter);

        ViewModelFactory factory = new ViewModelFactory(requireActivity().getApplication());
        roomViewModel = new ViewModelProvider(this, factory).get(RoomViewModel.class);
        bookingViewModel = new ViewModelProvider(this, factory).get(BookingViewModel.class);
        
        // Initialize booking view model with current user ID if client
        if (userRole != null && userRole.equalsIgnoreCase("CLIENT")) {
            bookingViewModel.loadBookingsByUser(sessionManager.getUserId());
        }
        
        // Filter rooms based on user role - show actual room status
        roomViewModel.getRooms().observe(getViewLifecycleOwner(), rooms -> {
            if (userRole != null && userRole.equalsIgnoreCase("CLIENT")) {
                // Show only available rooms for clients (excluding Maintenance and Occupied)
                List<HotelRoom> availableRooms = new ArrayList<>();
                for (HotelRoom room : rooms) {
                    if (!room.getStatus().equalsIgnoreCase("Maintenance") && 
                        !room.getStatus().equalsIgnoreCase("Occupied")) {
                        availableRooms.add(room);
                    }
                }
                adapter.updateList(availableRooms);
            } else if (userRole != null && userRole.equalsIgnoreCase("RECEPTIONIST")) {
                // Apply filter for receptionist
                applyFilter(rooms);
            } else {
                // Show all rooms for manager with their actual status (Available, Occupied, Maintenance)
                adapter.updateList(rooms);
            }
        });
        return view;
    }
    
    private void setupFilterSpinner() {
        List<String> filterOptions = new ArrayList<>();
        filterOptions.add("All");
        filterOptions.add("Available");
        filterOptions.add("Occupied");
        filterOptions.add("Maintenance");
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), 
            android.R.layout.simple_spinner_item, filterOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatusFilter.setAdapter(adapter);
        
        spinnerStatusFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                selectedFilter = filterOptions.get(position);
                if (roomViewModel != null && roomViewModel.getRooms().getValue() != null) {
                    applyFilter(roomViewModel.getRooms().getValue());
                }
            }
            
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                // Do nothing
            }
        });
    }
    
    private void applyFilter(List<HotelRoom> rooms) {
        if (selectedFilter == null || selectedFilter.equals("All")) {
            adapter.updateList(rooms);
        } else {
            List<HotelRoom> filteredRooms = new ArrayList<>();
            for (HotelRoom room : rooms) {
                if (room.getStatus().equalsIgnoreCase(selectedFilter)) {
                    filteredRooms.add(room);
                }
            }
            adapter.updateList(filteredRooms);
        }
    }

    private void showBookingDialog(HotelRoom room) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_booking, null);
        builder.setView(dialogView);
        
        EditText etStartDate = dialogView.findViewById(R.id.etStartDate);
        EditText etEndDate = dialogView.findViewById(R.id.etEndDate);
        Button btnBook = dialogView.findViewById(R.id.btnBook);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        
        // Reset date fields and calendars
        etStartDate.setText("");
        etEndDate.setText("");
        startDateCalendar = Calendar.getInstance();
        endDateCalendar = Calendar.getInstance();
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        
        // Set up start date picker
        etStartDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    startDateCalendar.set(year, month, dayOfMonth);
                    etStartDate.setText(sdf.format(startDateCalendar.getTime()));
                },
                startDateCalendar.get(Calendar.YEAR),
                startDateCalendar.get(Calendar.MONTH),
                startDateCalendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            datePickerDialog.show();
        });
        
        // Set up end date picker
        etEndDate.setOnClickListener(v -> {
            String startDateText = etStartDate.getText().toString().trim();
            if (startDateText.isEmpty()) {
                Toast.makeText(requireContext(), "Please select start date first", Toast.LENGTH_SHORT).show();
                return;
            }
            
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    endDateCalendar.set(year, month, dayOfMonth);
                    etEndDate.setText(sdf.format(endDateCalendar.getTime()));
                },
                endDateCalendar.get(Calendar.YEAR),
                endDateCalendar.get(Calendar.MONTH),
                endDateCalendar.get(Calendar.DAY_OF_MONTH)
            );
            // Set minimum date to start date
            datePickerDialog.getDatePicker().setMinDate(startDateCalendar.getTimeInMillis());
            datePickerDialog.show();
        });
        
        AlertDialog dialog = builder.create();
        
        btnBook.setOnClickListener(v -> {
            String startDate = etStartDate.getText().toString().trim();
            String endDate = etEndDate.getText().toString().trim();
            
            if (startDate.isEmpty() || endDate.isEmpty()) {
                Toast.makeText(requireContext(), "Please select both start and end dates", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (startDateCalendar.getTimeInMillis() >= endDateCalendar.getTimeInMillis()) {
                Toast.makeText(requireContext(), "End date must be after start date", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Create booking - room status stays Available until check-in
            int userId = sessionManager.getUserId();
            Booking booking = new Booking(userId, room.getId(), startDate, endDate, "Pending");
            bookingViewModel.createBooking(booking);
            
            // Don't update room status - it stays Available until check-in
            Toast.makeText(requireContext(), "Booking request submitted successfully", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        
        dialog.show();
    }

    private void showRoomStatusDialog(HotelRoom room) {
        // Receptionist can only change room status to Maintenance
        String currentStatus = room.getStatus();
        if (currentStatus.equalsIgnoreCase("Maintenance")) {
            // If already in maintenance, ask to set back to Available
            new AlertDialog.Builder(requireContext())
                    .setTitle("Change Room Status")
                    .setMessage("Set Room " + room.getNumber() + " back to Available?")
                    .setPositiveButton("Set Available", (dialog, which) -> {
                        // Get the actual room from database to update
                        RoomRepository roomRepo = new RoomRepository(requireContext());
                        java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newSingleThreadExecutor();
                        executor.execute(() -> {
                            List<HotelRoom> allRooms = roomRepo.getAllRooms();
                            for (HotelRoom r : allRooms) {
                                if (r.getId() == room.getId()) {
                                    r.setStatus("Available");
                                    roomRepo.update(r);
                                    break;
                                }
                            }
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), "Room status updated", Toast.LENGTH_SHORT).show();
                                if (roomViewModel != null) {
                                    roomViewModel.loadRooms();
                                }
                            });
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        } else {
            // Set to Maintenance
            new AlertDialog.Builder(requireContext())
                    .setTitle("Set Room to Maintenance")
                    .setMessage("Set Room " + room.getNumber() + " to Maintenance?")
                    .setPositiveButton("Set Maintenance", (dialog, which) -> {
                        // Get the actual room from database to update
                        RoomRepository roomRepo = new RoomRepository(requireContext());
                        java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newSingleThreadExecutor();
                        executor.execute(() -> {
                            List<HotelRoom> allRooms = roomRepo.getAllRooms();
                            for (HotelRoom r : allRooms) {
                                if (r.getId() == room.getId()) {
                                    r.setStatus("Maintenance");
                                    roomRepo.update(r);
                                    break;
                                }
                            }
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), "Room set to Maintenance", Toast.LENGTH_SHORT).show();
                                if (roomViewModel != null) {
                                    roomViewModel.loadRooms();
                                }
                            });
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }
    }

    private void showDeleteRoomDialog(HotelRoom room) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Room")
                .setMessage("Are you sure you want to delete Room " + room.getNumber() + "? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    RoomRepository roomRepo = new RoomRepository(requireContext());
                    java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newSingleThreadExecutor();
                    executor.execute(() -> {
                        roomRepo.delete(room);
                        requireActivity().runOnUiThread(() -> {
                            Toast.makeText(requireContext(), "Room deleted successfully", Toast.LENGTH_SHORT).show();
                            // Refresh room list
                            if (roomViewModel != null) {
                                roomViewModel.loadRooms();
                            }
                        });
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Refresh room list when returning from AddRoomActivity
        if (roomViewModel != null) {
            roomViewModel.loadRooms();
        }
    }
}