package com.lifelink.app.features.donor;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.lifelink.app.R;
import com.lifelink.app.core.BaseFragment;
import com.lifelink.app.data.repository.AuthRepository;
import com.lifelink.app.features.authentication.AuthenticationActivity;
import com.lifelink.app.models.User;
import com.lifelink.app.network.RetrofitClient;

public class DonorProfileFragment extends BaseFragment {

    private TextView tvName, tvBloodType, tvCity, tvEmail, tvPhone;
    private Button btnEdit, btnLogout;
    private AuthRepository authRepository;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_donor_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authRepository = new AuthRepository(RetrofitClient.getAuthApiService());

        // --- Initialize Views ---
        tvName = view.findViewById(R.id.tv_user_name);
        tvBloodType = view.findViewById(R.id.tv_blood_type);
        tvCity = view.findViewById(R.id.tv_city);
        tvEmail = view.findViewById(R.id.tv_email);
        tvPhone = view.findViewById(R.id.tv_phone_number);

        btnEdit = view.findViewById(R.id.btn_edit_profile);
        btnLogout = view.findViewById(R.id.btn_logout);

        loadProfileFromBackend();

        btnEdit.setOnClickListener(v ->
                androidx.navigation.Navigation.findNavController(v)
                        .navigate(R.id.action_donorProfileFragment_to_editProfileFragment)
        );

        btnLogout.setOnClickListener(v -> {
            sessionManager.logoutUser();
            Intent intent = new Intent(getActivity(), AuthenticationActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void loadProfileFromBackend() {
        int userId = sessionManager.getUserId();
        if (userId == -1) {
            Toast.makeText(getContext(), "User not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        authRepository.getUserById(userId, new AuthRepository.AuthCallback<User>() {
            @Override
            public void onSuccess(User result) {
                if(result != null) {
                    displayUser(result);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Failed to load profile: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayUser(User user) {
        tvName.setText(user.getUsername());
        tvBloodType.setText(user.getBloodType());
        tvEmail.setText(user.getEmail());
        tvPhone.setText(user.getPhoneNumber());

        if (user.getLocation() != null) {
            tvCity.setText(user.getLocation().getVille());
        } else {
            tvCity.setText("-");
        }
    }
}
