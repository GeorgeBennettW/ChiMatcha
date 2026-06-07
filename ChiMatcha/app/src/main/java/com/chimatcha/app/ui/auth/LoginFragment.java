package com.chimatcha.app.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.chimatcha.app.R;
import com.chimatcha.app.util.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextInputLayout tilEmail = view.findViewById(R.id.til_email);
        TextInputLayout tilPassword = view.findViewById(R.id.til_password);
        TextInputEditText etEmail = (TextInputEditText) tilEmail.getEditText();
        TextInputEditText etPassword = (TextInputEditText) tilPassword.getEditText();

        view.findViewById(R.id.btn_login).setOnClickListener(v -> {
            boolean valid = true;
            String email = etEmail != null ? etEmail.getText().toString().trim() : "";
            String password = etPassword != null ? etPassword.getText().toString() : "";

            if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.setError("Enter a valid email");
                valid = false;
            } else tilEmail.setError(null);

            if (password.length() < 6) {
                tilPassword.setError("Password must be at least 6 characters");
                valid = false;
            } else tilPassword.setError(null);

            if (valid) {
                String name = email.split("@")[0];
                name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
                new SessionManager(requireContext()).login(name, email);
                Navigation.findNavController(v).navigate(R.id.action_login_to_home);
            }
        });

        view.findViewById(R.id.tv_signup).setOnClickListener(v ->
            Navigation.findNavController(v).navigate(R.id.action_login_to_signup));

        view.findViewById(R.id.btn_guest).setOnClickListener(v -> {
            new SessionManager(requireContext()).loginAsGuest();
            Navigation.findNavController(v).navigate(R.id.action_login_to_home);
        });

        view.findViewById(R.id.tv_forgot).setOnClickListener(v ->
            android.widget.Toast.makeText(requireContext(),
                "Password reset email sent!", android.widget.Toast.LENGTH_SHORT).show());
    }
}
