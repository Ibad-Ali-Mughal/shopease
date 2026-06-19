package com.shopease.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.shopease.app.R;
import com.shopease.app.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.VH> {
    public interface OnProductClick { void onClick(Product p); }

    private final List<Product> items = new ArrayList<>();
    private final OnProductClick listener;

    public ProductAdapter(OnProductClick listener) { this.listener = listener; }

    public void submit(List<Product> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Product p = items.get(position);
        h.name.setText(p.getName());
        h.price.setText(String.format(Locale.US, "$%.2f", p.getPrice()));
        Glide.with(h.image.getContext())
                .load(p.getImageUrl())
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .centerCrop()
                .into(h.image);
        h.itemView.setOnClickListener(v -> { if (listener != null) listener.onClick(p); });
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView image; TextView name, price;
        VH(@NonNull View v) {
            super(v);
            image = v.findViewById(R.id.imgProduct);
            name = v.findViewById(R.id.txtName);
            price = v.findViewById(R.id.txtPrice);
        }
    }
}
