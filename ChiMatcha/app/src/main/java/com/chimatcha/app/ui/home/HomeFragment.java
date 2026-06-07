package com.chimatcha.app.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.chimatcha.app.R;
import com.chimatcha.app.data.entity.Product;
import com.chimatcha.app.ui.adapter.ProductAdapter;
import com.chimatcha.app.util.SessionManager;
import com.chimatcha.app.viewmodel.BranchViewModel;
import com.chimatcha.app.viewmodel.ProductViewModel;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class HomeFragment extends Fragment {
    private ProductViewModel productVM;
    private BranchViewModel branchVM;
    private ProductAdapter adapter;
    private int sakuraProductId = -1; // cached on first load

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        productVM = new ViewModelProvider(this).get(ProductViewModel.class);
        branchVM  = new ViewModelProvider(this).get(BranchViewModel.class);
        SessionManager session = new SessionManager(requireContext());

        // Greeting
        TextView tvGreeting = view.findViewById(R.id.tv_greeting);
        String name = session.getUserName();
        tvGreeting.setText("Welcome back, " + (name.isEmpty() ? "Guest" : name) + " ☕");

        // Branch name
        TextView tvBranch = view.findViewById(R.id.tv_branch_name);
        branchVM.fetchById(session.getSelectedBranchId(), branch -> {
            if (branch != null) tvBranch.setText(branch.name);
        });

        // RecyclerView — 2-column grid, first 4 products
        RecyclerView rv = view.findViewById(R.id.rv_products);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        adapter = new ProductAdapter(product -> navigateToDetail(product.id));
        rv.setAdapter(adapter);

        android.widget.ProgressBar progressHome = view.findViewById(R.id.progress_home);

        // Observe products once — cache sakura ID and submit daily-shuffled top 4
        productVM.getAll().observe(getViewLifecycleOwner(), products -> {
            List<Product> shuffled = new ArrayList<>(products);
            // Seed with today's date so the set rotates each day but stays stable within a day
            Calendar cal = Calendar.getInstance();
            long daySeed = cal.get(Calendar.YEAR) * 10000L
                + cal.get(Calendar.MONTH) * 100L
                + cal.get(Calendar.DAY_OF_MONTH);
            Collections.shuffle(shuffled, new Random(daySeed));
            List<Product> first4 = shuffled.subList(0, Math.min(4, shuffled.size()));
            adapter.submitList(new ArrayList<>(first4));

            // Hide spinner and reveal list once data arrives
            if (progressHome != null) progressHome.setVisibility(View.GONE);
            rv.setVisibility(View.VISIBLE);

            // Cache sakura product ID for banner click — no re-observe on click
            for (Product p : products) {
                if (p.imageResName.equals("sakura_matcha_latte")) {
                    sakuraProductId = p.id;
                    break;
                }
            }
        });

        // "See All" → menu tab
        view.findViewById(R.id.tv_see_all).setOnClickListener(v ->
            Navigation.findNavController(v).navigate(R.id.menuFragment));

        // Banner click → sakura detail (uses cached ID, no extra observer)
        view.findViewById(R.id.card_banner).setOnClickListener(v -> {
            if (sakuraProductId > 0) navigateToDetail(sakuraProductId);
        });
        view.findViewById(R.id.btn_banner_order_now).setOnClickListener(v -> {
            if (sakuraProductId > 0) navigateToDetail(sakuraProductId);
        });

        // Location row → branch selector
        view.findViewById(R.id.layout_location).setOnClickListener(v ->
            Navigation.findNavController(v).navigate(R.id.action_home_to_branch));

        // Bell
        view.findViewById(R.id.iv_notification).setOnClickListener(v ->
            android.widget.Toast.makeText(requireContext(),
                "No new notifications", android.widget.Toast.LENGTH_SHORT).show());
    }

    private void navigateToDetail(int productId) {
        Bundle args = new Bundle();
        args.putInt("productId", productId);
        args.putInt("returnDestinationId", R.id.homeFragment);
        try {
            NavController navController = NavHostFragment.findNavController(this);
            if (navController.getCurrentDestination() != null
                    && navController.getCurrentDestination().getId() == R.id.detailFragment) {
                return;
            }
            navController.navigate(R.id.action_global_detail, args);
        } catch (Exception e) {
            // Ignore duplicate navigation calls
        }
    }
}
