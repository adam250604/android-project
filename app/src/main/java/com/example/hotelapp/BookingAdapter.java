package com.example.hotelapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {
    private List<Booking> bookings;
    private String userRole;
    private OnBookingActionListener actionListener;
    private UserRepository userRepository;
    private RoomRepository roomRepository;
    private ExecutorService executorService;

    public interface OnBookingActionListener {
        void onConfirm(Booking booking);
        void onCancel(Booking booking);
        void onDelete(Booking booking);
        void onCheckIn(Booking booking);
        void onCheckOut(Booking booking);
        void onEdit(Booking booking);
    }

    private int currentUserId;

    public BookingAdapter(List<Booking> bookings, String userRole, OnBookingActionListener listener) {
        this.bookings = bookings;
        this.userRole = userRole;
        this.actionListener = listener;
        this.executorService = Executors.newSingleThreadExecutor();
    }

    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
    }

    public void setRepositories(UserRepository userRepository, RoomRepository roomRepository) {
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
    }

    public void updateList(List<Booking> newBookings) {
        this.bookings = newBookings;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        
        // Load client name
        if (userRepository != null) {
            executorService.execute(() -> {
                User user = userRepository.getUserById(booking.getUserId());
                if (user != null) {
                    holder.itemView.post(() -> {
                        holder.tvClient.setText("Client: " + user.getName());
                    });
                } else {
                    holder.itemView.post(() -> {
                        holder.tvClient.setText("Client ID: " + booking.getUserId());
                    });
                }
            });
        } else {
            holder.tvClient.setText("Client ID: " + booking.getUserId());
        }
        
        // Load room number
        if (roomRepository != null) {
            executorService.execute(() -> {
                List<HotelRoom> allRooms = roomRepository.getAllRooms();
                String roomNumber = "Room ID: " + booking.getRoomId();
                for (HotelRoom room : allRooms) {
                    if (room.getId() == booking.getRoomId()) {
                        roomNumber = "Room: " + room.getNumber();
                        break;
                    }
                }
                final String finalRoomNumber = roomNumber;
                holder.itemView.post(() -> {
                    holder.tvRoom.setText(finalRoomNumber);
                });
            });
        } else {
            holder.tvRoom.setText("Room ID: " + booking.getRoomId());
        }
        
        holder.tvDates.setText("Dates: " + booking.getStartDate() + " to " + booking.getEndDate());
        holder.tvStatus.setText("Status: " + booking.getStatus());
        
        // Show action buttons only for Receptionist (Manager can only view)
        if (userRole != null && userRole.equalsIgnoreCase("RECEPTIONIST")) {
            holder.llActions.setVisibility(View.VISIBLE);
            holder.llClientActions.setVisibility(View.GONE);
            
            // Show/hide buttons based on booking status
            if (booking.getStatus().equalsIgnoreCase("Pending")) {
                holder.btnConfirm.setVisibility(View.VISIBLE);
                holder.btnCheckIn.setVisibility(View.GONE);
                holder.btnCheckOut.setVisibility(View.GONE);
                holder.btnCancel.setVisibility(View.VISIBLE);
            } else if (booking.getStatus().equalsIgnoreCase("Confirmed")) {
                // Check-in and check-out for confirmed bookings
                holder.btnConfirm.setVisibility(View.GONE);
                holder.btnCheckIn.setVisibility(View.VISIBLE);
                holder.btnCheckOut.setVisibility(View.VISIBLE);
                holder.btnCancel.setVisibility(View.VISIBLE);
            } else if (booking.getStatus().equalsIgnoreCase("Checked-In")) {
                // Only check-out available for checked-in bookings
                holder.btnConfirm.setVisibility(View.GONE);
                holder.btnCheckIn.setVisibility(View.GONE);
                holder.btnCheckOut.setVisibility(View.VISIBLE);
                holder.btnCancel.setVisibility(View.GONE);
            } else {
                // Cancelled, Checked-Out or other statuses - only delete available
                holder.btnConfirm.setVisibility(View.GONE);
                holder.btnCheckIn.setVisibility(View.GONE);
                holder.btnCheckOut.setVisibility(View.GONE);
                holder.btnCancel.setVisibility(View.GONE);
            }
            
            holder.btnConfirm.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onConfirm(booking);
                }
            });
            
            holder.btnCheckIn.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onCheckIn(booking);
                }
            });
            
            holder.btnCheckOut.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onCheckOut(booking);
                }
            });
            
            holder.btnCancel.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onCancel(booking);
                }
            });
            
            holder.btnDelete.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onDelete(booking);
                }
            });
        } else if (userRole != null && userRole.equalsIgnoreCase("CLIENT")) {
            // Show edit and cancel buttons for clients on their own bookings
            holder.llActions.setVisibility(View.GONE);
            
            // Show actions for pending and confirmed bookings that belong to the current user
            if (booking.getUserId() == currentUserId && 
                (booking.getStatus().equalsIgnoreCase("Pending") || 
                 booking.getStatus().equalsIgnoreCase("Confirmed"))) {
                holder.llClientActions.setVisibility(View.VISIBLE);
                
                // Show edit button only for pending bookings
                if (booking.getStatus().equalsIgnoreCase("Pending")) {
                    holder.btnEdit.setVisibility(View.VISIBLE);
                    holder.btnEdit.setOnClickListener(v -> {
                        if (actionListener != null) {
                            actionListener.onEdit(booking);
                        }
                    });
                } else {
                    holder.btnEdit.setVisibility(View.GONE);
                }
                
                // Show cancel button for pending and confirmed bookings
                holder.btnCancelClient.setVisibility(View.VISIBLE);
                holder.btnCancelClient.setOnClickListener(v -> {
                    if (actionListener != null) {
                        actionListener.onCancel(booking);
                    }
                });
            } else {
                holder.llClientActions.setVisibility(View.GONE);
            }
        } else {
            // Manager can only view - no actions
            holder.llActions.setVisibility(View.GONE);
            holder.llClientActions.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return bookings != null ? bookings.size() : 0;
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvClient, tvRoom, tvDates, tvStatus;
        LinearLayout llActions, llClientActions;
        Button btnConfirm, btnCheckIn, btnCheckOut, btnCancel, btnDelete, btnEdit, btnCancelClient;
        
        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvClient = itemView.findViewById(R.id.tvBookingClient);
            tvRoom = itemView.findViewById(R.id.tvBookingRoom);
            tvDates = itemView.findViewById(R.id.tvBookingDates);
            tvStatus = itemView.findViewById(R.id.tvBookingStatus);
            llActions = itemView.findViewById(R.id.llBookingActions);
            llClientActions = itemView.findViewById(R.id.llClientActions);
            btnConfirm = itemView.findViewById(R.id.btnConfirm);
            btnCheckIn = itemView.findViewById(R.id.btnCheckIn);
            btnCheckOut = itemView.findViewById(R.id.btnCheckOut);
            btnCancel = itemView.findViewById(R.id.btnCancel);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnCancelClient = itemView.findViewById(R.id.btnCancelClient);
        }
    }
}