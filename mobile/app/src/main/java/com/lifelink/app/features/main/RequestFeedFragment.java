package com.lifelink.app.features.main;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.textfield.TextInputEditText;
import com.lifelink.app.R;
import com.lifelink.app.core.BaseFragment;
import com.lifelink.app.data.repository.AnnonceRepository;
import com.lifelink.app.models.BloodRequest;
import com.lifelink.app.network.RetrofitClient;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.lifelink.app.core.BloodRequestCache;

public class RequestFeedFragment extends BaseFragment implements BloodRequestAdapter.OnItemClickListener {

    private static final String TAG = "RequestFeedFragment";

    private RecyclerView recyclerView;
    private BloodRequestAdapter adapter;
    private AnnonceRepository annonceRepository;
    private LinearLayout emptyStateView;
    private TextInputEditText searchEditText;
    private SwipeRefreshLayout swipeRefreshLayout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_request_feed, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout);
        recyclerView = view.findViewById(R.id.recycler_view_requests);
        emptyStateView = view.findViewById(R.id.empty_state_view);
        searchEditText = view.findViewById(R.id.input_search_filter);
        annonceRepository = new AnnonceRepository(RetrofitClient.getAnnonceApiService());

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BloodRequestAdapter(new ArrayList<>(), false);
        adapter.setOnItemClickListener(this);
        recyclerView.setAdapter(adapter);

        setupSearchFilter();
        fetchAllRequestsFromBackend();

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                refreshFeed();
            }
        });
    }

    private void fetchAllRequestsFromBackend() {
        // Utiliser le cache si disponible
        List<BloodRequest> cachedRequests = BloodRequestCache.getInstance().getRequests();
        if (cachedRequests != null && !cachedRequests.isEmpty()) {
            adapter.updateData(cachedRequests);
            updateEmptyState();
            Log.d(TAG, "Loaded requests from cache: " + cachedRequests.size());
        } else {
            // Sinon, fetch depuis le backend et remplir le cache
            annonceRepository.getAllAnnonces(new AnnonceRepository.AnnonceCallback<List<BloodRequest>>() {
                @Override
                public void onSuccess(List<BloodRequest> result) {
                    if (result != null && !result.isEmpty()) {
                        BloodRequestCache.getInstance().setRequests(result); // Remplir le cache
                        adapter.updateData(result);
                        Log.d(TAG, "Fetched and cached requests: " + result.size());
                    } else {
                        Toast.makeText(getContext(), "Aucune annonce disponible.", Toast.LENGTH_SHORT).show();
                    }
                    updateEmptyState();
                }

                @Override
                public void onFailure(String errorMessage) {
                    Log.e(TAG, "Network error: " + errorMessage);
                    Toast.makeText(getContext(), "Erreur réseau : " + errorMessage, Toast.LENGTH_SHORT).show();
                    updateEmptyState();
                }
            });
        }
    }

    private void refreshFeed() {
        // Clear cache and fetch from backend
        BloodRequestCache.getInstance().clear();
        swipeRefreshLayout.setRefreshing(true);
        annonceRepository.getAllAnnonces(new AnnonceRepository.AnnonceCallback<List<BloodRequest>>() {
            @Override
            public void onSuccess(List<BloodRequest> result) {
                if (result != null && !result.isEmpty()) {
                    BloodRequestCache.getInstance().setRequests(result);
                    adapter.updateData(result);
                } else {
                    adapter.updateData(new ArrayList<>());
                    Toast.makeText(getContext(), "Aucune annonce disponible.", Toast.LENGTH_SHORT).show();
                }
                updateEmptyState();
                swipeRefreshLayout.setRefreshing(false);
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Erreur réseau : " + errorMessage, Toast.LENGTH_SHORT).show();
                swipeRefreshLayout.setRefreshing(false);
                updateEmptyState();
            }
        });
    }

    private void setupSearchFilter() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void updateEmptyState() {
        if (emptyStateView != null) {
            if (adapter.getItemCount() == 0) {
                emptyStateView.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                emptyStateView.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onItemClick(BloodRequest request) {
        Bundle bundle = new Bundle();
        // The BloodRequest model needs to be Serializable to be passed in a bundle.
        // Let's assume it is. If not, we'd need to add `implements Serializable` to the model.
        bundle.putSerializable("request", (Serializable) request);
        Navigation.findNavController(requireView()).navigate(R.id.action_requestFeedFragment_to_requestDetailFragment, bundle);
    }
}