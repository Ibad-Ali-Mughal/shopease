package com.shopease.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.model.User;

import java.util.ArrayList;
import java.util.List;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.VH> {
    public interface OnCustomerClick { void onClick(User u); }

    private final List<User> items = new ArrayList<>();
    private final OnCustomerClick listener;

    public CustomerAdapter(OnCustomerClick listener) { this.listener = listener; }

    public void submit(List<User> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_customer, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        User u = items.get(position);
        h.name.setText(u.getFullName());
        h.email.setText(u.getEmail());
        h.phone.setText(u.getPhone());
        h.itemView.setOnClickListener(v -> { if (listener != null) listener.onClick(u); });
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, email, phone;
        VH(@NonNull View v) {
            super(v);
            name = v.findViewById(R.id.txtName);
            email = v.findViewById(R.id.txtEmail);
            phone = v.findViewById(R.id.txtPhone);
        }
    }
}
