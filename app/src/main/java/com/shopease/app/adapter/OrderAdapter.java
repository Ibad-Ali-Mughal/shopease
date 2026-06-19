package com.shopease.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.model.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.VH> {
    public interface OnOrderClick { void onClick(Order o); }

    private final List<Order> items = new ArrayList<>();
    private final OnOrderClick listener;
    private final boolean showCustomer;

    public OrderAdapter(boolean showCustomer, OnOrderClick listener) {
        this.showCustomer = showCustomer; this.listener = listener;
    }

    public void submit(List<Order> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Order o = items.get(position);
        h.orderId.setText(String.format(Locale.US, "Order #%d", o.getId()));
        h.date.setText(formatDate(o.getCreatedAt()));
        h.total.setText(String.format(Locale.US, "$%.2f", o.getTotalAmount()));
        h.status.setText(o.getOrderStatus());
        h.status.setTextColor(StatusColors.forStatus(h.status.getContext(), o.getOrderStatus()));
        if (showCustomer && o.getCustomerName() != null && !o.getCustomerName().isEmpty()) {
            h.customer.setVisibility(View.VISIBLE);
            h.customer.setText(o.getCustomerName());
        } else {
            h.customer.setVisibility(View.GONE);
        }
        h.itemView.setOnClickListener(v -> { if (listener != null) listener.onClick(o); });
    }

    private String formatDate(String iso) {
        if (iso == null || iso.length() < 10) return iso;
        return iso.substring(0, 10);
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView orderId, date, total, status, customer;
        VH(@NonNull View v) {
            super(v);
            orderId = v.findViewById(R.id.txtOrderId);
            date = v.findViewById(R.id.txtDate);
            total = v.findViewById(R.id.txtTotal);
            status = v.findViewById(R.id.txtStatus);
            customer = v.findViewById(R.id.txtCustomer);
        }
    }
}
