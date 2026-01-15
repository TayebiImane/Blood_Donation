package com.lifelink.app.features.main;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextWatcher;
import android.text.Editable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.lifelink.app.R;
import com.lifelink.app.core.BaseFragment;
import com.lifelink.app.data.repository.AnnonceRepository;
import com.lifelink.app.features.authentication.AuthenticationActivity;
import com.lifelink.app.models.BloodRequest;
import com.lifelink.app.models.UrgentLevel;
import com.lifelink.app.network.RetrofitClient;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.lifelink.app.core.BloodRequestCache;

public class HomeFragment extends BaseFragment
        implements BloodRequestAdapter.OnItemClickListener {

    private RecyclerView nearbyEmergenciesRecyclerView;
    private BloodRequestAdapter nearbyEmergenciesAdapter;
    private AnnonceRepository annonceRepository;
    private TextInputEditText inputQuickSearch;
    private SwipeRefreshLayout swipeRefreshLayout;

    public HomeFragment() { }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout_home);
        annonceRepository = new AnnonceRepository(RetrofitClient.getAnnonceApiService());
        inputQuickSearch = view.findViewById(R.id.input_quick_search);
        nearbyEmergenciesRecyclerView = view.findViewById(R.id.recycler_view_nearby_emergencies);
        nearbyEmergenciesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        nearbyEmergenciesAdapter = new BloodRequestAdapter(new ArrayList<>(), false);
        nearbyEmergenciesAdapter.setOnItemClickListener(this);
        nearbyEmergenciesRecyclerView.setAdapter(nearbyEmergenciesAdapter);

        // User state handling
        if (sessionManager.isLoggedIn() && sessionManager.getCurrentUser() != null) {
            TextView welcomeMessage = view.findViewById(R.id.textView62);
            welcomeMessage.setText("Welcome, " + sessionManager.getCurrentUser().getUsername() + "!");
            view.findViewById(R.id.guest_hero_section).setVisibility(View.GONE);
            view.findViewById(R.id.guest_quick_actions).setVisibility(View.GONE);
            view.findViewById(R.id.guest_nearby_emergencies_section).setVisibility(View.GONE);
        } else {
            TextView welcomeMessage = view.findViewById(R.id.textView62);
            welcomeMessage.setText("Welcome, " + "Guest" + "!");

            setupGuestActionListeners(view);
            view.findViewById(R.id.guest_hero_section).setVisibility(View.VISIBLE);
            view.findViewById(R.id.guest_quick_actions).setVisibility(View.VISIBLE);
            view.findViewById(R.id.guest_nearby_emergencies_section).setVisibility(View.VISIBLE);
        }

        TextView seeAllTextView = view.findViewById(R.id.textView3);
        seeAllTextView.setOnClickListener(v -> {
            Navigation.findNavController(requireView()).navigate(R.id.navigation_search);
        });

        View cardCentres = view.findViewById(R.id.card_centres);
        cardCentres.setOnClickListener(v -> {
            Navigation.findNavController(requireView()).navigate(R.id.hospitalMapFragment);
        });

        setupSearch();
        fetchAnnonces();

        swipeRefreshLayout.setOnRefreshListener(() -> refreshFeed());
    }

    private void setupSearch() {
        inputQuickSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (nearbyEmergenciesAdapter != null) {
                    nearbyEmergenciesAdapter.getFilter().filter(s);
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupGuestActionListeners(View view) {
        MaterialButton buttonIWantToDonate = view.findViewById(R.id.button_i_want_to_donate);
        buttonIWantToDonate.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AuthenticationActivity.class);
            startActivity(intent);
        });
    }

    private void fetchAnnonces() {
        // Vérifie d'abord si les annonces sont déjà en cache
        if (!BloodRequestCache.getInstance().isEmpty()) {
            // Utiliser le cache
            List<BloodRequest> cachedRequests = BloodRequestCache.getInstance().getRequests();
            nearbyEmergenciesAdapter.updateData(cachedRequests);
            return;
        }

        // Sinon, récupérer depuis le backend
        annonceRepository.getAllAnnonces(new AnnonceRepository.AnnonceCallback<List<BloodRequest>>() {
            @Override
            public void onSuccess(List<BloodRequest> result) {
                if (result == null || result.isEmpty()) {
                    Toast.makeText(getContext(), "Aucune annonce disponible.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Mettre à jour le cache
                BloodRequestCache.getInstance().setRequests(result);

                // Sort by urgency: CRITICAL > MEDIUM > LOW
                Collections.sort(result, Comparator.comparing(BloodRequest::getUrgentLevel).reversed());

                nearbyEmergenciesAdapter.updateData(result);
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Erreur réseau : " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void refreshFeed() {
        BloodRequestCache.getInstance().clear();
        swipeRefreshLayout.setRefreshing(true);
        annonceRepository.getAllAnnonces(new AnnonceRepository.AnnonceCallback<List<BloodRequest>>() {
            @Override
            public void onSuccess(List<BloodRequest> result) {
                if (result == null || result.isEmpty()) {
                    nearbyEmergenciesAdapter.updateData(new ArrayList<>());
                    Toast.makeText(getContext(), "Aucune annonce disponible.", Toast.LENGTH_SHORT).show();
                } else {
                    BloodRequestCache.getInstance().setRequests(result);
                    Collections.sort(result, Comparator.comparing(BloodRequest::getUrgentLevel).reversed());
                    nearbyEmergenciesAdapter.updateData(result);
                }
                swipeRefreshLayout.setRefreshing(false);
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Erreur réseau : " + errorMessage, Toast.LENGTH_SHORT).show();
                swipeRefreshLayout.setRefreshing(false);
            }
        });
    }


    @Override
    public void onItemClick(BloodRequest request) {
        Bundle bundle = new Bundle();
        bundle.putSerializable("request", (Serializable) request);
        Navigation.findNavController(requireView()).navigate(R.id.action_homeFragment_to_requestDetailFragment, bundle);
    }
}