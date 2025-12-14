package com.example.hotelapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookingsFragment extends Fragment {
    private RecyclerView recyclerView;
    private BookingAdapter adapter;
    private BookingViewModel bookingViewModel;
    private RoomViewModel roomViewModel;
    private SessionManager sessionManager;
    private String userRole;
    private UserRepository userRepository;
    private RoomRepository roomRepository;
    private ExecutorService executorService;

    public BookingsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bookings, container, false);
        recyclerView = view.findViewById(R.id.recyclerBookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        sessionManager = new SessionManager(requireContext());
        userRole = sessionManager.getRole();
        userRepository = new UserRepository(requireContext());
        roomRepository = new RoomRepository(requireContext());
        executorService = Executors.newSingleThreadExecutor();
        
        BookingAdapter bookingAdapter = new BookingAdapter(new ArrayList<>(), userRole, new BookingAdapter.OnBookingActionListener() {
            @Override
            public void onConfirm(Booking booking) {
                showConfirmDialog(booking);
            }

            @Override
            public void onCancel(Booking booking) {
                showCancelDialog(booking);
            }

            @Override
            public void onDelete(Booking booking) {
                showDeleteDialog(booking);
            }

            @Override
            public void onCheckIn(Booking booking) {
                showCheckInDialog(booking);
            }

            @Override
            public void onCheckOut(Booking booking) {
                showCheckOutDialog(booking);
            }

            @Override
            public void onEdit(Booking booking) {
                // Only allow clients to edit their own bookings
                if (userRole != null && userRole.equalsIgnoreCase("CLIENT") && 
                    booking.getUserId() == sessionManager.getUserId()) {
                    showEditBookingDialog(booking);
                }
            }
        });
        bookingAdapter.setRepositories(userRepository, roomRepository);
        if (userRole != null && userRole.equalsIgnoreCase("CLIENT")) {
            bookingAdapter.setCurrentUserId(sessionManager.getUserId());
        }
        recyclerView.setAdapter(bookingAdapter);
        adapter = bookingAdapter;

        ViewModelFactory factory = new ViewModelFactory(requireActivity().getApplication());
        bookingViewModel = new ViewModelProvider(this, factory).get(BookingViewModel.class);
        roomViewModel = new ViewModelProvider(this, factory).get(RoomViewModel.class);
        
        if (userRole != null && userRole.equalsIgnoreCase("CLIENT")) {
            bookingViewModel.loadBookingsByUser(sessionManager.getUserId());
        } else {
            bookingViewModel.loadAllBookings();
        }
        
        bookingViewModel.getBookings().observe(getViewLifecycleOwner(), bookings -> {
            adapter.updateList(bookings);
        });
        return view;
    }

    private void showConfirmDialog(Booking booking) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Confirm Booking")
                .setMessage("Are you sure you want to confirm this booking?")
                .setPositiveButton("Confirm", (dialog, which) -> {
                    booking.setStatus("Confirmed");
                    bookingViewModel.updateBooking(booking);
                    
                    // Don't update room status here - it will be updated on check-in
                    Toast.makeText(requireContext(), "Booking confirmed", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCancelDialog(Booking booking) {
        // Check if this is a client canceling their own booking
        boolean isClient = userRole != null && userRole.equalsIgnoreCase("CLIENT") && 
                          booking.getUserId() == sessionManager.getUserId();
        
        String title = isClient ? "Cancel Your Booking" : "Cancel Booking";
        String message = isClient ? 
            "Are you sure you want to cancel your booking? The room will be made available again." :
            "Are you sure you want to cancel this booking?";
        
        new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Cancel Booking", (dialog, which) -> {
                    booking.setStatus("Cancelled");
                    bookingViewModel.updateBooking(booking);
                    
                    // Update room status back to Available
                    executorService.execute(() -> {
                        List<HotelRoom> allRooms = roomRepository.getAllRooms();
                        for (HotelRoom room : allRooms) {
                            if (room.getId() == booking.getRoomId()) {
                                room.setStatus("Available");
                                roomRepository.update(room);
                                break;
                            }
                        }
                    });
                    
                    String successMessage = isClient ? "Your booking has been cancelled" : "Booking cancelled";
                    Toast.makeText(requireContext(), successMessage, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void showDeleteDialog(Booking booking) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Booking")
                .setMessage("Are you sure you want to delete this booking? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    // Only update room status if guest was checked in
                    if (booking.getStatus().equalsIgnoreCase("Checked-In")) {
                        executorService.execute(() -> {
                            List<HotelRoom> allRooms = roomRepository.getAllRooms();
                            for (HotelRoom room : allRooms) {
                                if (room.getId() == booking.getRoomId()) {
                                    room.setStatus("Available");
                                    roomRepository.update(room);
                                    break;
                                }
                            }
                        });
                    }
                    
                    bookingViewModel.deleteBooking(booking);
                    Toast.makeText(requireContext(), "Booking deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCheckInDialog(Booking booking) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Check-In")
                .setMessage("Check in the guest for this booking?")
                .setPositiveButton("Check-In", (dialog, which) -> {
                    booking.setStatus("Checked-In");
                    bookingViewModel.updateBooking(booking);
                    
                    // Update room status to Occupied
                    executorService.execute(() -> {
                        HotelRoom room = roomRepository.getRoomById(booking.getRoomId());
                        if (room != null) {
                            room.setStatus("Occupied");
                            roomRepository.update(room);
                            // Refresh room list to show updated status
                            if (roomViewModel != null) {
                                roomViewModel.loadRooms();
                            }
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), "Guest checked in successfully. Room set to Occupied.", Toast.LENGTH_SHORT).show();
                            });
                        } else {
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), "Room not found", Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCheckOutDialog(Booking booking) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Check-Out")
                .setMessage("Check out the guest for this booking?")
                .setPositiveButton("Check-Out", (dialog, which) -> {
                    booking.setStatus("Checked-Out");
                    bookingViewModel.updateBooking(booking);
                    
                    // Update room status back to Available
                    executorService.execute(() -> {
                        HotelRoom room = roomRepository.getRoomById(booking.getRoomId());
                        if (room != null) {
                            room.setStatus("Available");
                            roomRepository.update(room);
                            // Refresh room list to show updated status
                            if (roomViewModel != null) {
                                roomViewModel.loadRooms();
                            }
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), "Guest checked out successfully. Room set to Available.", Toast.LENGTH_SHORT).show();
                            });
                        } else {
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), "Room not found", Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditBookingDialog(Booking booking) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_booking, null);
        builder.setView(dialogView);
        
        EditText etStartDate = dialogView.findViewById(R.id.etStartDate);
        EditText etEndDate = dialogView.findViewById(R.id.etEndDate);
        Button btnBook = dialogView.findViewById(R.id.btnBook);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        
        // Set current dates
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        etStartDate.setText(booking.getStartDate());
        etEndDate.setText(booking.getEndDate());
        
        final Calendar startDateCalendar = Calendar.getInstance();
        final Calendar endDateCalendar = Calendar.getInstance();
        
        try {
            startDateCalendar.setTime(sdf.parse(booking.getStartDate()));
            endDateCalendar.setTime(sdf.parse(booking.getEndDate()));
        } catch (Exception e) {
            // Keep current date if parsing fails
            startDateCalendar.setTimeInMillis(System.currentTimeMillis());
            endDateCalendar.setTimeInMillis(System.currentTimeMillis());
        }
        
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
            datePickerDialog.getDatePicker().setMinDate(startDateCalendar.getTimeInMillis());
            datePickerDialog.show();
        });
        
        btnBook.setText("Update");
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
            
            // Update booking
            booking.setStartDate(startDate);
            booking.setEndDate(endDate);
            bookingViewModel.updateBooking(booking);
            
            Toast.makeText(requireContext(), "Booking updated successfully", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        
        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}