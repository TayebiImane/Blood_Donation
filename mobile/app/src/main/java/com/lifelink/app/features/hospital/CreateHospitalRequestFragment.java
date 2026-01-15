package com.lifelink.app.features.hospital;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.textfield.TextInputEditText;
import com.lifelink.app.R;
import com.lifelink.app.core.BaseFragment;
import com.lifelink.app.data.repository.AnnonceRepository;
import com.lifelink.app.data.repository.MiscRepository;
import com.lifelink.app.models.BloodRequest;
import com.lifelink.app.models.City;
import com.lifelink.app.models.UrgentLevel;
import com.lifelink.app.network.RetrofitClient;
import com.lifelink.app.network.dto.request.CreateAnnonceRequest;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import android.util.Log; // Added import for Log

public class CreateHospitalRequestFragment extends BaseFragment {

    private static final String TAG = "CreateReqFragment"; // Added TAG for logging

    private AutoCompleteTextView bloodTypeActv;
    private AutoCompleteTextView urgentLevelActv;
    private AutoCompleteTextView cityActv;
    private TextInputEditText quantityEditText;
    private Button deadlineButton;
    private TextInputEditText descriptionEditText;

    private AnnonceRepository annonceRepository;
    private MiscRepository miscRepository;

    private String selectedDeadline; // yyyy-MM-dd
    private List<City> cities = new ArrayList<>();
    private int selectedLocationId = -1;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_create_hospital_request, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        annonceRepository = new AnnonceRepository(RetrofitClient.getAnnonceApiService());
        miscRepository = new MiscRepository(RetrofitClient.getMiscApiService());

        initializeViews(view);
        setupDropdowns();
        loadCities();

        deadlineButton.setOnClickListener(v -> showDatePicker());
        view.findViewById(R.id.btn_submit_request).setOnClickListener(v -> submitAnnonce());
    }

    private void initializeViews(View view) {
        bloodTypeActv = view.findViewById(R.id.actv_blood_type);
        urgentLevelActv = view.findViewById(R.id.actv_urgency_level);
        cityActv = view.findViewById(R.id.actv_city);
        quantityEditText = view.findViewById(R.id.input_quantity);
        deadlineButton = view.findViewById(R.id.btn_deadline);
        descriptionEditText = view.findViewById(R.id.input_description);
    }

    private void setupDropdowns() {
        // Blood types dropdown
        String[] bloodTypes = getResources().getStringArray(R.array.blood_types);
        bloodTypeActv.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, bloodTypes));

        // Urgency levels dropdown
        urgentLevelActv.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, UrgentLevel.values()));
    }

    private void loadCities() {
        miscRepository.getLocations(new MiscRepository.MiscCallback<List<City>>() {
            @Override
            public void onSuccess(List<City> result) {
                cities = result;
                List<String> cityNames = new ArrayList<>();
                for (City city : cities) {
                    cityNames.add(city.getVille());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, cityNames);
                cityActv.setAdapter(adapter);

                cityActv.setOnItemClickListener((parent, view, position, id) -> {
                    if (cities != null && position < cities.size()) {
                        selectedLocationId = cities.get(position).getId();
                    }
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e(TAG, "Failed to load cities: " + errorMessage); // Added logging
                Toast.makeText(getContext(), "Failed to load cities: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, dayOfMonth);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            selectedDeadline = sdf.format(selected.getTime());
            deadlineButton.setText(String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void submitAnnonce() {
        String bloodType = bloodTypeActv.getText().toString().trim();
        String urgentLevelStr = urgentLevelActv.getText().toString().trim();
        String quantityStr = quantityEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();

        if (bloodType.isEmpty() || urgentLevelStr.isEmpty() || quantityStr.isEmpty() || selectedDeadline == null || selectedLocationId == -1) {
            Toast.makeText(getContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        UrgentLevel urgentLevel = UrgentLevel.valueOf(urgentLevelStr.toUpperCase());
        int userId = sessionManager.getUserId();
        Integer hospitalId = sessionManager.getCurrentUser() != null ? sessionManager.getCurrentUser().getHospitalId() : null;

        if (hospitalId == null) {
            Log.e(TAG, "Hospital ID is null. Cannot create request."); // Added logging
            Toast.makeText(getContext(), "Could not find hospital information for this user.", Toast.LENGTH_SHORT).show();
            return;
        }

        CreateAnnonceRequest request = new CreateAnnonceRequest(
                bloodType,
                quantityStr,
                urgentLevel,
                description,
                selectedDeadline,
                userId,
                hospitalId,
                selectedLocationId
        );

        String token = sessionManager.getAuthToken();
        Log.d(TAG, "Submitting Annonce Request: " + request.toString()); // Log request payload
        annonceRepository.createAnnonce(token, request, new AnnonceRepository.AnnonceCallback<BloodRequest>() {
            @Override
            public void onSuccess(BloodRequest result) {
                Log.d(TAG, "Annonce created successfully. Result: " + result.toString()); // Log success
                Toast.makeText(getContext(), "Request created successfully", Toast.LENGTH_SHORT).show();
                if (getActivity() != null) {
                    getActivity().getSupportFragmentManager().popBackStack();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e(TAG, "Error creating Annonce: " + errorMessage); // Log error
                Toast.makeText(getContext(), "Error creating request: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
}
