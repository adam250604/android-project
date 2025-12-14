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

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {
    private List<HotelRoom> rooms;
    private OnRoomClickListener listener;
    private OnRoomDeleteListener deleteListener;
    private String userRole;

    public interface OnRoomClickListener {
        void onRoomClick(HotelRoom room);
    }

    public interface OnRoomDeleteListener {
        void onDelete(HotelRoom room);
    }

    public RoomAdapter(List<HotelRoom> rooms, OnRoomClickListener listener, String userRole, OnRoomDeleteListener deleteListener) {
        this.rooms = rooms;
        this.listener = listener;
        this.userRole = userRole;
        this.deleteListener = deleteListener;
    }

    public void updateList(List<HotelRoom> newRooms) {
        this.rooms = newRooms;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        HotelRoom room = rooms.get(position);
        holder.tvNumber.setText(room.getNumber());
        holder.tvType.setText(room.getType());
        holder.tvStatus.setText(room.getStatus());
        
        // Show delete button only for Manager
        if (userRole != null && userRole.equalsIgnoreCase("MANAGER")) {
            holder.llActions.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onDelete(room);
                }
            });
        } else {
            holder.llActions.setVisibility(View.GONE);
        }
        
        // Only allow click for non-managers (clients and receptionists)
        if (userRole != null && !userRole.equalsIgnoreCase("MANAGER")) {
            holder.itemView.setOnClickListener(v -> listener.onRoomClick(room));
        } else {
            holder.itemView.setOnClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return rooms != null ? rooms.size() : 0;
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView tvNumber, tvType, tvStatus;
        LinearLayout llActions;
        Button btnDelete;
        
        RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumber = itemView.findViewById(R.id.tvRoomNumber);
            tvType = itemView.findViewById(R.id.tvRoomType);
            tvStatus = itemView.findViewById(R.id.tvRoomStatus);
            llActions = itemView.findViewById(R.id.llRoomActions);
            btnDelete = itemView.findViewById(R.id.btnDeleteRoom);
        }
    }
}