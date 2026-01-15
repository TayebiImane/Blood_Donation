package com.lifelink.app.features.hospital.dashboard;

import android.os.Bundle;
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

public class HospitalRequestsFragment extends BaseFragment implements BloodRequestAdapter.OnItemClickListener, BloodRequestAdapter.OnDeleteClickListener {

    private RecyclerView recyclerView;
    private BloodRequestAdapter adapter;
    private TextView emptyStateTextView;
    private AnnonceRepository annonceRepository;

    public HospitalRequestsFragment() {

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_hospital_requests, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.rv_hospital_requests);
        emptyStateTextView = view.findViewById(R.id.tv_empty_state);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BloodRequestAdapter(new ArrayList<>(), true);
        adapter.setOnItemClickListener(this);
        adapter.setOnDeleteClickListener(this);
        recyclerView.setAdapter(adapter);

        annonceRepository = new AnnonceRepository(RetrofitClient.getAnnonceApiService());

        loadHospitalRequests();
    }

    private void loadHospitalRequests() {
        if (sessionManager.getCurrentUser() != null && sessionManager.getCurrentUser().getHospitalId() != null) {
            int hospitalId = sessionManager.getCurrentUser().getHospitalId();
            annonceRepository.getAnnoncesByHospital(hospitalId, new AnnonceRepository.AnnonceCallback<List<BloodRequest>>() {
                @Override
                public void onSuccess(List<BloodRequest> result) {
                    adapter.updateData(result);
                    updateEmptyState(result.isEmpty());
                }

                @Override
                public void onFailure(String errorMessage) {
                    Toast.makeText(getContext(), "Failed to load requests: " + errorMessage, Toast.LENGTH_SHORT).show();
                    updateEmptyState(true);
                }
            });
        } else {
            Toast.makeText(getContext(), "User is not a hospital or not logged in.", Toast.LENGTH_SHORT).show();
            updateEmptyState(true);
        }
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
        Navigation.findNavController(requireView()).navigate(R.id.action_hospitalDashboardFragment_to_requestDetailFragment, bundle);
    }

    @Override
    public void onDeleteClick(BloodRequest request) {
        annonceRepository.deleteAnnonce(request.getId(), new AnnonceRepository.AnnonceCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Toast.makeText(getContext(), "Request deleted successfully", Toast.LENGTH_SHORT).show();
                loadHospitalRequests(); // Reload the list
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Failed to delete request: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
