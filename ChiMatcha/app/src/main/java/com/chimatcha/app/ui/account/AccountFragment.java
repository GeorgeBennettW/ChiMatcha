package com.chimatcha.app.ui.account;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.chimatcha.app.R;
import com.chimatcha.app.util.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class AccountFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_account, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SessionManager session = new SessionManager(requireContext());

        TextView tvName = view.findViewById(R.id.tv_user_name);
        TextView tvEmail = view.findViewById(R.id.tv_user_email);
        View tvMemberBadge = view.findViewById(R.id.tv_member_badge);
        View cardPoints = view.findViewById(R.id.card_points);

        boolean isGuest = session.isGuest();
        String name = session.getUserName();
        tvName.setText(isGuest || name.isEmpty() ? "Guest" : name);

        if (isGuest) {
            tvEmail.setText("Browse & order without signing in");
            if (tvMemberBadge != null) tvMemberBadge.setVisibility(View.GONE);
            if (cardPoints != null) cardPoints.setVisibility(View.GONE);
        } else {
            tvEmail.setText(session.getUserEmail());
        }

        view.findViewById(R.id.item_branches).setOnClickListener(v ->
            Navigation.findNavController(v).navigate(R.id.action_account_to_branch));

        view.findViewById(R.id.item_profile).setOnClickListener(v ->
            android.widget.Toast.makeText(requireContext(), "Profile settings", android.widget.Toast.LENGTH_SHORT).show());

        view.findViewById(R.id.item_vouchers).setOnClickListener(v ->
            android.widget.Toast.makeText(requireContext(), "3 vouchers available", android.widget.Toast.LENGTH_SHORT).show());

        view.findViewById(R.id.item_payment).setOnClickListener(v ->
            android.widget.Toast.makeText(requireContext(), "Payment methods", android.widget.Toast.LENGTH_SHORT).show());

        view.findViewById(R.id.item_help).setOnClickListener(v ->
            android.widget.Toast.makeText(requireContext(), "Help & Support", android.widget.Toast.LENGTH_SHORT).show());

        view.findViewById(R.id.item_logout).setOnClickListener(v ->
            new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out", (dialog, which) -> {
                    session.logout();
                    Navigation.findNavController(v).navigate(R.id.welcomeFragment);
                })
                .setNegativeButton("Cancel", null)
                .show());
    }
}
