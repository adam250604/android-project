package com.example.hotelapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PasswordRequestAdapter extends RecyclerView.Adapter<PasswordRequestAdapter.RequestViewHolder> {
    private List<PasswordResetRequest> requests;
    private OnRequestActionListener listener;

    public interface OnRequestActionListener {
        void onApprove(PasswordResetRequest request);
        void onReject(PasswordResetRequest request);
    }

    public PasswordRequestAdapter(List<PasswordResetRequest> requests, OnRequestActionListener listener) {
        this.requests = requests;
        this.listener = listener;
    }

    public void updateList(List<PasswordResetRequest> newRequests) {
        this.requests = newRequests;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_password_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        PasswordResetRequest request = requests.get(position);
        holder.tvName.setText(request.getName());
        holder.tvEmail.setText(request.getEmail());
        holder.tvRole.setText("Role: " + request.getRole());

        holder.btnApprove.setOnClickListener(v -> {
            if (listener != null) {
                listener.onApprove(request);
            }
        });

        holder.btnReject.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReject(request);
            }
        });
    }

    @Override
    public int getItemCount() {
        return requests != null ? requests.size() : 0;
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvRole;
        Button btnApprove, btnReject;

        RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvRequestName);
            tvEmail = itemView.findViewById(R.id.tvRequestEmail);
            tvRole = itemView.findViewById(R.id.tvRequestRole);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}

