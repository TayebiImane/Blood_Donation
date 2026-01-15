package com.lifelink.app.core;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.lifelink.app.R;
import com.lifelink.app.session.SessionManager;

public abstract class BaseActivity extends AppCompatActivity {

    protected SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        updateMenuItems(menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        updateMenuItems(menu);
        return super.onPrepareOptionsMenu(menu);
    }

    protected void updateMenuItems(Menu menu) {
        if (menu != null) {
            MenuItem profileItem = menu.findItem(R.id.navigation_profile);
            MenuItem dashboardItem = menu.findItem(R.id.navigation_dashboard);

            if (sessionManager.isLoggedIn()) {
                if (profileItem != null) {
                    profileItem.setVisible(true);
                }
                if (dashboardItem != null) {
                    dashboardItem.setVisible(true);
                }
            } else {
                if (profileItem != null) {
                    profileItem.setVisible(false);
                }
                if (dashboardItem != null) {
                    dashboardItem.setVisible(false);
                }
            }
        }
    }

    protected void updateBottomNavigationView(@NonNull BottomNavigationView bottomNav) {
        Menu menu = bottomNav.getMenu();
        updateMenuItems(menu);
    }
}
