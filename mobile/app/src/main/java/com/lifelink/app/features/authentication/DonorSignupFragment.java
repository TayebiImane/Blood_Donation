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
import com.lifelink.app.models.Role;
import com.lifelink.app.models.User;
import com.lifelink.app.network.RetrofitClient;
import com.lifelink.app.network.dto.request.CreateUserRequest;

import java.util.ArrayList;
import java.util.List;

public class DonorSignupFragment extends Fragment {

    private AuthRepository authRepository;
    private MiscRepository miscRepository;

    private Spinner bloodTypeSpinner;
    private Spinner sexSpinner;
    private Spinner citySpinner;
    private TextInputEditText fullnameEditText;
    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;
    private TextInputEditText phoneEditText;
    private MaterialButton toggleUserButton;
    private MaterialButton toggleHospitalButton;


    private List<City> cities = new ArrayList<>();

    public DonorSignupFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_signup_donor, container, false);

        authRepository = new AuthRepository(RetrofitClient.getAuthApiService());
        miscRepository = new MiscRepository(RetrofitClient.getMiscApiService());

        // 1️⃣ Initialisation des boutons, champs et spinners
        initializeViews(view);
        setupSpinners();
        populateCitySpinner();

        // 2️⃣ Listener sur le bouton "Hospital" pour basculer vers HospitalSignupFragment
        MaterialButton hospitalToggleButton = view.findViewById(R.id.toggle_hospital_button);
        hospitalToggleButton.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.authentication_container, new HospitalSignupFragment())
                    .commit();
        });

        // 3️⃣ Listener du bouton "Sign Up"
        MaterialButton signupButton = view.findViewById(R.id.button_signup);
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
        bloodTypeSpinner = view.findViewById(R.id.spinner_blood_type);
        sexSpinner = view.findViewById(R.id.spinner_sex);
        citySpinner = view.findViewById(R.id.spinner_city);
        fullnameEditText = view.findViewById(R.id.input_fullname);
        emailEditText = view.findViewById(R.id.input_email);
        passwordEditText = view.findViewById(R.id.input_password);
        phoneEditText = view.findViewById(R.id.input_phone);
        toggleUserButton = view.findViewById(R.id.toggle_user_button);
        toggleHospitalButton = view.findViewById(R.id.toggle_hospital_button);

    }

    private void setupSpinners() {
        // Blood Type Spinner
        ArrayAdapter<CharSequence> bloodAdapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.blood_types, android.R.layout.simple_spinner_item);
        bloodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        bloodTypeSpinner.setAdapter(bloodAdapter);

        // Sex Spinner
        ArrayAdapter<CharSequence> sexAdapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.sex_array, android.R.layout.simple_spinner_item);
        sexAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sexSpinner.setAdapter(sexAdapter);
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

    private void performSignup() {
        String username = fullnameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String phoneNumber = phoneEditText.getText().toString().trim();
        String bloodType = bloodTypeSpinner.getSelectedItem().toString();
        String sex = sexSpinner.getSelectedItem().toString();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || phoneNumber.isEmpty() || cities.isEmpty()) {
            Toast.makeText(getContext(), "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedCityPosition = citySpinner.getSelectedItemPosition();
        String villeId = String.valueOf(cities.get(selectedCityPosition).getId());

        // For donor signup, address can be the city name, and hospitalId is null.
        String address = cities.get(selectedCityPosition).getVille();

        CreateUserRequest request = new CreateUserRequest(
                address,
                bloodType,
                email,
                null, // hospitalId is null for donors
                password,
                phoneNumber,
                sex,
                username,
                villeId,
                Role.USER
        );

        authRepository.createUser(request, new AuthRepository.AuthCallback<User>() {
            @Override
            public void onSuccess(User result) {
                Toast.makeText(getContext(), "Registration successful! Please log in.", Toast.LENGTH_LONG).show();
                // Navigate back to the login screen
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