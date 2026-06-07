package com.chimatcha.app.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.chimatcha.app.R;
import com.chimatcha.app.data.entity.Order;
import com.chimatcha.app.util.PriceFormatter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class OrderAdapter extends ListAdapter<Order, OrderAdapter.VH> {
    public interface OnOrderClick { void onClick(Order order); }
    private final OnOrderClick trackListener;
    private final OnOrderClick reorderListener;

    public OrderAdapter(OnOrderClick trackListener, OnOrderClick reorderListener) {
        super(DIFF);
        this.trackListener = trackListener;
        this.reorderListener = reorderListener;
    }

    private static final DiffUtil.ItemCallback<Order> DIFF = new DiffUtil.ItemCallback<Order>() {
        @Override public boolean areItemsTheSame(@NonNull Order a, @NonNull Order b) { return a.id == b.id; }
        @Override public boolean areContentsTheSame(@NonNull Order a, @NonNull Order b) {
            return a.status.equals(b.status)
                && a.currentStep == b.currentStep
                && a.totalIdr == b.totalIdr
                && a.itemCount == b.itemCount
                && String.valueOf(a.itemsJson).equals(String.valueOf(b.itemsJson))
                && String.valueOf(a.primaryProductName).equals(String.valueOf(b.primaryProductName))
                && String.valueOf(a.primaryItemCustomization).equals(String.valueOf(b.primaryItemCustomization));
        }
    };

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_order, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Order order = getItem(pos);
        android.content.Context ctx = h.itemView.getContext();

        String[] imageNames = (order.itemsJson != null && !order.itemsJson.isEmpty())
            ? order.itemsJson.split(",") : new String[0];
        if (imageNames.length == 0 && hasText(order.primaryProductImageResName)) {
            imageNames = new String[]{order.primaryProductImageResName};
        }
        String[] productNames = resolveProductNames(imageNames);
        String productName = hasText(order.primaryProductName)
            ? order.primaryProductName
            : (productNames.length > 0 ? productNames[0] : "Sakura Matcha Latte");
        int itemCount = order.itemCount > 0 ? order.itemCount : Math.max(productNames.length, 1);
        int extraCount = Math.max(itemCount - 1, 0);

        h.tvDate.setText(buildDateLine(order));
        h.tvBranch.setText(displayBranch(order.branchName));
        h.tvProductName.setText(productName);
        h.tvTotal.setText(PriceFormatter.format(order.totalIdr));
        h.tvProductPrice.setText(PriceFormatter.format(primaryPrice(order, imageNames)));

        boolean isDessert = isDessertProduct(order.primaryProductImageResName);
        String detailLine = detailLine(order.primaryItemCustomization, extraCount, isDessert);
        if (hasText(detailLine)) {
            h.tvProductExtra.setVisibility(View.VISIBLE);
            h.tvProductExtra.setText(detailLine);
        } else {
            h.tvProductExtra.setVisibility(View.GONE);
        }

        h.tvStatus.setText(order.status.toUpperCase(Locale.US));
        switch (order.status) {
            case "Completed":
                h.tvStatus.setBackgroundResource(R.drawable.bg_pill_green);
                h.tvStatus.setTextColor(ctx.getColor(R.color.dark_green));
                break;
            case "Cancelled":
                h.tvStatus.setBackgroundResource(R.drawable.bg_pill_error);
                h.tvStatus.setTextColor(ctx.getColor(R.color.error));
                break;
            default:
                h.tvStatus.setBackgroundResource(R.drawable.bg_pill_gold);
                h.tvStatus.setTextColor(ctx.getColor(R.color.gold));
                break;
        }

        loadProductImage(ctx, h.ivProduct1, imageNames, 0);
        if (imageNames.length > 1) {
            h.ivProduct2.setVisibility(View.VISIBLE);
            loadProductImage(ctx, h.ivProduct2, imageNames, 1);
        } else {
            h.ivProduct2.setVisibility(View.GONE);
        }

        h.btnTrack.setOnClickListener(null);
        h.btnReorder.setOnClickListener(null);
        h.btnRate.setOnClickListener(null);

        if ("Preparing".equals(order.status)) {
            h.layoutOrderMeta.setVisibility(View.VISIBLE);
            h.divider.setVisibility(View.VISIBLE);
            h.tvProductPrice.setVisibility(View.GONE);
            h.tvEta.setVisibility(View.VISIBLE);
            h.tvEta.setText(hasText(order.etaText) ? order.etaText : "Ready in 12-15 mins");
            h.btnTrack.setVisibility(View.VISIBLE);
            h.btnReorder.setVisibility(View.GONE);
            h.btnRate.setVisibility(View.GONE);
            h.btnTrack.setOnClickListener(v -> trackListener.onClick(order));
            h.itemView.setOnClickListener(v -> trackListener.onClick(order));
        } else if ("Completed".equals(order.status)) {
            h.layoutOrderMeta.setVisibility(View.VISIBLE);
            h.divider.setVisibility(View.GONE);
            h.tvProductPrice.setVisibility(View.VISIBLE);
            h.tvEta.setVisibility(View.VISIBLE);
            h.tvEta.setText(hasText(order.etaText) ? order.etaText : "Picked up successfully");
            h.btnTrack.setVisibility(View.GONE);
            h.btnRate.setVisibility(View.VISIBLE);
            h.btnReorder.setVisibility(View.VISIBLE);
            h.itemView.setOnClickListener(v -> trackListener.onClick(order));
            h.btnRate.setOnClickListener(v -> showRatingDialog(ctx, order));
            h.btnReorder.setOnClickListener(v -> reorderListener.onClick(order));
        } else {
            h.layoutOrderMeta.setVisibility(View.VISIBLE);
            h.divider.setVisibility(View.GONE);
            h.tvProductPrice.setVisibility(View.VISIBLE);
            h.tvEta.setVisibility(View.VISIBLE);
            h.tvEta.setText(hasText(order.etaText) ? order.etaText : "Cancelled before preparation");
            h.btnTrack.setVisibility(View.GONE);
            h.btnRate.setVisibility(View.GONE);
            h.btnReorder.setVisibility(View.VISIBLE);
            h.itemView.setOnClickListener(null);
            h.btnReorder.setOnClickListener(v -> reorderListener.onClick(order));
        }
    }

    private void showRatingDialog(Context ctx, Order order) {
        final int[] selectedRating = {0};
        final String[] stars = {"☆", "☆", "☆", "☆", "☆"};

        // Build star row programmatically
        LinearLayout starRow = new LinearLayout(ctx);
        starRow.setOrientation(LinearLayout.HORIZONTAL);
        starRow.setGravity(android.view.Gravity.CENTER);
        starRow.setPadding(0, 32, 0, 8);
        TextView[] starViews = new TextView[5];
        int starSizePx = (int)(32 * ctx.getResources().getDisplayMetrics().density);
        for (int i = 0; i < 5; i++) {
            TextView tv = new TextView(ctx);
            tv.setText("☆");
            tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 36f);
            tv.setPadding(8, 0, 8, 0);
            tv.setTextColor(ctx.getColor(R.color.gold));
            starViews[i] = tv;
            starRow.addView(tv);
            final int idx = i + 1;
            tv.setOnClickListener(v2 -> {
                selectedRating[0] = idx;
                for (int j = 0; j < 5; j++) {
                    starViews[j].setText(j < idx ? "★" : "☆");
                }
            });
        }

        // Header text
        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 24, 48, 0);
        TextView header = new TextView(ctx);
        header.setText("How was your order?");
        header.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15f);
        header.setTextColor(ctx.getColor(R.color.text_muted));
        header.setGravity(android.view.Gravity.CENTER);
        container.addView(header);
        container.addView(starRow);

        new MaterialAlertDialogBuilder(ctx)
            .setTitle(order.primaryProductName)
            .setView(container)
            .setPositiveButton("Submit", (dialog, which) -> {
                if (selectedRating[0] == 0) {
                    android.widget.Toast.makeText(ctx, "Please select a rating", android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    android.widget.Toast.makeText(ctx,
                        "Thanks! You rated this " + selectedRating[0] + (selectedRating[0] == 1 ? " star" : " stars"),
                        android.widget.Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private String buildDateLine(Order order) {
        if ("Preparing".equals(order.status)) {
            return "Just now - #" + order.orderNumber;
        }
        return new SimpleDateFormat("MMM d, yyyy", Locale.US).format(new Date(order.createdAt))
            + " - #" + order.orderNumber;
    }

    private void loadProductImage(android.content.Context ctx, ImageView iv, String[] names, int index) {
        iv.setAlpha(1f);
        if (index < names.length && !names[index].trim().isEmpty()) {
            int resId = ctx.getResources().getIdentifier(
                names[index].trim(), "drawable", ctx.getPackageName());
            if (resId != 0) {
                iv.setImageResource(resId);
                return;
            }
        }
        int fallback = ctx.getResources().getIdentifier(
            "sakura_matcha_latte", "drawable", ctx.getPackageName());
        if (fallback != 0) iv.setImageResource(fallback);
    }

    private String[] resolveProductNames(String[] imageNames) {
        String[] result = new String[imageNames.length];
        for (int i = 0; i < imageNames.length; i++) {
            switch (imageNames[i].trim()) {
                case "signature_matcha_latte":   result[i] = "Signature Matcha Latte"; break;
                case "strawberry_matcha_latte":  result[i] = "Strawberry Matcha Latte"; break;
                case "sakura_matcha_latte":      result[i] = "Sakura Matcha Latte"; break;
                case "ice_pure_matcha":          result[i] = "Iced Pure Matcha"; break;
                case "matcha_frappe":            result[i] = "Matcha Frappe"; break;
                case "hojicha_latte":            result[i] = "Hojicha Latte"; break;
                case "matcha_cheesecake":        result[i] = "Matcha Cheesecake"; break;
                case "matcha_mochi":             result[i] = "Matcha Mochi"; break;
                default:                         result[i] = imageNames[i].trim(); break;
            }
        }
        return result;
    }

    private int primaryPrice(Order order, String[] imageNames) {
        if (order.primaryItemPriceIdr > 0) return order.primaryItemPriceIdr;
        if (imageNames.length == 0) return order.totalIdr;
        switch (imageNames[0].trim()) {
            case "signature_matcha_latte":   return 32000;
            case "strawberry_matcha_latte":  return 38000;
            case "sakura_matcha_latte":      return 39000;
            case "ice_pure_matcha":          return 28000;
            case "matcha_frappe":            return 36000;
            case "hojicha_latte":            return 34000;
            case "matcha_cheesecake":        return 55000;
            case "matcha_mochi":             return 24000;
            default:                         return order.totalIdr;
        }
    }

    private String displayBranch(String branchName) {
        if (branchName == null || branchName.trim().isEmpty()) return "Chi Matcha Central Park";
        if (branchName.startsWith("Chi Matcha")) return branchName;
        if (branchName.contains("Central Park")) return "Chi Matcha Central Park";
        if (branchName.contains("Grand Indonesia")) return "Chi Matcha Grand Indonesia";
        if (branchName.contains("Senayan")) return "Chi Matcha Senayan";
        return "Chi Matcha " + branchName;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private boolean isDessertProduct(String imageResName) {
        return "matcha_cheesecake".equals(imageResName) || "matcha_mochi".equals(imageResName);
    }

    private String filterCustomizationForDessert(String customization, boolean isDessert) {
        if (!isDessert || !hasText(customization)) return customization;
        // For desserts keep only the size part (first segment before " - ")
        String[] parts = customization.split(" - ");
        return parts.length > 0 && hasText(parts[0]) ? parts[0] : "";
    }

    private String detailLine(String customization, int extraCount, boolean isDessert) {
        String filtered = filterCustomizationForDessert(customization, isDessert);
        String extra = extraCount > 0
            ? "+ " + extraCount + " more item" + (extraCount > 1 ? "s" : "")
            : "";
        if (hasText(filtered) && hasText(extra)) return filtered + " | " + extra;
        if (hasText(filtered)) return filtered;
        return extra;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvDate, tvStatus, tvBranch, tvEta, tvTotal;
        TextView tvProductName, tvProductExtra, tvProductPrice;
        ImageView ivProduct1, ivProduct2;
        View btnTrack, btnReorder, btnRate, layoutOrderMeta, divider;

        VH(View v) {
            super(v);
            tvDate = v.findViewById(R.id.tv_date);
            tvStatus = v.findViewById(R.id.tv_status);
            tvBranch = v.findViewById(R.id.tv_branch);
            tvEta = v.findViewById(R.id.tv_eta);
            tvTotal = v.findViewById(R.id.tv_total);
            tvProductName = v.findViewById(R.id.tv_product_name);
            tvProductExtra = v.findViewById(R.id.tv_product_extra);
            tvProductPrice = v.findViewById(R.id.tv_product_price);
            ivProduct1 = v.findViewById(R.id.iv_product1);
            ivProduct2 = v.findViewById(R.id.iv_product2);
            btnTrack = v.findViewById(R.id.btn_track);
            btnReorder = v.findViewById(R.id.btn_reorder);
            btnRate = v.findViewById(R.id.btn_rate);
            layoutOrderMeta = v.findViewById(R.id.layout_order_meta);
            divider = v.findViewById(R.id.divider);
        }
    }
}
