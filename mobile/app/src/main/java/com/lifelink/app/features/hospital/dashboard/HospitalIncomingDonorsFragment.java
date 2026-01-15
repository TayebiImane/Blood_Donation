package com.lifelink.app.features.hospital.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.lifelink.app.R;
import com.lifelink.app.core.BaseFragment;
import com.lifelink.app.data.repository.DonationRepository;
import com.lifelink.app.models.Donor;
import com.lifelink.app.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

public class HospitalIncomingDonorsFragment extends BaseFragment implements DonorAdapter.OnApproveClickListener, DonorAdapter.OnRejectClickListener {

    private RecyclerView recyclerView;
    private DonorAdapter adapter;
    private TextView emptyStateTextView;
    private DonationRepository donationRepository;

    public HospitalIncomingDonorsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_hospital_incoming_donors, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.rv_incoming_donors);
        emptyStateTextView = view.findViewById(R.id.tv_empty_state);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DonorAdapter(new ArrayList<>());
        adapter.setOnApproveClickListener(this);
        adapter.setOnRejectClickListener(this);
        recyclerView.setAdapter(adapter);

        donationRepository = new DonationRepository(RetrofitClient.getDonationApiService());

        loadIncomingDonors();
    }

    private void loadIncomingDonors() {
        if (sessionManager.getCurrentUser() != null && sessionManager.getCurrentUser().getHospitalId() != null) {
            int hospitalId = sessionManager.getCurrentUser().getHospitalId();
            donationRepository.getDonorsByHospital(hospitalId, new DonationRepository.DonationCallback<List<Donor>>() {
                @Override
                public void onSuccess(List<Donor> result) {
                    List<Donor> unconfirmedDonors = new ArrayList<>();
                    for (Donor donor : result) {
                        if (!donor.isConfirmed()) {
                            unconfirmedDonors.add(donor);
                        }
                    }
                    adapter.updateData(unconfirmedDonors);
                    updateEmptyState(unconfirmedDonors.isEmpty());
                }

                @Override
                public void onFailure(String errorMessage) {
                    Toast.makeText(getContext(), "Failed to load donors: " + errorMessage, Toast.LENGTH_SHORT).show();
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
    public void onApproveClick(Donor donor) {
        donationRepository.confirmDonation(donor.getId(), new DonationRepository.DonationCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Toast.makeText(getContext(), "Donation approved", Toast.LENGTH_SHORT).show();
                loadIncomingDonors();
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Failed to approve donation: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRejectClick(Donor donor) {
        // For now, rejecting a donation will just remove it from the list.
        // A more complete implementation would be to delete the donation record
        // or set a 'rejected' status.
        loadIncomingDonors();
    }
}
