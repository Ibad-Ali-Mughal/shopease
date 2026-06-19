package com.shopease.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.model.Order;
import com.shopease.app.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.VH> {
    public interface OnToggle { void onToggle(Order o); }

    private final List<Order> items = new ArrayList<>();
    private final OnToggle listener;

    public PaymentAdapter(OnToggle listener) { this.listener = listener; }

    public void submit(List<Order> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payment, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Order o = items.get(position);
        h.orderId.setText(String.format(Locale.US, "Order #%d", o.getId()));
        h.customer.setText(o.getCustomerName() != null ? o.getCustomerName() : "");
        h.amount.setText(String.format(Locale.US, "$%.2f", o.getTotalAmount()));
        h.method.setText(o.getPaymentMethod());
        h.status.setText(o.getPaymentStatus());
        boolean collected = Constants.PAY_COLLECTED.equals(o.getPaymentStatus());
        h.btnToggle.setText(collected ? "Mark Pending" : "Mark Collected");
        h.btnToggle.setOnClickListener(v -> listener.onToggle(o));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView orderId, customer, amount, method, status, btnToggle;
        VH(@NonNull View v) {
            super(v);
            orderId = v.findViewById(R.id.txtOrderId);
            customer = v.findViewById(R.id.txtCustomer);
            amount = v.findViewById(R.id.txtAmount);
            method = v.findViewById(R.id.txtMethod);
            status = v.findViewById(R.id.txtPaymentStatus);
            btnToggle = v.findViewById(R.id.btnToggle);
        }
    }
}
