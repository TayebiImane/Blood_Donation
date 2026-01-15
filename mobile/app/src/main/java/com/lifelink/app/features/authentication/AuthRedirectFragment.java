package com.lifelink.app.features.authentication;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.lifelink.app.features.authentication.AuthenticationActivity;

/**
 * A simple Fragment that immediately redirects to the AuthenticationActivity.
 * Used for unauthenticated users who try to access protected areas.
 */
public class AuthRedirectFragment extends Fragment {

    public AuthRedirectFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Start AuthenticationActivity and clear the back stack
        Intent intent = new Intent(getActivity(), AuthenticationActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        // Finish the current activity (MainActivity) so the user can't come back to it
        if (getActivity() != null) {
            // getActivity().finish();
        }
    }
}