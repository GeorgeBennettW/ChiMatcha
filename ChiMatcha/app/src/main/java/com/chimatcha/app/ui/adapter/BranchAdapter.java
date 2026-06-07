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
import com.chimatcha.app.data.entity.Branch;

public class BranchAdapter extends ListAdapter<Branch, BranchAdapter.VH> {
    public interface OnBranchSelect { void onSelect(Branch branch); }

    private int selectedBranchId;
    private final OnBranchSelect listener;

    public BranchAdapter(int selectedBranchId, OnBranchSelect listener) {
        super(DIFF);
        this.selectedBranchId = selectedBranchId;
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Branch> DIFF = new DiffUtil.ItemCallback<Branch>() {
        @Override public boolean areItemsTheSame(@NonNull Branch a, @NonNull Branch b) { return a.id == b.id; }
        @Override public boolean areContentsTheSame(@NonNull Branch a, @NonNull Branch b) { return a.name.equals(b.name); }
    };

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_branch, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Branch b = getItem(pos);
        h.tvName.setText(b.name);
        h.tvAddress.setText(b.address);
        h.tvHours.setText(b.hours);
        h.tvDistance.setText(b.distance);
        h.tvQueue.setText(b.queueStatus);

        // Queue badge color
        int colorRes;
        switch (b.queueColorType) {
            case "gold":    colorRes = R.drawable.bg_pill_gold; break;
            case "error":   colorRes = R.drawable.bg_pill_error; break;
            default:        colorRes = R.drawable.bg_pill_green; break;
        }
        h.tvQueue.setBackgroundResource(colorRes);

        // Branch image
        int resId = h.itemView.getContext().getResources().getIdentifier(
            b.imageResName, "drawable", h.itemView.getContext().getPackageName());
        if (resId != 0) h.ivBranch.setImageResource(resId);

        // Selected state — gold border
        boolean isSelected = (b.id == selectedBranchId);
        h.itemView.setSelected(isSelected);
        h.itemView.setBackgroundResource(isSelected
            ? R.drawable.bg_branch_selected
            : R.drawable.bg_branch_selector);

        h.btnSelect.setOnClickListener(v -> {
            selectedBranchId = b.id;
            notifyDataSetChanged();
            listener.onSelect(b);
        });
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivBranch;
        TextView tvName, tvAddress, tvHours, tvDistance, tvQueue;
        View btnSelect;
        VH(View v) {
            super(v);
            ivBranch    = v.findViewById(R.id.iv_branch);
            tvName      = v.findViewById(R.id.tv_name);
            tvAddress   = v.findViewById(R.id.tv_address);
            tvHours     = v.findViewById(R.id.tv_hours);
            tvDistance  = v.findViewById(R.id.tv_distance);
            tvQueue     = v.findViewById(R.id.tv_queue);
            btnSelect   = v.findViewById(R.id.btn_select);
        }
    }
}
