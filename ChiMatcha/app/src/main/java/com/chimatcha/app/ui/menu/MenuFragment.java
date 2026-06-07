package com.chimatcha.app.ui.menu;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.chimatcha.app.R;
import com.chimatcha.app.ui.adapter.ProductAdapter;
import com.chimatcha.app.viewmodel.ProductViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

public class MenuFragment extends Fragment {
    private ProductViewModel productVM;
    private ProductAdapter adapter;
    private String selectedCategory = "All";
    private RecyclerView rvProducts;
    private android.widget.ProgressBar progressMenu;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        productVM = new ViewModelProvider(this).get(ProductViewModel.class);

        rvProducts = view.findViewById(R.id.rv_products);
        progressMenu = view.findViewById(R.id.progress_menu);
        rvProducts.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        adapter = new ProductAdapter(product -> navigateToDetail(product.id));
        rvProducts.setAdapter(adapter);

        loadProducts();

        // Category chips
        ChipGroup chipGroup = view.findViewById(R.id.chip_group_cats);
        String[] cats = {"All", "Signature", "Latte", "Frappe", "Pure Tea", "Dessert", "Seasonal"};
        for (String cat : cats) {
            Chip chip = new Chip(requireContext());
            chip.setText(cat);
            chip.setCheckable(true);
            chip.setChecked(cat.equals("All"));
            chip.setChipBackgroundColorResource(R.color.selector_chip_bg);
            chip.setTextColor(getResources().getColorStateList(R.color.selector_chip_text, null));
            chipGroup.addView(chip);
        }
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            Chip c = group.findViewById(id);
            if (c != null) {
                selectedCategory = c.getText().toString();
                loadProducts();
            }
        });

        // Search
        EditText etSearch = view.findViewById(R.id.et_search);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int cnt, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int cnt) {
                String query = s.toString().trim();
                if (query.isEmpty()) loadProducts();
                else productVM.search(query).observe(getViewLifecycleOwner(),
                        products -> adapter.submitList(products));
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadProducts() {
        if (progressMenu != null) progressMenu.setVisibility(View.VISIBLE);
        if (rvProducts != null) rvProducts.setVisibility(View.GONE);
        if (selectedCategory.equals("All")) {
            productVM.getAll().observe(getViewLifecycleOwner(), products -> {
                adapter.submitList(products);
                revealMenuList();
            });
        } else {
            productVM.getByCategory(selectedCategory).observe(getViewLifecycleOwner(), products -> {
                adapter.submitList(products);
                revealMenuList();
            });
        }
    }

    private void revealMenuList() {
        if (progressMenu != null) progressMenu.setVisibility(View.GONE);
        if (rvProducts != null) rvProducts.setVisibility(View.VISIBLE);
    }

    private void navigateToDetail(int productId) {
        Bundle args = new Bundle();
        args.putInt("productId", productId);
        args.putInt("returnDestinationId", R.id.menuFragment);
        try {
            NavController navController = NavHostFragment.findNavController(this);
            if (navController.getCurrentDestination() != null
                    && navController.getCurrentDestination().getId() == R.id.detailFragment) {
                return;
            }
            navController.navigate(R.id.action_global_detail, args);
        } catch (Exception ignored) {}
    }
}
