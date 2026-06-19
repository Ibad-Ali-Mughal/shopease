package com.shopease.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {
    public interface OnCategoryClick { void onClick(Category c, int position); }

    private final List<Category> items = new ArrayList<>();
    private int selected = 0;
    private final OnCategoryClick listener;

    public CategoryAdapter(OnCategoryClick listener) { this.listener = listener; }

    public void submit(List<Category> data) {
        items.clear();
        Category all = new Category(0, "All");
        items.add(all);
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Category c = items.get(position);
        h.chip.setText(c.getCategoryName());
        boolean isSel = position == selected;
        h.chip.setBackgroundResource(isSel ? R.drawable.bg_status_chip : R.drawable.bg_search);
        h.chip.setTextColor(ContextCompat.getColor(h.chip.getContext(),
                isSel ? R.color.primary : R.color.text_secondary));
        h.itemView.setOnClickListener(v -> {
            int prev = selected; selected = h.getAdapterPosition();
            notifyItemChanged(prev); notifyItemChanged(selected);
            if (listener != null) listener.onClick(c, selected);
        });
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView chip;
        VH(@NonNull View v) { super(v); chip = v.findViewById(R.id.txtCategory); }
    }
}
