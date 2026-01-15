package com.lifelink.app.features.donor.requestwizard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.lifelink.app.R;
import com.lifelink.app.core.BaseFragment;

public class BloodTypeSelectionFragment extends BaseFragment {

    public BloodTypeSelectionFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_blood_type_selection, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewGroup gridLayout = (ViewGroup) view.findViewById(R.id.blood_type_grid); // Assuming the GridLayout has this ID
        if (gridLayout != null) {
            for (int i = 0; i < gridLayout.getChildCount(); i++) {
                View child = gridLayout.getChildAt(i);
                if (child instanceof Button) {
                    Button button = (Button) child;
                    button.setOnClickListener(v -> {
                        String bloodType = button.getText().toString();
                        if (getActivity() instanceof CreateRequestWizardActivity) {
                            ((CreateRequestWizardActivity) getActivity()).setBloodType(bloodType);
                        }
                    });
                }
            }
        }
    }
}