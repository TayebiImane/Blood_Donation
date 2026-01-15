package com.lifelink.app.features;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.lifelink.app.R;
import com.lifelink.app.core.BaseFragment;
import com.lifelink.app.models.City;
import com.lifelink.app.models.Role;
import com.lifelink.app.models.User;
import com.lifelink.app.network.RetrofitClient;
import com.lifelink.app.network.dto.request.UpdateUserRequest;
import com.lifelink.app.network.services.UserApiService;
import com.lifelink.app.data.repository.MiscRepository;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;

public class EditProfileFragment extends BaseFragment {

    private TextInputEditText nameEditText;
    private Spinner citySpinner;
    private TextInputEditText emailEditText;
    private TextInputEditText phoneEditText;
    private Spinner sexSpinner;
    private Spinner bloodTypeSpinner;

    private RelativeLayout layoutSex;
    private RelativeLayout layoutBloodType;

    private User currentUser;
    private MiscRepository miscRepository;
    private List<City> cities = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        miscRepository = new MiscRepository(RetrofitClient.getMiscApiService());

        initializeViews(view);
        setupSpinners();
        loadCitiesAndThenUser();

        MaterialButton saveButton = view.findViewById(R.id.button_save_profile);
        saveButton.setOnClickListener(v -> updateProfile());
    }

    private void initializeViews(View view) {
        nameEditText = view.findViewById(R.id.input_name);
        citySpinner = view.findViewById(R.id.spinner_city);
        emailEditText = view.findViewById(R.id.input_email);
        phoneEditText = view.findViewById(R.id.input_phone);
        sexSpinner = view.findViewById(R.id.spinner_sex);
        bloodTypeSpinner = view.findViewById(R.id.spinner_blood_type);

        layoutSex = view.findViewById(R.id.layout_sex);
        layoutBloodType = view.findViewById(R.id.layout_blood_type);
    }

    private void setupSpinners() {
        // Blood Type Spinner
        ArrayAdapter<CharSequence> bloodAdapter = ArrayAdapter.createFromResource(getContext(),
                R.array.blood_types, android.R.layout.simple_spinner_item);
        bloodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        bloodTypeSpinner.setAdapter(bloodAdapter);

        // Sex Spinner
        ArrayAdapter<CharSequence> sexAdapter = ArrayAdapter.createFromResource(getContext(),
                R.array.sex_array, android.R.layout.simple_spinner_item);
        sexAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sexSpinner.setAdapter(sexAdapter);
    }

    private void loadCitiesAndThenUser() {
        miscRepository.getLocations(new MiscRepository.MiscCallback<List<City>>() {
            @Override
            public void onSuccess(List<City> result) {
                cities = result;
                List<String> cityNames = new ArrayList<>();
                for (City city : cities) {
                    cityNames.add(city.getVille());
                }
                ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(requireContext(),
                        android.R.layout.simple_spinner_item, cityNames);
                cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                citySpinner.setAdapter(cityAdapter);

                // Now that cities are loaded, fetch the user
                fetchUserFromBackend();
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Failed to load cities: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchUserFromBackend() {
        UserApiService userApiService = RetrofitClient.getUserApiService();
        String token = "Bearer " + sessionManager.getAuthToken();

        userApiService.getUserById(sessionManager.getUserId(), token)
                .enqueue(new retrofit2.Callback<User>() {
                    @Override
                    public void onResponse(Call<User> call, retrofit2.Response<User> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            currentUser = response.body();
                            sessionManager.saveUser(currentUser); // update session
                            populateUI();
                        } else {
                            Toast.makeText(getContext(), "Failed to fetch profile: " + response.message(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<User> call, Throwable t) {
                        Toast.makeText(getContext(), "Failed to fetch profile: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void populateUI() {
        if (currentUser == null) return;

        nameEditText.setText(currentUser.getUsername());
        emailEditText.setText(currentUser.getEmail());
        phoneEditText.setText(currentUser.getPhoneNumber());

        // Si c'est un hôpital, cacher complètement sexe et groupe sanguin
        if (sessionManager.getCurrentUserRole() == Role.HOSPITAL) {
            layoutSex.setVisibility(View.GONE);
            layoutBloodType.setVisibility(View.GONE);
        } else {
            layoutSex.setVisibility(View.VISIBLE);
            layoutBloodType.setVisibility(View.VISIBLE);

            if (currentUser.getSex() != null) {
                setSpinnerSelection(sexSpinner, currentUser.getSex().name());
            }
            if (currentUser.getBloodType() != null) {
                setSpinnerSelection(bloodTypeSpinner, currentUser.getBloodType());
            }
        }

        if (currentUser.getLocation() != null) {
            setSpinnerSelection(citySpinner, currentUser.getLocation().getVille());
        }
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        for (int position = 0; position < adapter.getCount(); position++) {
            if (adapter.getItem(position).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(position);
                return;
            }
        }
    }

    private void updateProfile() {
        if (currentUser == null) return;

        int cityIndex = citySpinner.getSelectedItemPosition();
        if (cityIndex < 0 || cityIndex >= cities.size()) {
            Toast.makeText(getContext(), "Please select a valid city", Toast.LENGTH_SHORT).show();
            return;
        }

        int cityId = cities.get(cityIndex).getId();

        // Création conditionnelle de la requête selon le rôle
        UpdateUserRequest request;
        if (sessionManager.getCurrentUserRole() == Role.HOSPITAL) {
            request = new UpdateUserRequest(
                    nameEditText.getText().toString(),
                    null, // bloodType
                    emailEditText.getText().toString(),
                    phoneEditText.getText().toString(),
                    null, // sex
                    nameEditText.getText().toString(),
                    cityId
            );
        } else {
            request = new UpdateUserRequest(
                    nameEditText.getText().toString(),
                    bloodTypeSpinner.getSelectedItem().toString(),
                    emailEditText.getText().toString(),
                    phoneEditText.getText().toString(),
                    sexSpinner.getSelectedItem().toString(),
                    nameEditText.getText().toString(),
                    cityId
            );
        }

        UserApiService userApiService = RetrofitClient.getUserApiService();
        String token = "Bearer " + sessionManager.getAuthToken();

        userApiService.updateUser(currentUser.getId(), request, token)
                .enqueue(new retrofit2.Callback<User>() {
                    @Override
                    public void onResponse(Call<User> call, retrofit2.Response<User> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            User updatedUser = response.body();
                            sessionManager.saveUser(updatedUser);
                            Toast.makeText(getContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
                            NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment);
                            navController.popBackStack();
                        } else {
                            Toast.makeText(getContext(), "Failed to update profile: " + response.message(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<User> call, Throwable t) {
                        Toast.makeText(getContext(), "Failed to update profile: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
