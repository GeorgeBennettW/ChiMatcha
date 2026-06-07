package com.chimatcha.app.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.chimatcha.app.R;
import com.chimatcha.app.util.SessionManager;

public class WelcomeFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_welcome, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // If already logged in, skip to home
        SessionManager session = new SessionManager(requireContext());
        if (session.isLoggedIn()) {
            Navigation.findNavController(view).navigate(R.id.action_welcome_to_home);
            return;
        }

        view.findViewById(R.id.btn_login).setOnClickListener(v ->
            Navigation.findNavController(v).navigate(R.id.action_welcome_to_login));

        view.findViewById(R.id.btn_signup).setOnClickListener(v ->
            Navigation.findNavController(v).navigate(R.id.action_welcome_to_signup));

        view.findViewById(R.id.tv_guest).setOnClickListener(v -> {
            session.loginAsGuest();
            Navigation.findNavController(v).navigate(R.id.action_welcome_to_home);
        });
    }
}
