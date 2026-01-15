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
import com.lifelink.app.data.repository.DonationRepository;
import com.lifelink.app.features.main.BloodRequestAdapter;
import com.lifelink.app.models.BloodRequest;
import com.lifelink.app.models.Donation;
import com.lifelink.app.network.RetrofitClient;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DonorMyDonationsFragment extends BaseFragment implements BloodRequestAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private BloodRequestAdapter adapter;
    private TextView emptyStateTextView;
    private List<BloodRequest> myDonatedRequestsList;

    private DonationRepository donationRepository;
    private AnnonceRepository annonceRepository;

    public DonorMyDonationsFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_donor_my_donations, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.rv_my_donations);
        emptyStateTextView = view.findViewById(R.id.tv_empty_state);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        myDonatedRequestsList = new ArrayList<>();

        donationRepository = new DonationRepository(RetrofitClient.getDonationApiService());
        annonceRepository = new AnnonceRepository(RetrofitClient.getAnnonceApiService());

        int currentUserId = sessionManager.getUserId();
        if (currentUserId != -1) {
            loadDonationsData(currentUserId);
        } else {
            Toast.makeText(getContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            updateEmptyState();
        }
    }

    private void loadDonationsData(int userId) {
        donationRepository.getDonationsByUser(userId, new DonationRepository.DonationCallback<List<Donation>>() {
            @Override
            public void onSuccess(List<Donation> donations) {
                if (donations == null || donations.isEmpty()) {
                    updateEmptyState();
                    return;
                }

                myDonatedRequestsList.clear();
                for (Donation donation : donations) {
                    if (!donation.isConfirmed()) continue;

                    if (donation.getAnnonce() != null) {
                        fetchAnnonceDetails(donation.getAnnonce().getId());
                    } else {
                        Log.w("DonorMyDonations", "Donation avec annonce null, ID: " + donation.getId());
                        // On skip cette donation pour éviter le crash
                    }
                }


            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Failed to load donations: " + errorMessage, Toast.LENGTH_SHORT).show();
                updateEmptyState();
            }
        });
    }

    private void fetchAnnonceDetails(int annonceId) {
        annonceRepository.getAnnonceById(annonceId, new AnnonceRepository.AnnonceCallback<BloodRequest>() {
            @Override
            public void onSuccess(BloodRequest bloodRequest) {
                myDonatedRequestsList.add(bloodRequest);
                updateRecyclerView();
                updateEmptyState();
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Failed to load request details: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateRecyclerView() {
        if (adapter == null) {
            adapter = new BloodRequestAdapter(myDonatedRequestsList, false);
            adapter.setOnItemClickListener(this);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.updateData(myDonatedRequestsList);
        }
    }

    private void updateEmptyState() {
        if (myDonatedRequestsList.isEmpty()) {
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
