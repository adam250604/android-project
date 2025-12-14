package com.example.hotelapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class StaffAdapter extends RecyclerView.Adapter<StaffAdapter.StaffViewHolder> {
    private List<User> staffList;
    private OnStaffDeleteListener deleteListener;

    public interface OnStaffDeleteListener {
        void onDelete(User staff);
    }

    public StaffAdapter(List<User> staffList, OnStaffDeleteListener deleteListener) {
        this.staffList = staffList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public StaffViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_staff, parent, false);
        return new StaffViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StaffViewHolder holder, int position) {
        User staff = staffList.get(position);
        holder.tvName.setText(staff.getName());
        holder.tvEmail.setText(staff.getEmail());
        
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(staff);
            }
        });
    }

    @Override
    public int getItemCount() {
        return staffList.size();
    }

    public void updateList(List<User> newList) {
        if (newList == null) {
            this.staffList = new ArrayList<>();
        } else {
            this.staffList = newList;
        }
        notifyDataSetChanged();
    }

    static class StaffViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail;
        Button btnDelete;

        StaffViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvStaffName);
            tvEmail = itemView.findViewById(R.id.tvStaffEmail);
            btnDelete = itemView.findViewById(R.id.btnDeleteStaff);
        }
    }
}

