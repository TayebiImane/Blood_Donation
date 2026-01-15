package com.lifelink.app.features.main;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.lifelink.app.R;
import com.lifelink.app.core.BaseActivity;
import com.lifelink.app.models.Role;
import com.lifelink.app.session.SessionManager;

public class MainActivity extends BaseActivity {

    private BottomNavigationView bottomNavigationView;
    private NavController navController;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Set the theme to the AppTheme before calling super.onCreate()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED){
                // Request the permission
                ActivityCompat.requestPermissions(this,new String[] {Manifest.permission.POST_NOTIFICATIONS},101);
            }
        }
        setTheme(R.style.Theme_LifeLink);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this); // Initialisation du SessionManager

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        FragmentManager fragmentManager = getSupportFragmentManager();
        NavHostFragment navHostFragment = (NavHostFragment) fragmentManager.findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }

        setupNavbar();

        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            boolean isProtectedDestination = destination.getId() != R.id.navigation_home &&
                    destination.getId() != R.id.navigation_search &&
                    destination.getId() != R.id.requestDetailFragment &&
                    destination.getId() != R.id.hospitalMapFragment;

            if (!sessionManager.isLoggedIn() && isProtectedDestination) {
                startActivity(new Intent(MainActivity.this, com.lifelink.app.features.authentication.AuthenticationActivity.class));
                finish();
            }

            // Cacher navbar pour certaines destinations
            if (destination.getId() == R.id.requestDetailFragment || destination.getId() == R.id.hospitalMapFragment) {
                bottomNavigationView.setVisibility(View.GONE);
            } else {
                bottomNavigationView.setVisibility(View.VISIBLE);
            }
        });

        NavigationUI.setupWithNavController(bottomNavigationView, navController);

        handleIntent(getIntent());
    }

    /**
     * Configure le menu et le graph de navigation selon le rôle de l'utilisateur
     */
    private void setupNavbar() {
        Role userRole = sessionManager.getCurrentUserRole();
        android.util.Log.d("MainActivity", "Current user role: " + userRole);

        bottomNavigationView.getMenu().clear();

        if (userRole != null) {
            switch (userRole) {
                case USER:
                    bottomNavigationView.inflateMenu(R.menu.menu_donor);
                    navController.setGraph(R.navigation.donor_nav_graph);
                    break;
                case HOSPITAL:
                    bottomNavigationView.inflateMenu(R.menu.menu_hospital);
                    navController.setGraph(R.navigation.hospital_nav_graph);
                    break;
                case ADMIN:
                    // Ici tu peux ajouter le menu admin si nécessaire
                    break;
            }
        } else {
            // Aucun utilisateur connecté : menu public
            bottomNavigationView.inflateMenu(R.menu.menu_public);
            navController.setGraph(R.navigation.public_nav_graph);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    /**
     * Gestion des redirections depuis les notifications ou intents externes
     */
    private void handleIntent(Intent intent) {
        if (intent != null) {
            String redirectTo = intent.getStringExtra("REDIRECT_TO");
            if ("REQUEST_DETAIL".equals(redirectTo)) {
                String requestId = intent.getStringExtra("REQUEST_ID");
                if (requestId != null && navController != null) {
                    Bundle bundle = new Bundle();
                    bundle.putString("REQUEST_ID", requestId);
                    navController.navigate(R.id.requestDetailFragment, bundle);
                }
            }
        }
    }
}
