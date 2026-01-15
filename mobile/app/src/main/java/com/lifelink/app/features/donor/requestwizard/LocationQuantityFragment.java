package com.lifelink.app.features.donor.requestwizard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.textfield.TextInputEditText;
import com.lifelink.app.R;
import com.lifelink.app.core.BaseFragment;

public class LocationQuantityFragment extends BaseFragment {

    private TextInputEditText cityEditText;
    private TextInputEditText quantityEditText;

    public LocationQuantityFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_location_quantity, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        cityEditText = view.findViewById(R.id.input_city);
        quantityEditText = view.findViewById(R.id.input_quantity);
    }

    public String getCity() {
        if (cityEditText != null) {
            return cityEditText.getText().toString();
        }
        return null;
    }

    public int getQuantity() {
        if (quantityEditText != null) {
            try {
                return Integer.parseInt(quantityEditText.getText().toString());
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }
}