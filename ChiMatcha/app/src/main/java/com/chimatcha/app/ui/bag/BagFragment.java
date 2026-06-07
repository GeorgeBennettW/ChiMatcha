package com.chimatcha.app.ui.bag;

import android.app.Dialog;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.NumberPicker;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.chimatcha.app.R;
import com.chimatcha.app.data.entity.CartItem;
import com.chimatcha.app.data.entity.Order;
import com.chimatcha.app.ui.adapter.CartItemAdapter;
import com.chimatcha.app.util.Constants;
import com.chimatcha.app.util.PriceFormatter;
import com.chimatcha.app.util.SessionManager;
import com.chimatcha.app.viewmodel.BranchViewModel;
import com.chimatcha.app.viewmodel.CartViewModel;
import com.chimatcha.app.viewmodel.OrderViewModel;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class BagFragment extends Fragment {
    private CartViewModel cartVM;
    private OrderViewModel orderVM;
    private BranchViewModel branchVM;
    private CartItemAdapter adapter;
    private boolean promoApplied = false;
    private String selectedPayment = "E-Wallet";
    private String selectedPickupType = "ASAP";
    private long selectedScheduleTimeMillis = 0;
    private int currentSubtotal = 0;
    private List<CartItem> currentCartItems = new ArrayList<>();

    // Views toggled between empty and filled states
    private View layoutEmpty;
    private View scrollContent;
    private View layoutPlaceOrder;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bag, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        cartVM = new ViewModelProvider(this).get(CartViewModel.class);
        orderVM = new ViewModelProvider(this).get(OrderViewModel.class);
        branchVM = new ViewModelProvider(this).get(BranchViewModel.class);
        SessionManager session = new SessionManager(requireContext());

        layoutEmpty    = view.findViewById(R.id.layout_empty_bag);
        scrollContent  = view.findViewById(R.id.scroll_bag_content);
        layoutPlaceOrder = view.findViewById(R.id.layout_place_order);

        // Cart RecyclerView
        RecyclerView rv = view.findViewById(R.id.rv_cart);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CartItemAdapter(
            item -> {
                int unitPrice = item.priceTotalIdr / Math.max(item.qty, 1);
                int newQty = item.qty + 1;
                cartVM.updateQtyAndPrice(item.id, newQty, unitPrice * newQty);
            },
            item -> {
                if (item.qty > 1) {
                    int unitPrice = item.priceTotalIdr / item.qty;
                    int newQty = item.qty - 1;
                    cartVM.updateQtyAndPrice(item.id, newQty, unitPrice * newQty);
                }
            },
            item -> cartVM.delete(item),
            item -> {
                Bundle args = new Bundle();
                args.putInt("productId", item.productId);
                args.putInt("cartItemId", item.id);
                try {
                    Navigation.findNavController(view).navigate(R.id.action_bag_to_detail, args);
                } catch (Exception ignored) {}
            }
        );
        rv.setAdapter(adapter);

        cartVM.getCart().observe(getViewLifecycleOwner(), items -> {
            currentCartItems = items != null ? new ArrayList<>(items) : new ArrayList<>();
            adapter.submitList(items);
            boolean empty = items == null || items.isEmpty();
            layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            scrollContent.setVisibility(empty ? View.GONE : View.VISIBLE);
            layoutPlaceOrder.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        // Branch info
        TextView tvBranch = view.findViewById(R.id.tv_pickup_branch_name);
        TextView tvAddr   = view.findViewById(R.id.tv_pickup_branch_addr);
        branchVM.fetchById(session.getSelectedBranchId(), branch -> {
            if (branch != null) {
                tvBranch.setText(branch.name);
                tvAddr.setText(branch.address);
            }
        });
        view.findViewById(R.id.layout_pickup_branch).setOnClickListener(v ->
            Navigation.findNavController(v).navigate(R.id.action_bag_to_branch));

        // Pickup toggle
        view.findViewById(R.id.btn_pickup_asap).setOnClickListener(v -> {
            selectedPickupType = "ASAP";
            selectedScheduleTimeMillis = 0;
            updatePickupButtons(view);
        });
        view.findViewById(R.id.btn_pickup_schedule).setOnClickListener(v -> {
            selectedPickupType = "Schedule";
            updatePickupButtons(view);
            showTimePicker(view);
        });
        view.findViewById(R.id.layout_scheduled_time).setOnClickListener(v -> showTimePicker(view));
        view.findViewById(R.id.btn_pickup_asap).setBackgroundTintList(null);
        view.findViewById(R.id.btn_pickup_schedule).setBackgroundTintList(null);
        updatePickupButtons(view);

        // Promo
        EditText etPromo = view.findViewById(R.id.et_promo);
        view.findViewById(R.id.btn_apply_promo).setOnClickListener(v -> {
            String code = etPromo.getText().toString().trim().toUpperCase();
            if (Constants.PROMO_CODE.equals(code)) {
                promoApplied = true;
                Toast.makeText(requireContext(), "✓ 10% discount applied!", Toast.LENGTH_SHORT).show();
            } else {
                promoApplied = false;
                Toast.makeText(requireContext(), "Invalid promo code", Toast.LENGTH_SHORT).show();
            }
            refreshSummary(view);
        });

        // Payment rows
        setupPaymentRow(view, R.id.layout_pay_wallet, "E-Wallet");
        setupPaymentRow(view, R.id.layout_pay_cash, "Cash");
        setupPaymentRow(view, R.id.layout_pay_card, "Card");

        // Observe subtotal
        cartVM.getSubtotal().observe(getViewLifecycleOwner(), sub -> {
            currentSubtotal = sub != null ? sub : 0;
            refreshSummary(view);
        });

        view.findViewById(R.id.btn_place_order).setOnClickListener(v -> placeOrder(view, session));
    }

    private void setupPaymentRow(View root, int layoutId, String method) {
        View row = root.findViewById(layoutId);
        if (row == null) return;
        row.setOnClickListener(v -> {
            selectedPayment = method;
            updatePaymentRows(root);
        });
        updatePaymentRows(root);
    }

    private void updatePickupButtons(View root) {
        boolean isAsap = "ASAP".equals(selectedPickupType);
        View asap = root.findViewById(R.id.btn_pickup_asap);
        View schedule = root.findViewById(R.id.btn_pickup_schedule);
        asap.setSelected(isAsap);
        schedule.setSelected(!isAsap);
        // ASAP hint
        android.widget.TextView asapHint = root.findViewById(R.id.tv_asap_hint);
        if (asapHint != null) asapHint.setVisibility(isAsap ? View.VISIBLE : View.GONE);
        // Schedule time row
        View scheduleRow = root.findViewById(R.id.layout_scheduled_time);
        if (scheduleRow != null) scheduleRow.setVisibility(isAsap ? View.GONE : View.VISIBLE);
        // Keep summary up to date
        refreshSummary(root);
    }

    private void showTimePicker(View root) {
        // Hours 08–22, minutes 00 / 15 / 30 / 45
        final int MIN_HOUR = 8;
        final int MAX_HOUR = 22;
        int hourCount = MAX_HOUR - MIN_HOUR + 1;

        String[] hourLabels = new String[hourCount];
        for (int i = 0; i < hourCount; i++) {
            hourLabels[i] = String.format(Locale.getDefault(), "%02d", MIN_HOUR + i);
        }
        String[] minuteLabels = {"00", "15", "30", "45"};

        // Earliest valid time: now + 30 min, rounded to the nearest 15-min mark
        Calendar earliest = Calendar.getInstance();
        earliest.add(Calendar.MINUTE, 30);
        int rem = earliest.get(Calendar.MINUTE) % 15;
        if (rem <= 7) {
            earliest.add(Calendar.MINUTE, -rem);       // round down
        } else {
            earliest.add(Calendar.MINUTE, 15 - rem);   // round up
        }
        earliest.set(Calendar.SECOND, 0);
        earliest.set(Calendar.MILLISECOND, 0);

        int initHour   = Math.max(Math.min(earliest.get(Calendar.HOUR_OF_DAY), MAX_HOUR), MIN_HOUR);
        int initMinIdx = earliest.get(Calendar.MINUTE) / 15;

        // Restore a previously chosen time
        if (selectedScheduleTimeMillis > 0) {
            Calendar prev = Calendar.getInstance();
            prev.setTimeInMillis(selectedScheduleTimeMillis);
            int ph = prev.get(Calendar.HOUR_OF_DAY);
            if (ph >= MIN_HOUR && ph <= MAX_HOUR) {
                initHour   = ph;
                initMinIdx = prev.get(Calendar.MINUTE) / 15;
            }
        }

        // Inflate custom dialog
        View dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_time_picker, null);

        NumberPicker npHour   = dialogView.findViewById(R.id.np_hour);
        NumberPicker npMinute = dialogView.findViewById(R.id.np_minute);

        npHour.setMinValue(0);
        npHour.setMaxValue(hourCount - 1);
        npHour.setDisplayedValues(hourLabels);
        npHour.setValue(initHour - MIN_HOUR);
        npHour.setWrapSelectorWheel(false);

        npMinute.setMinValue(0);
        npMinute.setMaxValue(3);
        npMinute.setDisplayedValues(minuteLabels);
        npMinute.setValue(initMinIdx);
        npMinute.setWrapSelectorWheel(false);

        // Apply app styling to both pickers
        styleNumberPicker(npHour);
        styleNumberPicker(npMinute);

        // Build and show the dialog
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(dialogView);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        dialogView.findViewById(R.id.btn_confirm_time).setOnClickListener(v -> {
            int selectedHour = MIN_HOUR + npHour.getValue();
            int selectedMin  = npMinute.getValue() * 15;

            Calendar result = Calendar.getInstance();
            result.set(Calendar.HOUR_OF_DAY, selectedHour);
            result.set(Calendar.MINUTE, selectedMin);
            result.set(Calendar.SECOND, 0);
            result.set(Calendar.MILLISECOND, 0);

            // Must be at least 30 min from now
            long minAllowed = System.currentTimeMillis() + 28 * 60 * 1000L;
            if (result.getTimeInMillis() < minAllowed) {
                Toast.makeText(requireContext(),
                    "Please choose a time at least 30 min from now",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            selectedScheduleTimeMillis = result.getTimeInMillis();
            TextView tvTime = root.findViewById(R.id.tv_scheduled_time);
            if (tvTime != null) {
                tvTime.setText(String.format(Locale.getDefault(),
                    "Pickup at %02d:%02d", selectedHour, selectedMin));
            }
            refreshSummary(root);
            dialog.dismiss();
        });

        dialogView.findViewById(R.id.btn_cancel_time).setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        // Post-layout: re-apply text colour after children are drawn
        npHour.post(() -> styleNumberPicker(npHour));
        npMinute.post(() -> styleNumberPicker(npMinute));
    }

    /** Colours the NumberPicker text and divider to match the app palette. */
    private void styleNumberPicker(NumberPicker np) {
        int green = requireContext().getColor(R.color.dark_green);
        int gold  = requireContext().getColor(R.color.gold);
        try {
            // Scrolling wheel text
            java.lang.reflect.Field wheelField =
                NumberPicker.class.getDeclaredField("mSelectorWheelPaint");
            wheelField.setAccessible(true);
            Paint wheelPaint = (Paint) wheelField.get(np);
            if (wheelPaint != null) wheelPaint.setColor(green);
            // Selection divider lines → gold
            java.lang.reflect.Field dividerField =
                NumberPicker.class.getDeclaredField("mSelectionDivider");
            dividerField.setAccessible(true);
            dividerField.set(np, new ColorDrawable(gold));
        } catch (Exception ignored) {}
        // EditText inside NumberPicker (selected value)
        for (int i = 0; i < np.getChildCount(); i++) {
            View child = np.getChildAt(i);
            if (child instanceof EditText) {
                EditText et = (EditText) child;
                et.setTextColor(green);
                et.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 26f);
            }
        }
        np.invalidate();
    }

    private void updatePaymentRows(View root) {
        setPaymentSelected(root, R.id.layout_pay_wallet, R.id.radio_pay_wallet, "E-Wallet");
        setPaymentSelected(root, R.id.layout_pay_cash, R.id.radio_pay_cash, "Cash");
        setPaymentSelected(root, R.id.layout_pay_card, R.id.radio_pay_card, "Card");
    }

    private void setPaymentSelected(View root, int rowId, int radioId, String method) {
        boolean selected = method.equals(selectedPayment);
        View row = root.findViewById(rowId);
        RadioButton radio = root.findViewById(radioId);
        if (row != null) row.setBackgroundResource(selected
            ? R.drawable.bg_payment_selected
            : R.drawable.bg_payment_unselected);
        if (radio != null) radio.setChecked(selected);
    }

    private void refreshSummary(View view) {
        int discount = promoApplied ? (int)(currentSubtotal * Constants.PROMO_DISCOUNT) : 0;
        int afterDiscount = currentSubtotal - discount;
        int tax = (int)(afterDiscount * Constants.TAX_RATE);
        int total = afterDiscount + tax;
        android.widget.TextView tvSubtotal = view.findViewById(R.id.tv_subtotal);
        android.widget.TextView tvDiscount = view.findViewById(R.id.tv_discount);
        android.widget.TextView tvTax      = view.findViewById(R.id.tv_tax);
        android.widget.TextView tvTotal    = view.findViewById(R.id.tv_total);
        android.widget.TextView tvPickup   = view.findViewById(R.id.tv_pickup_summary);
        android.widget.TextView btnPlace   = view.findViewById(R.id.btn_place_order);
        if (tvSubtotal != null) tvSubtotal.setText(PriceFormatter.format(currentSubtotal));
        if (tvDiscount != null) tvDiscount.setText("-" + PriceFormatter.format(discount));
        if (tvTax      != null) tvTax.setText(PriceFormatter.format(tax));
        if (tvTotal    != null) tvTotal.setText(PriceFormatter.format(total));
        if (btnPlace   != null) btnPlace.setText("Place Order - " + PriceFormatter.format(total));
        if (tvPickup   != null) {
            if ("Schedule".equals(selectedPickupType) && selectedScheduleTimeMillis > 0) {
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.setTimeInMillis(selectedScheduleTimeMillis);
                tvPickup.setText(String.format(java.util.Locale.getDefault(),
                    "Scheduled %02d:%02d", cal.get(java.util.Calendar.HOUR_OF_DAY),
                    cal.get(java.util.Calendar.MINUTE)));
            } else if ("Schedule".equals(selectedPickupType)) {
                tvPickup.setText("Scheduled (time not set)");
            } else {
                tvPickup.setText("ASAP · ~15 min");
            }
        }
    }

    private void placeOrder(View view, SessionManager session) {
        if (currentSubtotal == 0) {
            Toast.makeText(requireContext(), "Your bag is empty", Toast.LENGTH_SHORT).show();
            return;
        }
        if ("Schedule".equals(selectedPickupType) && selectedScheduleTimeMillis == 0) {
            Toast.makeText(requireContext(), "Please choose a pickup time", Toast.LENGTH_SHORT).show();
            showTimePicker(view);
            return;
        }
        int discount = promoApplied ? (int)(currentSubtotal * Constants.PROMO_DISCOUNT) : 0;
        int afterDiscount = currentSubtotal - discount;
        int tax = (int)(afterDiscount * Constants.TAX_RATE);
        int total = afterDiscount + tax;

        Order order = new Order();
        order.orderNumber = "CHI-" + (1000 + (int)(Math.random() * 8999));
        order.branchId = session.getSelectedBranchId();
        order.status = "Preparing";
        order.currentStep = 1;
        order.pickupType = selectedPickupType;
        if ("Schedule".equals(selectedPickupType) && selectedScheduleTimeMillis > 0) {
            order.pickupTimeMillis = selectedScheduleTimeMillis;
        } else {
            order.pickupTimeMillis = System.currentTimeMillis() + (15 * 60 * 1000L);
        }
        order.paymentMethod = selectedPayment;
        order.subtotalIdr = currentSubtotal;
        order.discountIdr = discount;
        order.taxIdr = tax;
        order.totalIdr = total;
        order.itemsJson = buildImageCsv(currentCartItems);
        order.itemsDetailJson = buildItemsDetailJson(currentCartItems);
        bindPrimaryOrderDetails(order, currentCartItems);
        order.createdAt = System.currentTimeMillis();

        branchVM.fetchById(session.getSelectedBranchId(), branch -> {
            order.branchName = branch != null ? branch.name : "Branch";
            orderVM.insert(order, insertedId -> {
                cartVM.clearAll();
                Bundle args = new Bundle();
                args.putInt("orderId", (int)(long) insertedId);
                Navigation.findNavController(view).navigate(R.id.action_bag_to_success, args);
            });
        });
    }

    private String buildImageCsv(List<CartItem> items) {
        StringBuilder sb = new StringBuilder();
        for (CartItem item : items) {
            if (item.productImageResName == null || item.productImageResName.trim().isEmpty()) continue;
            if (sb.length() > 0) sb.append(",");
            sb.append(item.productImageResName.trim());
        }
        return sb.toString();
    }

    private String buildItemsDetailJson(List<CartItem> items) {
        JSONArray array = new JSONArray();
        try {
            for (CartItem item : items) {
                JSONObject obj = new JSONObject();
                obj.put("productId", item.productId);
                obj.put("productName", item.productName);
                obj.put("productImageResName", item.productImageResName);
                obj.put("qty", item.qty);
                obj.put("size", item.size);
                obj.put("iceLevel", item.iceLevel);
                obj.put("sugarLevel", item.sugarLevel);
                obj.put("milkOption", item.milkOption);
                obj.put("addonsCsv", item.addonsCsv);
                obj.put("specialRequest", item.specialRequest);
                obj.put("priceTotalIdr", item.priceTotalIdr);
                array.put(obj);
            }
        } catch (Exception ignored) {}
        return array.toString();
    }

    private void bindPrimaryOrderDetails(Order order, List<CartItem> items) {
        if (items == null || items.isEmpty()) {
            order.primaryProductName = "Sakura Matcha Latte";
            order.primaryProductImageResName = "sakura_matcha_latte";
            order.primaryItemCustomization = "Regular - Normal Ice - 75% - Fresh Milk";
            order.primaryItemPriceIdr = order.totalIdr;
            order.itemCount = 1;
            order.etaText = "Ready in 12-15 mins";
            return;
        }

        CartItem first = items.get(0);
        order.primaryProductName = first.productName;
        order.primaryProductImageResName = first.productImageResName;
        order.primaryItemCustomization = buildCustomization(first);
        order.primaryItemPriceIdr = first.priceTotalIdr;
        order.itemCount = countItems(items);
        order.etaText = "Ready in 12-15 mins";
    }

    private int countItems(List<CartItem> items) {
        int count = 0;
        for (CartItem item : items) count += Math.max(item.qty, 1);
        return Math.max(count, items.size());
    }

    private boolean isDessertProduct(String imageResName) {
        return "matcha_cheesecake".equals(imageResName) || "matcha_mochi".equals(imageResName);
    }

    private String buildCustomization(CartItem item) {
        StringBuilder sb = new StringBuilder();
        boolean isDessert = isDessertProduct(item.productImageResName);
        appendPart(sb, item.size);
        if (!isDessert) {
            appendPart(sb, item.iceLevel);
            appendPart(sb, item.sugarLevel);
            appendPart(sb, item.milkOption);
            if (item.addonsCsv != null && !item.addonsCsv.trim().isEmpty()) {
                appendPart(sb, item.addonsCsv.replace(",", ", "));
            }
        }
        return sb.length() > 0 ? sb.toString() : (isDessert ? "Regular" : "Regular - Normal Ice - 75% - Fresh Milk");
    }

    private void appendPart(StringBuilder sb, String value) {
        if (value == null || value.trim().isEmpty()) return;
        if (sb.length() > 0) sb.append(" - ");
        sb.append(value.trim());
    }
}
