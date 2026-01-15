package com.lifelink.app.features.hospital;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.lifelink.app.R;
import com.lifelink.app.features.hospital.dashboard.HospitalIncomingDonorsFragment;
import com.lifelink.app.features.hospital.dashboard.HospitalRequestsFragment;
import com.lifelink.app.data.repository.AnnonceRepository;
import com.lifelink.app.models.BloodRequest;
import com.lifelink.app.models.Donation;
import com.lifelink.app.network.RetrofitClient;
import com.lifelink.app.session.SessionManager;

import java.util.ArrayList;
import java.util.List;

import com.lifelink.app.models.UrgentLevel;


public class HospitalDashboardFragment extends Fragment {

    private BarChart barChart;
    private PieChart pieChart;
    private SessionManager sessionManager;
    private AnnonceRepository annonceRepository;

    public HospitalDashboardFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_hospital_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        barChart = view.findViewById(R.id.bar_chart_hospital);
        pieChart = view.findViewById(R.id.pie_chart_fulfillment);
        sessionManager = new SessionManager(requireContext());
        annonceRepository = new AnnonceRepository(RetrofitClient.getAnnonceApiService());

        fetchHospitalStats();

        // Tab Layout
        TabLayout tabLayout = view.findViewById(R.id.tab_layout);
        ViewPager2 viewPager = view.findViewById(R.id.view_pager);

        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return position == 1 ? new HospitalIncomingDonorsFragment() : new HospitalRequestsFragment();
            }

            @Override
            public int getItemCount() {
                return 2;
            }
        });

        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(position == 1 ? "Incoming Donors" : "Requests")
        ).attach();
    }

    private void fetchHospitalStats() {
        if (sessionManager.getCurrentUser() != null && sessionManager.getCurrentUser().getHospitalId() != null) {
            int hospitalId = sessionManager.getCurrentUser().getHospitalId();

            // Récupérer BloodRequests via AnnonceRepository (comme dans HospitalRequestsFragment)
            annonceRepository.getAnnoncesByHospital(hospitalId, new AnnonceRepository.AnnonceCallback<List<BloodRequest>>() {
                @Override
                public void onSuccess(List<BloodRequest> requests) {
                    // Récupérer maintenant les donations via API
                    fetchDonations(hospitalId, requests);
                }

                @Override
                public void onFailure(String errorMessage) {
                    Toast.makeText(requireContext(), "Impossible de récupérer les demandes : " + errorMessage, Toast.LENGTH_LONG).show();
                    updateCharts(new ArrayList<>(), new ArrayList<>());
                }
            });
        } else {
            Toast.makeText(requireContext(), "Utilisateur non connecté ou pas un hôpital", Toast.LENGTH_SHORT).show();
            updateCharts(new ArrayList<>(), new ArrayList<>());
        }
    }

    private void fetchDonations(int hospitalId, List<BloodRequest> requests) {
        sessionManager = new SessionManager(requireContext());
        String token = "Bearer " + sessionManager.getAuthToken();
        RetrofitClient.getApiClient()
                .create(com.lifelink.app.network.services.HospitalApiService.class)
                .getDonationsByHospital(token, hospitalId)
                .enqueue(new retrofit2.Callback<List<Donation>>() {
                    @Override
                    public void onResponse(retrofit2.Call<List<Donation>> call, retrofit2.Response<List<Donation>> response) {
                        List<Donation> donations = response.body() != null ? response.body() : new ArrayList<>();
                        updateCharts(requests, donations);
                    }

                    @Override
                    public void onFailure(retrofit2.Call<List<Donation>> call, Throwable t) {
                        Toast.makeText(requireContext(), "Impossible de récupérer les donations : " + t.getMessage(), Toast.LENGTH_LONG).show();
                        updateCharts(requests, new ArrayList<>());
                    }
                });
    }

    private void updateCharts(List<BloodRequest> requests, List<Donation> donations) {
        int totalRequests = requests.size();
        int totalUrgent = (int) requests.stream()
                .filter(r -> r.getUrgentLevel() == UrgentLevel.CRITICAL)
                .count();


        int totalDonations = donations.size();
        int totalConfirmed = (int) donations.stream().filter(Donation::isConfirmed).count();

        setupBarChart(totalRequests, totalUrgent);
        setupPieChart(totalConfirmed, totalDonations - totalConfirmed);
    }

    private void setupBarChart(float totalRequests, float totalUrgent) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, totalRequests));
        entries.add(new BarEntry(1, totalUrgent));

        ArrayList<String> labels = new ArrayList<>();
        labels.add("Total Requests");
        labels.add("Urgent Requests");

        BarDataSet dataSet = new BarDataSet(entries, "Requests Overview");
        dataSet.setColors(ContextCompat.getColor(requireContext(), R.color.secondary),
                ContextCompat.getColor(requireContext(), R.color.warning));
        dataSet.setValueTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);

        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.setFitBars(true);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);

        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.getAxisRight().setEnabled(false);

        barChart.invalidate();
    }

    private void setupPieChart(float confirmed, float notConfirmed) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(confirmed, "Confirmed"));
        entries.add(new PieEntry(notConfirmed, "Not Confirmed"));

        PieDataSet dataSet = new PieDataSet(entries, "Donations");
        dataSet.setColors(ContextCompat.getColor(requireContext(), R.color.success),
                ContextCompat.getColor(requireContext(), R.color.error));
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);

        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);
        pieChart.getDescription().setEnabled(false);
        pieChart.setUsePercentValues(true);
        pieChart.setEntryLabelColor(Color.WHITE);
        pieChart.setEntryLabelTextSize(12f);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setTransparentCircleRadius(61f);
        pieChart.getLegend().setEnabled(false);

        pieChart.invalidate();
    }
}
