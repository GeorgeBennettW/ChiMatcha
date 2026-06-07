package com.chimatcha.app;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private NavController navController;
    private BottomNavigationView bottomNav;

    private static final List<Integer> HIDE_NAV_DESTINATIONS = Arrays.asList(
        R.id.welcomeFragment,
        R.id.loginFragment,
        R.id.signupFragment,
        R.id.detailFragment,
        R.id.successFragment,
        R.id.trackFragment,
        R.id.branchFragment
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NavHostFragment navHost = (NavHostFragment)
            getSupportFragmentManager().findFragmentById(R.id.nav_host);
        navController = navHost.getNavController();
        bottomNav = findViewById(R.id.bottom_nav);

        NavigationUI.setupWithNavController(bottomNav, navController);

        navController.addOnDestinationChangedListener((ctrl, dest, args) -> {
            if (HIDE_NAV_DESTINATIONS.contains(dest.getId())) {
                bottomNav.setVisibility(View.GONE);
            } else {
                bottomNav.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        return navController.navigateUp() || super.onSupportNavigateUp();
    }
}
