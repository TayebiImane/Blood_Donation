package com.lifelink.app.features.authentication;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.messaging.FirebaseMessaging;
import com.lifelink.app.R;
import com.lifelink.app.data.repository.AuthRepository;
import com.lifelink.app.data.repository.UserRepository;
import com.lifelink.app.models.User;
import com.lifelink.app.network.RetrofitClient;
import com.lifelink.app.network.dto.response.LoginResponse;
import com.lifelink.app.session.SessionManager;

public class LoginFragment extends Fragment {

    private static final String TAG = "LoginFragment";
    private static final String PREF_NAME = "LifeLinkApp";
    private static final String KEY_REMEMBER_ME = "rememberMe";
    private static final String KEY_REMEMBER_ME_EMAIL = "rememberMeEmail";
    private static final String KEY_REMEMBER_ME_PASSWORD = "rememberMePassword";

    private SharedPreferences loginPreferences;
    private CheckBox rememberMeCheckbox;
    private SessionManager sessionManager;
    private AuthRepository authRepository;
    private UserRepository userRepository;
    public TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;

    public LoginFragment() { /* Required empty public constructor */ }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_login, container, false);
        final NavController navController = Navigation.findNavController(container);

        sessionManager = new SessionManager(requireContext());
        authRepository = new AuthRepository(RetrofitClient.getAuthApiService());
        userRepository = new UserRepository(sessionManager);
        emailEditText = view.findViewById(R.id.input_email);
        passwordEditText = view.findViewById(R.id.input_password);
        loginPreferences = requireActivity().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        setupRoleToggleGroup(view);
        setupSignupButton(view, navController);
        setupLoginButton(view);
        setupForgotPasswordLink(view, navController);
        setupRememberMeCheckbox(view);

        // 🔹 Ajouter le bouton "Go to Home"
        setupHomeButton(view);

        return view;
    }

    private void setupRememberMeCheckbox(View view) {
        rememberMeCheckbox = view.findViewById(R.id.checkbox_remember_me);
        if (rememberMeCheckbox != null) {
            boolean rememberMe = loginPreferences.getBoolean(KEY_REMEMBER_ME, false);
            rememberMeCheckbox.setChecked(rememberMe);
            if (rememberMe) {
                emailEditText.setText(loginPreferences.getString(KEY_REMEMBER_ME_EMAIL, ""));
                passwordEditText.setText(loginPreferences.getString(KEY_REMEMBER_ME_PASSWORD, ""));
            }

            rememberMeCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                SharedPreferences.Editor editor = loginPreferences.edit();
                editor.putBoolean(KEY_REMEMBER_ME, isChecked);
                if (isChecked) {
                    editor.putString(KEY_REMEMBER_ME_EMAIL, emailEditText.getText().toString());
                    editor.putString(KEY_REMEMBER_ME_PASSWORD, passwordEditText.getText().toString());
                } else {
                    editor.remove(KEY_REMEMBER_ME_EMAIL);
                    editor.remove(KEY_REMEMBER_ME_PASSWORD);
                }
                editor.apply();
            });
        }
    }

    private void setupRoleToggleGroup(View view) {
        MaterialButtonToggleGroup roleToggleGroup = view.findViewById(R.id.role_toggle_group);
        if (roleToggleGroup != null) {
            roleToggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
                if (isChecked) {
                    String role = (checkedId == R.id.toggle_user_button) ? "Utilisateur" : "Hôpital";
                    Log.d(TAG, "Rôle sélectionné : " + role);
                }
            });
        }
    }

    private void setupSignupButton(View view, NavController navController) {
        MaterialButton signupButton = view.findViewById(R.id.button_signup);
        MaterialButtonToggleGroup roleToggleGroup = view.findViewById(R.id.role_toggle_group);

        if (signupButton != null) {
            signupButton.setOnClickListener(v -> {
                int checkedId = roleToggleGroup.getCheckedButtonId();
                if (checkedId == R.id.toggle_user_button) {
                    navController.navigate(R.id.action_loginFragment_to_donorSignupFragment);
                } else if (checkedId == R.id.toggle_hospital_button) {
                    navController.navigate(R.id.action_loginFragment_to_hospitalSignupFragment);
                } else {
                    navController.navigate(R.id.action_loginFragment_to_donorSignupFragment);
                }
            });
        }
    }

    private void setupLoginButton(View view) {
        MaterialButton loginButton = view.findViewById(R.id.button_login);

        if (loginButton != null) {
            loginButton.setOnClickListener(v -> {
                String emailOrUsername = emailEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();

                if (emailOrUsername.isEmpty() || password.isEmpty()) {
                    Toast.makeText(getContext(), "Email/Username and password are required", Toast.LENGTH_SHORT).show();
                    return;
                }

                authRepository.login(emailOrUsername, password, new AuthRepository.AuthCallback<LoginResponse>() {
                    @Override
                    public void onSuccess(LoginResponse loginResult) {
                        sessionManager.loginUser(loginResult);
                        fetchFullUserProfile(loginResult.getId(), v);
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        Toast.makeText(getContext(), "Login error: " + errorMessage, Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }
    }

    private void fetchFullUserProfile(int userId, View viewToNavigate) {
        authRepository.getUserById(userId, new AuthRepository.AuthCallback<User>() {
            @Override
            public void onSuccess(User userProfile) {
                sessionManager.saveUser(userProfile);
                Toast.makeText(getContext(), "Login Successful", Toast.LENGTH_SHORT).show();
                handleFcmTokenAfterLogin();
                if (getActivity() instanceof AuthenticationActivity) {
                    ((AuthenticationActivity) getActivity()).navigateToMain(viewToNavigate);
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Login successful, but failed to fetch profile: " + errorMessage, Toast.LENGTH_LONG).show();
                if (getActivity() instanceof AuthenticationActivity) {
                    ((AuthenticationActivity) getActivity()).navigateToMain(viewToNavigate);
                }
            }
        });
    }

    private void handleFcmTokenAfterLogin() {
        String pendingToken = com.lifelink.app.network.FirebaseMessagingService.getPendingToken(requireContext());
        if (pendingToken != null) {
            userRepository.updateFcmToken(pendingToken);
            com.lifelink.app.network.FirebaseMessagingService.clearPendingToken(requireContext());
            Log.d(TAG, "Sent pending FCM token: " + pendingToken);
            return;
        }

        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                            return;
                        }
                        String token = task.getResult();
                        if (token != null) {
                            userRepository.updateFcmToken(token);
                            Log.d(TAG, "FCM token sent to server");
                        }
                    }
                });
    }

    private void setupForgotPasswordLink(View view, NavController navController) {
        TextView forgotPasswordLink = view.findViewById(R.id.text_forgot_password);
        if (forgotPasswordLink != null) {
            forgotPasswordLink.setOnClickListener(v ->
                    navController.navigate(R.id.action_loginFragment_to_forgotPasswordFragment));
        }
    }

    // 🔹 Nouvelle méthode pour le bouton Home
    private void setupHomeButton(View view) {
        MaterialButton homeButton = view.findViewById(R.id.button_home_public);
        if (homeButton != null) {
            homeButton.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), com.lifelink.app.features.main.MainActivity.class);
                startActivity(intent);
                if (getActivity() != null) {
                    getActivity().finish();
                }
            });
        }
    }
}
