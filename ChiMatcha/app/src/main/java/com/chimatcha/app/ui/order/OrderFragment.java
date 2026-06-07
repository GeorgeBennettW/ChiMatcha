package com.chimatcha.app.ui.order;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.chimatcha.app.R;
import com.chimatcha.app.data.entity.CartItem;
import com.chimatcha.app.data.entity.Order;
import com.chimatcha.app.ui.adapter.OrderAdapter;
import com.chimatcha.app.viewmodel.CartViewModel;
import com.chimatcha.app.viewmodel.OrderViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class OrderFragment extends Fragment {
    private OrderViewModel orderVM;
    private CartViewModel cartVM;
    private OrderAdapter adapter;
    private LiveData<List<Order>> observedOrders;
    private String currentStatus = "Preparing";
    private int currentCartCount = 0;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        orderVM = new ViewModelProvider(this).get(OrderViewModel.class);
        cartVM = new ViewModelProvider(this).get(CartViewModel.class);

        RecyclerView rv = view.findViewById(R.id.rv_orders);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new OrderAdapter(order -> {
            Bundle args = new Bundle();
            args.putInt("orderId", order.id);
            try {
                Navigation.findNavController(view).navigate(R.id.action_order_to_track, args);
            } catch (Exception ignored) {}
        }, order -> reorder(view, order));
        rv.setAdapter(adapter);

        // Track current cart count so reorder can warn before replacing
        cartVM.getCount().observe(getViewLifecycleOwner(), count ->
            currentCartCount = count != null ? count : 0);

        loadOrders(view);
        updateTabs(view, 0);

        view.findViewById(R.id.btn_tab_active).setOnClickListener(v -> {
            currentStatus = "Preparing"; loadOrders(view); updateTabs(view, 0);
        });
        view.findViewById(R.id.btn_tab_completed).setOnClickListener(v -> {
            currentStatus = "Completed"; loadOrders(view); updateTabs(view, 1);
        });
        view.findViewById(R.id.btn_tab_cancelled).setOnClickListener(v -> {
            currentStatus = "Cancelled"; loadOrders(view); updateTabs(view, 2);
        });
    }

    private void loadOrders(View view) {
        if (observedOrders != null) {
            observedOrders.removeObservers(getViewLifecycleOwner());
        }
        View progress = view.findViewById(R.id.progress_orders);
        if (progress != null) progress.setVisibility(View.VISIBLE);
        view.findViewById(R.id.rv_orders).setVisibility(View.GONE);
        view.findViewById(R.id.layout_empty).setVisibility(View.GONE);

        observedOrders = orderVM.getByStatus(currentStatus);
        observedOrders.observe(getViewLifecycleOwner(), orders -> {
            if (progress != null) progress.setVisibility(View.GONE);
            adapter.submitList(orders);
            boolean empty = orders.isEmpty();
            view.findViewById(R.id.rv_orders).setVisibility(empty ? View.GONE : View.VISIBLE);
            view.findViewById(R.id.layout_empty).setVisibility(empty ? View.VISIBLE : View.GONE);

            TextView title = view.findViewById(R.id.tv_empty_title);
            TextView message = view.findViewById(R.id.tv_empty_message);
            if ("Cancelled".equals(currentStatus)) {
                title.setText("No cancelled orders");
                message.setVisibility(View.GONE);
            } else {
                title.setText("No orders yet");
                message.setText("Your orders will appear here");
                message.setVisibility(View.VISIBLE);
            }
        });
    }

    private void updateTabs(View view, int active) {
        int[] ids = {R.id.btn_tab_active, R.id.btn_tab_completed, R.id.btn_tab_cancelled};
        for (int i = 0; i < ids.length; i++) view.findViewById(ids[i]).setSelected(i == active);
    }

    private void reorder(View view, Order order) {
        List<CartItem> items = cartItemsFromOrder(order);
        if (currentCartCount > 0) {
            new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Replace your bag?")
                .setMessage("You have " + currentCartCount + " item" + (currentCartCount == 1 ? "" : "s") +
                    " in your bag. Reordering will replace everything with this order.")
                .setPositiveButton("Replace Bag", (dialog, which) -> {
                    cartVM.replaceAll(items, () ->
                        Navigation.findNavController(view).navigate(R.id.bagFragment));
                })
                .setNegativeButton("Cancel", null)
                .show();
        } else {
            cartVM.replaceAll(items, () ->
                Navigation.findNavController(view).navigate(R.id.bagFragment));
        }
    }

    private List<CartItem> cartItemsFromOrder(Order order) {
        List<CartItem> items = parseItemsDetail(order.itemsDetailJson);
        if (!items.isEmpty()) return items;

        CartItem fallback = new CartItem();
        fallback.productId = productIdFromImage(order.primaryProductImageResName);
        fallback.productName = hasText(order.primaryProductName)
            ? order.primaryProductName
            : "Sakura Matcha Latte";
        fallback.productImageResName = hasText(order.primaryProductImageResName)
            ? order.primaryProductImageResName
            : "sakura_matcha_latte";
        fallback.qty = Math.max(order.itemCount, 1);
        String[] parts = hasText(order.primaryItemCustomization)
            ? order.primaryItemCustomization.split(" - ")
            : new String[0];
        fallback.size = parts.length > 0 ? parts[0] : "Regular";
        fallback.iceLevel = parts.length > 1 ? parts[1] : "Normal Ice";
        fallback.sugarLevel = parts.length > 2 ? parts[2] : "75%";
        fallback.milkOption = parts.length > 3 ? parts[3] : "Fresh Milk";
        fallback.addonsCsv = "";
        fallback.specialRequest = "";
        fallback.priceTotalIdr = order.primaryItemPriceIdr > 0
            ? order.primaryItemPriceIdr
            : order.subtotalIdr;
        fallback.addedAt = System.currentTimeMillis();
        items.add(fallback);
        return items;
    }

    private List<CartItem> parseItemsDetail(String json) {
        List<CartItem> items = new ArrayList<>();
        if (!hasText(json)) return items;
        try {
            JSONArray array = new JSONArray(json);
            long now = System.currentTimeMillis();
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                CartItem item = new CartItem();
                item.productId = obj.optInt("productId", 0);
                item.productName = obj.optString("productName");
                item.productImageResName = obj.optString("productImageResName");
                item.qty = Math.max(obj.optInt("qty", 1), 1);
                item.size = obj.optString("size", "Regular");
                item.iceLevel = obj.optString("iceLevel", "Normal Ice");
                item.sugarLevel = obj.optString("sugarLevel", "75%");
                item.milkOption = obj.optString("milkOption", "Fresh Milk");
                item.addonsCsv = obj.optString("addonsCsv", "");
                item.specialRequest = obj.optString("specialRequest", "");
                item.priceTotalIdr = obj.optInt("priceTotalIdr", 0);
                item.addedAt = now + i;
                items.add(item);
            }
        } catch (Exception ignored) {}
        return items;
    }

    private int productIdFromImage(String image) {
        if ("signature_matcha_latte".equals(image)) return 1;
        if ("strawberry_matcha_latte".equals(image)) return 2;
        if ("sakura_matcha_latte".equals(image)) return 3;
        if ("ice_pure_matcha".equals(image)) return 4;
        if ("matcha_frappe".equals(image)) return 5;
        if ("hojicha_latte".equals(image)) return 6;
        if ("matcha_cheesecake".equals(image)) return 7;
        if ("matcha_mochi".equals(image)) return 8;
        return 0;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
