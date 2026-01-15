package com.lifelink.app.features.authentication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText; // Add this import
import com.lifelink.app.R;

public class ForgotPasswordFragment extends Fragment {

    public ForgotPasswordFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_forgot_password, container, false);
        final NavController navController = Navigation.findNavController(container);

        MaterialButton resetButton = view.findViewById(R.id.button_reset_password);
        TextInputEditText emailEditText = view.findViewById(R.id.input_email_forgot);

        resetButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(getContext(), "Email is required", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(getContext(), "Password reset link sent", Toast.LENGTH_SHORT).show();
            navController.popBackStack();
        });

        MaterialButton backToLoginButton = view.findViewById(R.id.button_back_to_login);
        backToLoginButton.setOnClickListener(v -> {
            navController.popBackStack();
        });

        return view;
    }
}