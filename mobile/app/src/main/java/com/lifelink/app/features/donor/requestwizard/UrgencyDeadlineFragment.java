package com.lifelink.app.features.donor.requestwizard;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.lifelink.app.R;
import com.lifelink.app.core.BaseFragment;
import java.util.Calendar;

public class UrgencyDeadlineFragment extends BaseFragment {

    private ChipGroup urgencyChipGroup;
    private Button deadlineButton;
    private String selectedUrgency;
    private String selectedDeadline;

    public UrgencyDeadlineFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_urgency_deadline, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        urgencyChipGroup = view.findViewById(R.id.chip_group_urgency);
        deadlineButton = view.findViewById(R.id.btn_deadline);

        urgencyChipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = group.findViewById(checkedId);
            if (chip != null) {
                selectedUrgency = chip.getText().toString();
            }
        });

        deadlineButton.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    getContext(),
                    (view1, year1, monthOfYear, dayOfMonth) -> {
                        selectedDeadline = dayOfMonth + "-" + (monthOfYear + 1) + "-" + year1;
                        deadlineButton.setText(selectedDeadline);
                    },
                    year, month, day);
            datePickerDialog.show();
        });
    }

    public String getUrgency() {
        return selectedUrgency;
    }

    public String getDeadline() {
        return selectedDeadline;
    }
}