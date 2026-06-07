package com.chimatcha.app.ui.track;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;
import com.chimatcha.app.R;
import com.chimatcha.app.data.entity.CartItem;
import com.chimatcha.app.data.entity.Order;
import com.chimatcha.app.util.PriceFormatter;
import com.chimatcha.app.viewmodel.OrderViewModel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

public class TrackFragment extends Fragment {

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_track, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        OrderViewModel orderVM = new ViewModelProvider(this).get(OrderViewModel.class);

        boolean fromSuccess = getArguments() != null && getArguments().getBoolean("fromSuccess", false);
        view.findViewById(R.id.btn_back).setOnClickListener(v -> {
            if (fromSuccess) {
                // Pop bag + success off the stack and land on the orders list
                Navigation.findNavController(v).navigate(
                    R.id.orderFragment,
                    null,
                    new NavOptions.Builder()
                        .setPopUpTo(R.id.homeFragment, false)
                        .setEnterAnim(R.anim.slide_in_left)
                        .setExitAnim(R.anim.slide_out_right)
                        .build());
            } else {
                Navigation.findNavController(v).popBackStack();
            }
        });

        int orderId = getArguments() != null ? getArguments().getInt("orderId", 0) : 0;
        if (orderId <= 0) return;

        orderVM.fetchById(orderId, order -> {
            if (order == null) return;
            bindOrder(view, order);
        });
    }

    private void bindOrder(View view, Order order) {
        ((TextView) view.findViewById(R.id.tv_order_number)).setText("#" + order.orderNumber);
        ((TextView) view.findViewById(R.id.tv_status_label)).setText(statusLabel(order));
        ((TextView) view.findViewById(R.id.tv_branch_name))
            .setText(displayBranch(order.branchName) + " - #" + order.orderNumber);

        TextView tvEta = view.findViewById(R.id.tv_eta);
        if ("Preparing".equals(order.status)) {
            tvEta.setText("Est. ready in 12-15 mins");
        } else if ("Completed".equals(order.status)) {
            tvEta.setText("Picked up successfully");
        } else {
            tvEta.setText("Order cancelled");
        }

        renderTimeline(view, order.currentStep, order.createdAt, order.status);
        bindSummary(view, order);
    }

    private String statusLabel(Order order) {
        if ("Completed".equals(order.status)) return "Picked Up";
        if ("Cancelled".equals(order.status)) return "Cancelled";
        String[] labels = {"", "Order Received", "Freshly Crafting", "Ready for Pickup", "Picked Up"};
        return (order.currentStep > 0 && order.currentStep < labels.length)
            ? labels[order.currentStep] : "Freshly Crafting";
    }

    // ── Order Summary ──────────────────────────────────────────────────────────

    private void bindSummary(View view, Order order) {
        List<CartItem> items = parseItemsDetail(order.itemsDetailJson);

        // Fall back to primary item when no detail JSON available
        if (items.isEmpty()) {
            CartItem fallback = new CartItem();
            fallback.productName = hasText(order.primaryProductName)
                ? order.primaryProductName : "Sakura Matcha Latte";
            fallback.productImageResName = hasText(order.primaryProductImageResName)
                ? order.primaryProductImageResName : "sakura_matcha_latte";
            fallback.qty = Math.max(order.itemCount, 1);
            String[] parts = hasText(order.primaryItemCustomization)
                ? order.primaryItemCustomization.split(" - ") : new String[0];
            fallback.size       = parts.length > 0 ? parts[0] : "Regular";
            fallback.iceLevel   = parts.length > 1 ? parts[1] : "Normal Ice";
            fallback.sugarLevel = parts.length > 2 ? parts[2] : "75%";
            fallback.milkOption = parts.length > 3 ? parts[3] : "Fresh Milk";
            fallback.addonsCsv  = "";
            fallback.priceTotalIdr = order.primaryItemPriceIdr > 0
                ? order.primaryItemPriceIdr : order.subtotalIdr;
            items.add(fallback);
        }

        // Populate per-item rows
        LinearLayout container = view.findViewById(R.id.ll_items_container);
        container.removeAllViews();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                // Thin separator between items
                View sep = new View(requireContext());
                LinearLayout.LayoutParams sepLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
                sepLp.bottomMargin = dp(10);
                sep.setLayoutParams(sepLp);
                sep.setBackgroundColor(requireContext().getColor(R.color.beige));
                container.addView(sep);
            }
            container.addView(buildItemRow(items.get(i)));
        }

        // Payment summary rows
        ((TextView) view.findViewById(R.id.tv_pickup_detail))
            .setText(buildPickupLine(order));
        ((TextView) view.findViewById(R.id.tv_payment_detail))
            .setText(hasText(order.paymentMethod) ? order.paymentMethod : "E-Wallet");
        ((TextView) view.findViewById(R.id.tv_subtotal_paid))
            .setText(PriceFormatter.format(order.subtotalIdr));
        ((TextView) view.findViewById(R.id.tv_discount_paid))
            .setText("-" + PriceFormatter.format(order.discountIdr));
        ((TextView) view.findViewById(R.id.tv_tax_paid))
            .setText(PriceFormatter.format(order.taxIdr));
        ((TextView) view.findViewById(R.id.tv_total_paid))
            .setText(PriceFormatter.format(order.totalIdr));
    }

    /** Builds a single horizontal item row: [image] [name + customization] [price] */
    private View buildItemRow(CartItem item) {
        Context ctx = requireContext();

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowLp.bottomMargin = dp(12);
        row.setLayoutParams(rowLp);
        row.setGravity(Gravity.CENTER_VERTICAL);

        // Product image
        ImageView iv = new ImageView(ctx);
        LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(60), dp(60));
        ivLp.setMarginEnd(dp(14));
        iv.setLayoutParams(ivLp);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setBackgroundResource(R.drawable.bg_card_cream);
        if (hasText(item.productImageResName)) {
            int resId = ctx.getResources().getIdentifier(
                item.productImageResName, "drawable", ctx.getPackageName());
            if (resId != 0) iv.setImageResource(resId);
        }
        row.addView(iv);

        // Text column (name + customization)
        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvName = new TextView(ctx);
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nameLp.bottomMargin = dp(3);
        tvName.setLayoutParams(nameLp);
        tvName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvName.setTextColor(ctx.getColor(R.color.text_dark));
        tvName.setTypeface(tvName.getTypeface(), Typeface.BOLD);
        String displayName = hasText(item.productName) ? item.productName : "Item";
        if (item.qty > 1) displayName = item.qty + "× " + displayName;
        tvName.setText(displayName);
        textCol.addView(tvName);

        String customization = buildItemCustomization(item);
        if (hasText(customization)) {
            TextView tvCustom = new TextView(ctx);
            tvCustom.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            tvCustom.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            tvCustom.setTextColor(ctx.getColor(R.color.text_muted));
            tvCustom.setText(customization);
            textCol.addView(tvCustom);
        }

        row.addView(textCol);

        // Price
        TextView tvPrice = new TextView(ctx);
        tvPrice.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tvPrice.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvPrice.setTextColor(ctx.getColor(R.color.dark_green));
        tvPrice.setTypeface(tvPrice.getTypeface(), Typeface.BOLD);
        if (item.priceTotalIdr > 0) tvPrice.setText(PriceFormatter.format(item.priceTotalIdr));
        row.addView(tvPrice);

        return row;
    }

    /** Size + ice/sugar/milk for drinks; size only for desserts. */
    private String buildItemCustomization(CartItem item) {
        boolean isDessert = isDessertProduct(item.productImageResName);
        StringBuilder sb = new StringBuilder();
        if (hasText(item.size)) sb.append(item.size);
        if (!isDessert) {
            if (hasText(item.iceLevel))   { if (sb.length() > 0) sb.append(" - "); sb.append(item.iceLevel); }
            if (hasText(item.sugarLevel)) { if (sb.length() > 0) sb.append(" - "); sb.append(item.sugarLevel); }
            if (hasText(item.milkOption)) { if (sb.length() > 0) sb.append(" - "); sb.append(item.milkOption); }
            if (hasText(item.addonsCsv)) {
                if (sb.length() > 0) sb.append(" - ");
                sb.append(item.addonsCsv.replace(",", ", "));
            }
        }
        return sb.toString();
    }

    /** Parses itemsDetailJson (JSONArray produced by BagFragment) into CartItem list. */
    private List<CartItem> parseItemsDetail(String json) {
        List<CartItem> items = new ArrayList<>();
        if (!hasText(json)) return items;
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                CartItem item = new CartItem();
                item.productId           = obj.optInt("productId", 0);
                item.productName         = obj.optString("productName");
                item.productImageResName = obj.optString("productImageResName");
                item.qty                 = Math.max(obj.optInt("qty", 1), 1);
                item.size                = obj.optString("size", "Regular");
                item.iceLevel            = obj.optString("iceLevel", "");
                item.sugarLevel          = obj.optString("sugarLevel", "");
                item.milkOption          = obj.optString("milkOption", "");
                item.addonsCsv           = obj.optString("addonsCsv", "");
                item.specialRequest      = obj.optString("specialRequest", "");
                item.priceTotalIdr       = obj.optInt("priceTotalIdr", 0);
                items.add(item);
            }
        } catch (Exception ignored) {}
        return items;
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private String buildPickupLine(Order order) {
        String type = hasText(order.pickupType) ? order.pickupType : "ASAP";
        if (order.pickupTimeMillis <= 0) return type;
        return type + " - " + new SimpleDateFormat("HH:mm", Locale.getDefault())
            .format(new Date(order.pickupTimeMillis));
    }

    private boolean isDessertProduct(String imageResName) {
        return "matcha_cheesecake".equals(imageResName) || "matcha_mochi".equals(imageResName);
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private int dp(int dp) {
        return Math.round(dp * requireContext().getResources().getDisplayMetrics().density);
    }

    private String displayBranch(String branchName) {
        if (branchName == null || branchName.trim().isEmpty()) return "Chi Matcha Central Park";
        if (branchName.startsWith("Chi Matcha")) return branchName;
        if (branchName.contains("Central Park")) return "Chi Matcha Central Park";
        if (branchName.contains("Grand Indonesia")) return "Chi Matcha Grand Indonesia";
        if (branchName.contains("Senayan")) return "Chi Matcha Senayan";
        return "Chi Matcha " + branchName;
    }

    private void renderTimeline(View view, int currentStep, long createdAt, String status) {
        int[] dots  = {R.id.dot1, R.id.dot2, R.id.dot3, R.id.dot4};
        int[] conns = {R.id.conn1, R.id.conn2, R.id.conn3};
        int[] labels  = {R.id.lbl1, R.id.lbl2, R.id.lbl3, R.id.lbl4};
        int[] times = {R.id.time1, R.id.time2, R.id.time3, R.id.time4};
        String[] stepNames = {"Order Received", "Preparing Matcha", "Ready for Pickup", "Picked Up"};
        long stepInterval = 5 * 60 * 1000L;

        int completedSteps = "Completed".equals(status) ? 4 :
                             "Cancelled".equals(status) ? 0 : currentStep;

        SimpleDateFormat fmt = new SimpleDateFormat("HH:mm", Locale.getDefault());

        for (int i = 0; i < 4; i++) {
            View dot = view.findViewById(dots[i]);
            TextView label = view.findViewById(labels[i]);
            TextView time = view.findViewById(times[i]);
            if (dot == null) continue;

            label.setText(stepNames[i]);

            boolean done = i < completedSteps;
            if (done) {
                dot.setBackgroundResource(R.drawable.timeline_dot_done);
                label.setTextColor(requireContext().getColor(R.color.matcha_green));
                time.setText(fmt.format(new Date(createdAt + (long) i * stepInterval)));
                time.setTextColor(requireContext().getColor(R.color.matcha_green));
            } else {
                dot.setBackgroundResource(R.drawable.timeline_dot_pending);
                label.setTextColor(requireContext().getColor(R.color.text_muted));
                time.setText("");
                time.setTextColor(requireContext().getColor(R.color.text_muted));
            }

            if (i < 3) {
                View conn = view.findViewById(conns[i]);
                if (conn != null) {
                    conn.setBackgroundColor(requireContext().getColor(
                        i + 1 < completedSteps ? R.color.matcha_green : R.color.beige));
                }
            }
        }
    }
}
