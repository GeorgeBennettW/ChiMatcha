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
import com.chimatcha.app.data.entity.CartItem;
import com.chimatcha.app.util.PriceFormatter;

public class CartItemAdapter extends ListAdapter<CartItem, CartItemAdapter.VH> {
    public interface OnQtyChange { void onChange(CartItem item); }
    public interface OnDelete { void onDelete(CartItem item); }
    public interface OnEdit { void onEdit(CartItem item); }

    private final OnQtyChange onIncrease, onDecrease;
    private final OnDelete onDelete;
    private final OnEdit onEdit;

    public CartItemAdapter(OnQtyChange onIncrease, OnQtyChange onDecrease, OnDelete onDelete, OnEdit onEdit) {
        super(DIFF);
        this.onIncrease = onIncrease;
        this.onDecrease = onDecrease;
        this.onDelete = onDelete;
        this.onEdit = onEdit;
    }

    private static final DiffUtil.ItemCallback<CartItem> DIFF = new DiffUtil.ItemCallback<CartItem>() {
        @Override public boolean areItemsTheSame(@NonNull CartItem a, @NonNull CartItem b) { return a.id == b.id; }
        @Override public boolean areContentsTheSame(@NonNull CartItem a, @NonNull CartItem b) {
            return a.qty == b.qty && a.priceTotalIdr == b.priceTotalIdr;
        }
    };

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        CartItem item = getItem(pos);
        h.tvName.setText(item.productName);
        h.tvQty.setText(String.valueOf(item.qty));
        h.tvPrice.setText(PriceFormatter.format(item.priceTotalIdr));

        StringBuilder custom = new StringBuilder();
        appendPart(custom, item.size);
        appendPart(custom, item.iceLevel);
        appendPart(custom, item.sugarLevel);
        appendPart(custom, item.milkOption);
        appendPart(custom, item.addonsCsv);
        h.tvCustomization.setText(custom.toString());

        int resId = h.itemView.getContext().getResources().getIdentifier(
            item.productImageResName, "drawable", h.itemView.getContext().getPackageName());
        if (resId != 0) h.iv.setImageResource(resId);

        h.btnPlus.setOnClickListener(v -> {
            int p = h.getBindingAdapterPosition();
            if (p != RecyclerView.NO_POSITION) onIncrease.onChange(getItem(p));
        });
        h.btnMinus.setOnClickListener(v -> {
            int p = h.getBindingAdapterPosition();
            if (p != RecyclerView.NO_POSITION) onDecrease.onChange(getItem(p));
        });
        h.btnDelete.setOnClickListener(v -> {
            int p = h.getBindingAdapterPosition();
            if (p != RecyclerView.NO_POSITION) onDelete.onDelete(getItem(p));
        });
        // Tapping the image, name, or customisation text → edit
        android.view.View.OnClickListener editClick = v -> {
            int p = h.getBindingAdapterPosition();
            if (p != RecyclerView.NO_POSITION) onEdit.onEdit(getItem(p));
        };
        h.iv.setOnClickListener(editClick);
        h.tvName.setOnClickListener(editClick);
        h.tvCustomization.setOnClickListener(editClick);
        if (h.editHint != null) h.editHint.setOnClickListener(editClick);
    }

    private static void appendPart(StringBuilder sb, String value) {
        if (value == null || value.trim().isEmpty()) return;
        if (sb.length() > 0) sb.append(" · ");
        sb.append(value.trim());
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView iv;
        TextView tvName, tvCustomization, tvPrice, tvQty, editHint;
        View btnPlus, btnMinus, btnDelete;
        VH(View v) {
            super(v);
            iv = v.findViewById(R.id.iv_product);
            tvName = v.findViewById(R.id.tv_name);
            tvCustomization = v.findViewById(R.id.tv_customization);
            tvPrice = v.findViewById(R.id.tv_price);
            tvQty = v.findViewById(R.id.tv_qty);
            btnPlus = v.findViewById(R.id.btn_plus);
            btnMinus = v.findViewById(R.id.btn_minus);
            btnDelete = v.findViewById(R.id.btn_delete);
            editHint = v.findViewById(R.id.tv_edit_hint);
        }
    }
}
