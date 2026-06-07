package com.chimatcha.app.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.chimatcha.app.R;
import com.chimatcha.app.util.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class SignupFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_signup, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextInputLayout tilName = view.findViewById(R.id.til_name);
        TextInputLayout tilEmail = view.findViewById(R.id.til_email);
        TextInputLayout tilPassword = view.findViewById(R.id.til_password);
        TextInputLayout tilConfirm = view.findViewById(R.id.til_confirm);
        CheckBox cbTerms = view.findViewById(R.id.cb_terms);

        view.findViewById(R.id.btn_create).setOnClickListener(v -> {
            String name = tilName.getEditText() != null ? tilName.getEditText().getText().toString().trim() : "";
            String email = tilEmail.getEditText() != null ? tilEmail.getEditText().getText().toString().trim() : "";
            String pass = tilPassword.getEditText() != null ? tilPassword.getEditText().getText().toString() : "";
            String confirm = tilConfirm.getEditText() != null ? tilConfirm.getEditText().getText().toString() : "";
            boolean valid = true;

            if (TextUtils.isEmpty(name)) { tilName.setError("Name required"); valid = false; }
            else tilName.setError(null);

            if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.setError("Valid email required"); valid = false;
            } else tilEmail.setError(null);

            if (pass.length() < 6) { tilPassword.setError("Min 6 characters"); valid = false; }
            else tilPassword.setError(null);

            if (!pass.equals(confirm)) { tilConfirm.setError("Passwords don't match"); valid = false; }
            else tilConfirm.setError(null);

            if (!cbTerms.isChecked()) {
                android.widget.Toast.makeText(requireContext(),
                    "Please accept the terms", android.widget.Toast.LENGTH_SHORT).show();
                valid = false;
            }

            if (valid) {
                new SessionManager(requireContext()).login(name, email);
                Navigation.findNavController(v).navigate(R.id.action_signup_to_home);
            }
        });

        view.findViewById(R.id.tv_login).setOnClickListener(v ->
            Navigation.findNavController(v).navigate(R.id.action_signup_to_login));
    }
}
