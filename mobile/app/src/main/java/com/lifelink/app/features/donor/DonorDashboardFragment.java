package com.lifelink.app.features.donor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.lifelink.app.R;
import com.lifelink.app.features.donor.dashboard.DonorMyDonationsFragment;
import com.lifelink.app.features.donor.dashboard.DonorOverviewFragment;
import com.lifelink.app.models.Donation;
import com.lifelink.app.network.RetrofitClient;
import com.lifelink.app.network.services.DonationApiService;
import com.lifelink.app.session.SessionManager;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DonorDashboardFragment extends Fragment {

    private static final int COOLDOWN_DAYS = 90;

    private SessionManager sessionManager;

    public DonorDashboardFragment() { }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_donor_dashboard, container, false);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());

        // --- UI ---
        BarChart barChart = view.findViewById(R.id.bar_chart);
        CircularProgressIndicator progressCooldown = view.findViewById(R.id.progress_cooldown);
        TextView tvNextDonation = view.findViewById(R.id.tv_next_donation);

        // --- Tabs ---
        TabLayout tabLayout = view.findViewById(R.id.tab_layout);
        ViewPager2 viewPager = view.findViewById(R.id.view_pager);

        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return position == 1
                        ? new DonorMyDonationsFragment()
                        : new DonorOverviewFragment();
            }

            @Override
            public int getItemCount() { return 2; }
        });

        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(position == 0 ? "Overview" : "My Donations")
        ).attach();

        // --- Load data ---
        int userId = sessionManager.getUserId();
        loadDashboardData(userId, barChart, progressCooldown, tvNextDonation);
    }

    // ========================= DATA =========================

    private void loadDashboardData(
            int userId,
            BarChart barChart,
            CircularProgressIndicator progressCooldown,
            TextView tvNextDonation) {

        DonationApiService api = RetrofitClient.getDonationApiService();

        api.getDonationsByUser(userId)
                .enqueue(new Callback<List<Donation>>() {
                    @Override
                    public void onResponse(Call<List<Donation>> call, Response<List<Donation>> response) {

                        int confirmed = 0;
                        int notConfirmed = 0;
                        Donation lastConfirmed = null;

                        List<Donation> donations = response.body();
                        if (donations != null && !donations.isEmpty()) {
                            for (Donation donation : donations) {
                                if (donation.isConfirmed()) { // confirmed
                                    confirmed++;
                                    if (lastConfirmed == null ||
                                            donation.getApplicationDate().compareTo(lastConfirmed.getApplicationDate()) > 0) {
                                        lastConfirmed = donation;
                                    }
                                } else { // not confirmed
                                    notConfirmed++;
                                }
                            }
                        }

                        // Si aucune donation, tout reste 0
                        int daysLeft = lastConfirmed == null
                                ? 0
                                : calculateDaysLeft(lastConfirmed.getApplicationDate());

                        updateCooldownUI(progressCooldown, tvNextDonation, daysLeft);
                        updateBarChart(barChart, confirmed, notConfirmed);
                    }

                    @Override
                    public void onFailure(Call<List<Donation>> call, Throwable t) {
                        // En cas d'erreur réseau, on affiche tout à 0
                        updateCooldownUI(progressCooldown, tvNextDonation, 0);
                        updateBarChart(barChart, 0, 0);
                    }
                });
    }

    // ========================= COOLDOWN =========================

    private int calculateDaysLeft(Date lastDonationDate) {
        if (lastDonationDate == null) return 0; // prêt à donner

        long diff = new Date().getTime() - lastDonationDate.getTime(); // millisecondes
        int daysPassed = (int) (diff / (1000 * 60 * 60 * 24)); // convertir en jours
        return Math.max(COOLDOWN_DAYS - daysPassed, 0);
    }

    private void updateCooldownUI(
            CircularProgressIndicator progress,
            TextView text,
            int daysLeft) {

        progress.setMax(COOLDOWN_DAYS);
        progress.setProgress(COOLDOWN_DAYS - daysLeft);

        if (daysLeft == 0) {
            text.setText("Ready to donate !"); // <-- affichage pour aucune donation
        } else {
            text.setText(daysLeft + " days\nleft");
        }
    }

    // ========================= BAR CHART =========================

    private void updateBarChart(
            BarChart chart,
            int confirmed,
            int notConfirmed) {

        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, confirmed));
        entries.add(new BarEntry(1, notConfirmed));

        BarDataSet dataSet = new BarDataSet(entries, "Donations");
        dataSet.setColors(
                ContextCompat.getColor(requireContext(), R.color.primary),
                ContextCompat.getColor(requireContext(), R.color.secondary)
        );

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.5f);

        chart.setData(data);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);

        XAxis xAxis = chart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(new String[]{"Confirmed", "Not confirmed"}));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);

        chart.getAxisLeft().setAxisMinimum(0f);
        chart.getAxisRight().setEnabled(false);

        chart.animateY(500); // animation
        chart.invalidate();
    }
}
