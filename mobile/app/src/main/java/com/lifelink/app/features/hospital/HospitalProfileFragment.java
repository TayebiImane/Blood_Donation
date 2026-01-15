package com.lifelink.app.features.hospital;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.lifelink.app.R;
import com.lifelink.app.core.BaseFragment;
import com.lifelink.app.features.authentication.AuthenticationActivity;

public class HospitalProfileFragment extends BaseFragment {

    private TextView tvHospitalName, tvHospitalAddress, tvHospitalCity;
    private Button btnEdit, btnLogout;

    public HospitalProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_hospital_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- Initialize Views ---
        tvHospitalName = view.findViewById(R.id.tv_hospital_name);
        tvHospitalAddress = view.findViewById(R.id.tv_hospital_address);
        tvHospitalCity = view.findViewById(R.id.tv_hospital_city);
        btnEdit = view.findViewById(R.id.btn_edit_profile);
        btnLogout = view.findViewById(R.id.btn_logout);

        // --- Set User Data (Read-only) ---
        com.lifelink.app.models.User currentUser = sessionManager.getCurrentUser();
        if (currentUser != null) {
            tvHospitalName.setText(currentUser.getUsername());
            tvHospitalCity.setText(currentUser.getAddress()); // Assuming city is now part of address or can be derived
            tvHospitalAddress.setText(currentUser.getAddress());
        } // Missing brace added here

        // --- Button Click Listeners ---
        btnEdit.setOnClickListener(v -> {
            androidx.navigation.Navigation.findNavController(v).navigate(R.id.action_hospitalProfileFragment_to_editProfileFragment);
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.logoutUser();
            android.content.Intent intent = new android.content.Intent(getActivity(), AuthenticationActivity.class);
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
