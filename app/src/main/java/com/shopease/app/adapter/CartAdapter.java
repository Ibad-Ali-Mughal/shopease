package com.shopease.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.shopease.app.R;
import com.shopease.app.model.CartItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {
    public interface OnCartAction {
        void onIncrease(CartItem item);
        void onDecrease(CartItem item);
        void onRemove(CartItem item);
    }

    private final List<CartItem> items = new ArrayList<>();
    private final OnCartAction listener;

    public CartAdapter(OnCartAction listener) { this.listener = listener; }

    public void submit(List<CartItem> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        CartItem c = items.get(position);
        String name = c.getProduct() != null ? c.getProduct().getName() : "Product";
        double price = c.getProduct() != null ? c.getProduct().getPrice() : 0;
        h.name.setText(name);
        h.price.setText(String.format(Locale.US, "$%.2f", price));
        h.qty.setText(String.valueOf(c.getQuantity()));
        h.lineTotal.setText(String.format(Locale.US, "$%.2f", c.getLineTotal()));
        if (c.getProduct() != null) {
            Glide.with(h.image.getContext()).load(c.getProduct().getImageUrl())
                    .placeholder(R.drawable.ic_placeholder).centerCrop().into(h.image);
        }
        h.btnPlus.setOnClickListener(v -> listener.onIncrease(c));
        h.btnMinus.setOnClickListener(v -> listener.onDecrease(c));
        h.btnRemove.setOnClickListener(v -> listener.onRemove(c));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView image; TextView name, price, qty, lineTotal;
        ImageButton btnPlus, btnMinus, btnRemove;
        VH(@NonNull View v) {
            super(v);
            image = v.findViewById(R.id.imgCart);
            name = v.findViewById(R.id.txtName);
            price = v.findViewById(R.id.txtPrice);
            qty = v.findViewById(R.id.txtQty);
            lineTotal = v.findViewById(R.id.txtLineTotal);
            btnPlus = v.findViewById(R.id.btnPlus);
            btnMinus = v.findViewById(R.id.btnMinus);
            btnRemove = v.findViewById(R.id.btnRemove);
        }
    }
}
