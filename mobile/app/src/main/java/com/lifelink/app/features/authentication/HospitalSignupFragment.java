package com.lifelink.app.features.authentication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.lifelink.app.R;
import com.lifelink.app.data.repository.AuthRepository;
import com.lifelink.app.data.repository.MiscRepository;
import com.lifelink.app.models.City;
import com.lifelink.app.models.Hospital;
import com.lifelink.app.models.Role;
import com.lifelink.app.models.User;
import com.lifelink.app.network.RetrofitClient;
import com.lifelink.app.network.dto.request.CreateUserRequest;

import java.util.ArrayList;
import java.util.List;

public class HospitalSignupFragment extends Fragment {

    private AuthRepository authRepository;
    private MiscRepository miscRepository;

    private Spinner citySpinner;
    private Spinner hospitalSpinner;
    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;
    private TextInputEditText phoneEditText;
    private TextInputEditText addressEditText;

    private List<City> cities = new ArrayList<>();
    private List<Hospital> hospitals = new ArrayList<>();

    public HospitalSignupFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_signup_hospital, container, false);

        authRepository = new AuthRepository(RetrofitClient.getAuthApiService());
        miscRepository = new MiscRepository(RetrofitClient.getMiscApiService());

        // 1️⃣ Initialisation des champs et spinners
        initializeViews(view);
        populateCitySpinner();
        populateHospitalSpinner();

        // 2️⃣ Listener sur le bouton "Donor" pour basculer vers DonorSignupFragment
        MaterialButton donorToggleButton = view.findViewById(R.id.toggle_user_button);
        donorToggleButton.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.authentication_container, new DonorSignupFragment())
                    .commit();
        });

        // 3️⃣ Listener du bouton "Sign Up"
        MaterialButton signupButton = view.findViewById(R.id.button_signup_hospital);
        signupButton.setOnClickListener(v -> performSignup());

        // 4️⃣ Listener pour le bouton "Already have an account? Login"
        MaterialButton returnLoginButton = view.findViewById(R.id.button_return_login);
        returnLoginButton.setOnClickListener(v -> {
            // Navigue vers le LoginFragment
            NavController navController = Navigation.findNavController(requireActivity(), R.id.authentication_container);
            navController.popBackStack(); // ou navController.navigate(R.id.loginFragment) si tu utilises SafeArgs ou navigation XML
        });

        return view;
    }


    private void initializeViews(View view) {
        citySpinner = view.findViewById(R.id.spinner_city);
        hospitalSpinner = view.findViewById(R.id.spinner_hospital);
        emailEditText = view.findViewById(R.id.input_email);
        passwordEditText = view.findViewById(R.id.input_password);
        phoneEditText = view.findViewById(R.id.input_phone);
        addressEditText = view.findViewById(R.id.input_address);
    }

    private void populateCitySpinner() {
        miscRepository.getLocations(new MiscRepository.MiscCallback<List<City>>() {
            @Override
            public void onSuccess(List<City> result) {
                cities = result;
                List<String> cityNames = new ArrayList<>();
                for (City city : cities) {
                    cityNames.add(city.getVille());
                }
                ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, cityNames);
                cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                citySpinner.setAdapter(cityAdapter);
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Failed to load cities: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateHospitalSpinner() {
        miscRepository.getHospitals(new MiscRepository.MiscCallback<List<Hospital>>() {
            @Override
            public void onSuccess(List<Hospital> result) {
                hospitals = result;
                List<String> hospitalNames = new ArrayList<>();
                for (Hospital hospital : hospitals) {
                    hospitalNames.add(hospital.getHospitalNom());
                }
                ArrayAdapter<String> hospitalAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, hospitalNames);
                hospitalAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                hospitalSpinner.setAdapter(hospitalAdapter);
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Failed to load hospitals: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void performSignup() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String address = addressEditText.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty() || phone.isEmpty() || address.isEmpty() || cities.isEmpty() || hospitals.isEmpty()) {
            Toast.makeText(getContext(), "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedCityPos = citySpinner.getSelectedItemPosition();
        String villeId = String.valueOf(cities.get(selectedCityPos).getId());

        int selectedHospitalPos = hospitalSpinner.getSelectedItemPosition();
        Hospital selectedHospital = hospitals.get(selectedHospitalPos);
        String hospitalId = String.valueOf(selectedHospital.getId());

        String username = selectedHospital.getHospitalNom(); // Use hospital name as username

        CreateUserRequest request = new CreateUserRequest(
                address,
                null, // bloodType is null for hospitals
                email,
                hospitalId,
                password,
                phone,
                null, // sex is null for hospitals
                username,
                villeId,
                Role.HOSPITAL
        );

        authRepository.createUser(request, new AuthRepository.AuthCallback<User>() {
            @Override
            public void onSuccess(User result) {
                Toast.makeText(getContext(), "Registration successful! Please log in.", Toast.LENGTH_LONG).show();
                NavController navController = Navigation.findNavController(requireActivity(), R.id.authentication_container);
                navController.popBackStack();
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Registration error: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
}