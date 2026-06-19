package com.shopease.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.model.OrderItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.VH> {
    private final List<OrderItem> items = new ArrayList<>();

    public void submit(List<OrderItem> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_line, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        OrderItem i = items.get(position);
        String n = i.getProductName() != null ? i.getProductName() : ("Product #" + i.getProductId());
        h.name.setText(String.format(Locale.US, "%s  x%d", n, i.getQuantity()));
        h.total.setText(String.format(Locale.US, "$%.2f", i.getLineTotal()));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, total;
        VH(@NonNull View v) { super(v); name = v.findViewById(R.id.txtLineName); total = v.findViewById(R.id.txtLineTotal); }
    }
}
