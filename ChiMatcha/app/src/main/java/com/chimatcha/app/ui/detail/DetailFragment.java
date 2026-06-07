package com.chimatcha.app.ui.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import com.chimatcha.app.R;
import com.chimatcha.app.data.entity.CartItem;
import com.chimatcha.app.data.entity.Product;
import com.chimatcha.app.util.Constants;
import com.chimatcha.app.util.PriceFormatter;
import com.chimatcha.app.viewmodel.CartViewModel;
import com.chimatcha.app.viewmodel.ProductViewModel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DetailFragment extends Fragment {
    private Product currentProduct;
    private CartViewModel cartVM;
    private int editingCartItemId = 0; // 0 = new item, >0 = editing existing

    private String selectedSize = Constants.DEFAULT_SIZE;
    private String selectedIce = Constants.DEFAULT_ICE;
    private String selectedSugar = Constants.DEFAULT_SUGAR;
    private String selectedMilk = Constants.DEFAULT_MILK;
    private final List<String> selectedAddons = new ArrayList<>();
    // Maps add-on name → its extra price
    private static final Map<String, Integer> ADDON_PRICES = new HashMap<>();
    static {
        ADDON_PRICES.put("Matcha Foam", Constants.ADDON_FOAM_PRICE);
        ADDON_PRICES.put("Boba",        Constants.ADDON_BOBA_PRICE);
        ADDON_PRICES.put("Pudding",     Constants.ADDON_PUDDING_PRICE);
        ADDON_PRICES.put("Red Bean",    Constants.ADDON_REDBEAN_PRICE);
    }
    private int qty = 1;
    private TextView tvBottomPrice, tvQty;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        cartVM = new ViewModelProvider(this).get(CartViewModel.class);
        ProductViewModel productVM = new ViewModelProvider(this).get(ProductViewModel.class);

        tvBottomPrice = view.findViewById(R.id.tv_bottom_price);
        tvQty = view.findViewById(R.id.tv_qty);

        int productId = DetailFragmentArgs.fromBundle(getArguments()).getProductId();
        Bundle args = getArguments();
        editingCartItemId = args != null ? args.getInt("cartItemId", 0) : 0;

        productVM.fetchById(productId, product -> {
            if (product == null) return;
            currentProduct = product;
            bindProduct(view, product);

            // If editing, load the existing cart item and pre-populate after binding
            if (editingCartItemId > 0) {
                cartVM.fetchById(editingCartItemId, existing -> {
                    if (existing != null) prepopulateFromCartItem(view, existing);
                });
            }
        });

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
            Navigation.findNavController(v).popBackStack());

        view.findViewById(R.id.btn_heart).setOnClickListener(v ->
            Toast.makeText(requireContext(), "Added to favorites", Toast.LENGTH_SHORT).show());

        view.findViewById(R.id.btn_share).setOnClickListener(v ->
            Toast.makeText(requireContext(), "Sharing...", Toast.LENGTH_SHORT).show());

        setupQtyButtons(view);
    }

    private void bindProduct(View view, Product product) {
        // Image
        ImageView iv = view.findViewById(R.id.iv_product_image);
        int resId = getResources().getIdentifier(product.imageResName, "drawable", requireContext().getPackageName());
        if (resId != 0) iv.setImageResource(resId);

        ((TextView) view.findViewById(R.id.tv_name)).setText(product.name);
        ((TextView) view.findViewById(R.id.tv_price)).setText(PriceFormatter.format(product.priceIdr));
        ((TextView) view.findViewById(R.id.tv_rating)).setText(String.valueOf(product.rating));
        ((TextView) view.findViewById(R.id.tv_reviews)).setText("(" + product.reviewCount + " reviews)");
        ((TextView) view.findViewById(R.id.tv_description)).setText(product.description);

        updateTotalPrice();

        boolean isDessert = "Dessert".equals(product.category);

        // Hide the entire "Customize Your Drink" card for Dessert items
        View cardCustomize = view.findViewById(R.id.card_customize);
        if (cardCustomize != null) {
            cardCustomize.setVisibility(isDessert ? View.GONE : View.VISIBLE);
        }

        if (!isDessert) {
            // Size
            setupOptionGroup(view, new int[]{R.id.btn_size_reg, R.id.btn_size_lg},
                new String[]{"Regular", "Large"}, s -> { selectedSize = s; updateTotalPrice(); });

            // Ice
            setupOptionGroup(view, new int[]{R.id.btn_ice1, R.id.btn_ice2, R.id.btn_ice3},
                new String[]{"Normal Ice", "Less Ice", "No Ice"}, s -> selectedIce = s);

            // Sugar
            setupOptionGroup(view, new int[]{R.id.btn_sug1, R.id.btn_sug2, R.id.btn_sug3, R.id.btn_sug4, R.id.btn_sug5},
                new String[]{"100%", "75%", "50%", "25%", "0%"}, s -> selectedSugar = s);

            // Milk
            setupOptionGroup(view, new int[]{R.id.btn_milk1, R.id.btn_milk2, R.id.btn_milk3},
                new String[]{"Fresh Milk", "Oat Milk", "Almond Milk"}, s -> selectedMilk = s);

            // Addons (with prices shown on separate price label)
            setupAddonButton(view.findViewById(R.id.btn_addon_foam),    "Matcha Foam",  Constants.ADDON_FOAM_PRICE,    view.findViewById(R.id.tv_addon_foam_price));
            setupAddonButton(view.findViewById(R.id.btn_addon_boba),    "Boba",         Constants.ADDON_BOBA_PRICE,    view.findViewById(R.id.tv_addon_boba_price));
            setupAddonButton(view.findViewById(R.id.btn_addon_pudding), "Pudding",      Constants.ADDON_PUDDING_PRICE, view.findViewById(R.id.tv_addon_pudding_price));
            setupAddonButton(view.findViewById(R.id.btn_addon_redbean), "Red Bean",     Constants.ADDON_REDBEAN_PRICE, view.findViewById(R.id.tv_addon_redbean_price));

            // Default selections
            setButtonSelected(view.findViewById(R.id.btn_size_reg), true);
            setButtonSelected(view.findViewById(R.id.btn_ice1), true);
            setButtonSelected(view.findViewById(R.id.btn_sug2), true);
            setButtonSelected(view.findViewById(R.id.btn_milk1), true);
        }

        View btnAdd = view.findViewById(R.id.btn_add_to_bag);
        View btnPlace = view.findViewById(R.id.btn_place_order);
        if (editingCartItemId > 0) {
            // Edit mode: single full-width "Update Item" button, no Place Order
            if (btnAdd instanceof android.widget.TextView) ((android.widget.TextView) btnAdd).setText("Update Item");
            if (btnPlace != null) btnPlace.setVisibility(View.GONE);
            if (btnAdd != null) {
                android.view.ViewGroup.LayoutParams lp = btnAdd.getLayoutParams();
                if (lp instanceof android.widget.LinearLayout.LayoutParams) {
                    ((android.widget.LinearLayout.LayoutParams) lp).weight = 1;
                    btnAdd.setLayoutParams(lp);
                }
            }
        }
        view.findViewById(R.id.btn_add_to_bag).setOnClickListener(v -> addToBag(view));
        if (btnPlace != null) btnPlace.setOnClickListener(v -> placeOrderDirect(view));
    }

    /** Called after bindProduct() to restore a previously-saved cart item's selections. */
    private void prepopulateFromCartItem(View view, com.chimatcha.app.data.entity.CartItem existing) {
        // Qty
        qty = Math.max(existing.qty, 1);
        if (tvQty != null) tvQty.setText(String.valueOf(qty));

        // Size
        selectedSize = existing.size != null ? existing.size : Constants.DEFAULT_SIZE;
        selectButton(view, R.id.btn_size_reg, "Regular".equals(selectedSize));
        selectButton(view, R.id.btn_size_lg,  "Large".equals(selectedSize));

        // Ice
        selectedIce = existing.iceLevel != null && !existing.iceLevel.isEmpty()
            ? existing.iceLevel : Constants.DEFAULT_ICE;
        selectButton(view, R.id.btn_ice1, "Normal Ice".equals(selectedIce));
        selectButton(view, R.id.btn_ice2, "Less Ice".equals(selectedIce));
        selectButton(view, R.id.btn_ice3, "No Ice".equals(selectedIce));

        // Sugar
        selectedSugar = existing.sugarLevel != null && !existing.sugarLevel.isEmpty()
            ? existing.sugarLevel : Constants.DEFAULT_SUGAR;
        selectButton(view, R.id.btn_sug1, "100%".equals(selectedSugar));
        selectButton(view, R.id.btn_sug2, "75%".equals(selectedSugar));
        selectButton(view, R.id.btn_sug3, "50%".equals(selectedSugar));
        selectButton(view, R.id.btn_sug4, "25%".equals(selectedSugar));
        selectButton(view, R.id.btn_sug5, "0%".equals(selectedSugar));

        // Milk
        selectedMilk = existing.milkOption != null && !existing.milkOption.isEmpty()
            ? existing.milkOption : Constants.DEFAULT_MILK;
        selectButton(view, R.id.btn_milk1, "Fresh Milk".equals(selectedMilk));
        selectButton(view, R.id.btn_milk2, "Oat Milk".equals(selectedMilk));
        selectButton(view, R.id.btn_milk3, "Almond Milk".equals(selectedMilk));

        // Add-ons
        selectedAddons.clear();
        if (existing.addonsCsv != null && !existing.addonsCsv.trim().isEmpty()) {
            for (String addon : existing.addonsCsv.split(",")) {
                String trimmed = addon.trim();
                if (!trimmed.isEmpty()) selectedAddons.add(trimmed);
            }
        }
        setViewSelected(view.findViewById(R.id.btn_addon_foam),    selectedAddons.contains("Matcha Foam"));
        setViewSelected(view.findViewById(R.id.btn_addon_boba),    selectedAddons.contains("Boba"));
        setViewSelected(view.findViewById(R.id.btn_addon_pudding), selectedAddons.contains("Pudding"));
        setViewSelected(view.findViewById(R.id.btn_addon_redbean), selectedAddons.contains("Red Bean"));

        // Special request
        android.widget.EditText et = view.findViewById(R.id.et_special_request);
        if (et != null && existing.specialRequest != null) et.setText(existing.specialRequest);

        updateTotalPrice();
    }

    private void selectButton(View root, int btnId, boolean selected) {
        android.widget.Button btn = root.findViewById(btnId);
        if (btn != null) setButtonSelected(btn, selected);
    }

    private void setupOptionGroup(View root, int[] btnIds, String[] values, java.util.function.Consumer<String> onSelect) {
        List<Button> buttons = new ArrayList<>();
        for (int id : btnIds) {
            Button button = root.findViewById(id);
            if (button != null) button.setBackgroundTintList(null);
            buttons.add(button);
        }

        for (int i = 0; i < buttons.size(); i++) {
            int idx = i;
            buttons.get(i).setOnClickListener(v -> {
                for (Button b : buttons) setButtonSelected(b, false);
                setButtonSelected(buttons.get(idx), true);
                onSelect.accept(values[idx]);
            });
        }
    }

    private void setupAddonButton(View container, String addonName, int addonPrice, TextView priceLabel) {
        if (container == null) return;
        if (priceLabel != null) priceLabel.setText("+" + PriceFormatter.format(addonPrice));
        container.setOnClickListener(v -> {
            if (selectedAddons.contains(addonName)) {
                selectedAddons.remove(addonName);
                container.setSelected(false);
            } else {
                selectedAddons.add(addonName);
                container.setSelected(true);
            }
            updateTotalPrice();
        });
    }

    private void setButtonSelected(Button btn, boolean selected) {
        if (btn == null) return;
        btn.setSelected(selected);
    }

    private void setViewSelected(View v, boolean selected) {
        if (v == null) return;
        v.setSelected(selected);
    }

    private void setupQtyButtons(View view) {
        view.findViewById(R.id.btn_qty_minus).setOnClickListener(v -> {
            if (qty > 1) { qty--; tvQty.setText(String.valueOf(qty)); updateTotalPrice(); }
        });
        view.findViewById(R.id.btn_qty_plus).setOnClickListener(v -> {
            qty++; tvQty.setText(String.valueOf(qty)); updateTotalPrice();
        });
    }

    private void updateTotalPrice() {
        if (currentProduct == null || tvBottomPrice == null) return;
        tvBottomPrice.setText(PriceFormatter.format(computeUnitPrice() * qty));
    }

    private int computeUnitPrice() {
        int price = currentProduct.priceIdr;
        if ("Large".equals(selectedSize)) price += Constants.LARGE_ADDON_PRICE;
        for (String addon : selectedAddons) {
            Integer addonPrice = ADDON_PRICES.get(addon);
            if (addonPrice != null) price += addonPrice;
        }
        return price;
    }

    private CartItem buildCartItem() {
        CartItem item = new CartItem();
        item.productId = currentProduct.id;
        item.productName = currentProduct.name;
        item.productImageResName = currentProduct.imageResName;
        item.qty = qty;
        item.size = selectedSize;
        boolean isDessert = "Dessert".equals(currentProduct.category);
        item.iceLevel = isDessert ? "" : selectedIce;
        item.sugarLevel = isDessert ? "" : selectedSugar;
        item.milkOption = isDessert ? "" : selectedMilk;
        item.addonsCsv = isDessert ? "" : String.join(",", selectedAddons);
        EditText et = requireView().findViewById(R.id.et_special_request);
        item.specialRequest = et != null && et.getText() != null ? et.getText().toString() : "";
        item.priceTotalIdr = computeUnitPrice() * qty;
        item.addedAt = System.currentTimeMillis();
        return item;
    }

    private void addToBag(View view) {
        if (currentProduct == null) return;
        CartItem item = buildCartItem();
        if (editingCartItemId > 0) {
            // Replace: delete the old item, then insert the updated one, then go back to bag
            cartVM.deleteById(editingCartItemId, () -> {
                cartVM.insert(item);
                Navigation.findNavController(view).navigateUp();
            });
        } else {
            cartVM.insert(item);
            NavController navController = Navigation.findNavController(view);
            int returnDestinationId = getReturnDestinationId(navController);
            String returnButtonLabel = returnDestinationId == R.id.menuFragment
                ? "Back to Menu"
                : "Back to Home";
            AddedToBagBottomSheet sheet = new AddedToBagBottomSheet(currentProduct,
                returnDestinationId, returnButtonLabel, v -> navController.navigate(R.id.bagFragment));
            sheet.show(getParentFragmentManager(), "AddedToBag");
        }
    }

    private int getReturnDestinationId(NavController navController) {
        Bundle args = getArguments();
        int explicitReturnDestinationId = args != null ? args.getInt("returnDestinationId", 0) : 0;
        if (explicitReturnDestinationId == R.id.homeFragment
                || explicitReturnDestinationId == R.id.menuFragment) {
            return explicitReturnDestinationId;
        }

        NavBackStackEntry previous = navController.getPreviousBackStackEntry();
        if (previous != null && previous.getDestination().getId() == R.id.menuFragment) {
            return R.id.menuFragment;
        }
        return R.id.homeFragment;
    }

    private void placeOrderDirect(View view) {
        if (currentProduct == null) return;
        if (editingCartItemId > 0) {
            cartVM.deleteById(editingCartItemId, () -> {
                cartVM.insert(buildCartItem());
                Navigation.findNavController(view).navigateUp();
            });
        } else {
            cartVM.insert(buildCartItem());
            Navigation.findNavController(view).navigate(R.id.bagFragment);
        }
    }
}
