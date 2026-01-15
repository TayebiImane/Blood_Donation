package com.lifelink.app.features.authentication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.lifelink.app.R;
import com.lifelink.app.features.main.MainActivity;

import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;

public class AuthenticationActivity extends AppCompatActivity {

    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_authentication);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.authentication_container);
        navController = navHostFragment.getNavController();
    }

    public void navigateToMain(View view){
        Intent intent = getIntent();
        String redirectTo = intent.getStringExtra("REDIRECT_TO");
        if (redirectTo != null && redirectTo.equals("REQUEST_DETAIL")) {
            String requestId = intent.getStringExtra("REQUEST_ID");
            Intent mainIntent = new Intent(this, MainActivity.class);
            mainIntent.putExtra("REDIRECT_TO", "REQUEST_DETAIL");
            mainIntent.putExtra("REQUEST_ID", requestId);
            startActivity(mainIntent);
        } else {
            Intent mainIntent = new Intent(this, MainActivity.class);
            startActivity(mainIntent);
        }
    }
}
