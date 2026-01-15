package com.lifelink.app.features.donor.dashboard;

import android.os.Bundle;
import android.util.Log;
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

import com.lifelink.app.R;
import com.lifelink.app.core.BaseFragment;
import com.lifelink.app.data.repository.AnnonceRepository;
import com.lifelink.app.features.main.BloodRequestAdapter;
import com.lifelink.app.models.BloodRequest;
import com.lifelink.app.network.RetrofitClient;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DonorOverviewFragment extends BaseFragment implements BloodRequestAdapter.OnItemClickListener {

    private static final String TAG = "DonorOverviewFragment";

    private RecyclerView recyclerView;
    private BloodRequestAdapter adapter;
    private TextView emptyStateTextView;
    private AnnonceRepository annonceRepository;

    public DonorOverviewFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_donor_overview, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.rv_recent_activity);
        emptyStateTextView = view.findViewById(R.id.tv_empty_state);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new BloodRequestAdapter(new ArrayList<>(), false);
        adapter.setOnItemClickListener(this);
        recyclerView.setAdapter(adapter);

        annonceRepository = new AnnonceRepository(RetrofitClient.getAnnonceApiService());

        fetchRecentActivityFromBackend();
    }

    private void fetchRecentActivityFromBackend() {
        annonceRepository.getAllAnnonces(new AnnonceRepository.AnnonceCallback<List<BloodRequest>>() {
            @Override
            public void onSuccess(List<BloodRequest> result) {
                adapter.updateData(result);
                updateEmptyState(result.isEmpty());
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e(TAG, "Network error: " + errorMessage);
                Toast.makeText(getContext(), "Erreur réseau : " + errorMessage, Toast.LENGTH_SHORT).show();
                updateEmptyState(true);
            }
        });
    }

    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            emptyStateTextView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyStateTextView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onItemClick(BloodRequest request) {
        Bundle bundle = new Bundle();
        bundle.putSerializable("request", (Serializable) request);
        Navigation.findNavController(requireView()).navigate(R.id.action_donorDashboardFragment_to_requestDetailFragment, bundle);
    }
}
