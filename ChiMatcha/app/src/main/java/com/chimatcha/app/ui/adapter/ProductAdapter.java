package com.chimatcha.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.chimatcha.app.R;
import com.chimatcha.app.data.entity.Product;
import com.chimatcha.app.util.PriceFormatter;

public class ProductAdapter extends ListAdapter<Product, ProductAdapter.VH> {
    public interface OnProductClick { void onClick(Product product); }
    private final OnProductClick listener;

    public ProductAdapter(OnProductClick listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Product> DIFF = new DiffUtil.ItemCallback<Product>() {
        @Override public boolean areItemsTheSame(@NonNull Product a, @NonNull Product b) { return a.id == b.id; }
        @Override public boolean areContentsTheSame(@NonNull Product a, @NonNull Product b) {
            return a.name.equals(b.name) && a.priceIdr == b.priceIdr;
        }
    };

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Product p = getItem(pos);
        h.tvName.setText(p.name);
        h.tvDesc.setText(p.description);
        h.tvPrice.setText(PriceFormatter.format(p.priceIdr));
        int resId = h.itemView.getContext().getResources().getIdentifier(
            p.imageResName, "drawable", h.itemView.getContext().getPackageName());
        if (resId != 0) h.iv.setImageResource(resId);
        h.itemView.setOnClickListener(v -> listener.onClick(p));
        h.btnAdd.setOnClickListener(v -> listener.onClick(p));
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView iv;
        TextView tvName, tvDesc, tvPrice;
        View btnAdd;
        VH(View v) {
            super(v);
            iv = v.findViewById(R.id.iv_product);
            tvName = v.findViewById(R.id.tv_name);
            tvDesc = v.findViewById(R.id.tv_desc);
            tvPrice = v.findViewById(R.id.tv_price);
            btnAdd = v.findViewById(R.id.btn_add);
        }
    }
}
