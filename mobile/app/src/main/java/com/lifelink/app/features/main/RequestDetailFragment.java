package com.lifelink.app.features.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;

import com.google.android.material.button.MaterialButton;
import com.lifelink.app.R;
import com.lifelink.app.core.BaseFragment;
import com.lifelink.app.data.repository.DonationRepository;
import com.lifelink.app.models.BloodRequest;
import com.lifelink.app.models.Donation;
import com.lifelink.app.models.Role;
import com.lifelink.app.network.RetrofitClient;
import com.lifelink.app.network.dto.request.CreateDonationRequest;
import com.lifelink.app.session.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RequestDetailFragment extends BaseFragment {

    private BloodRequest bloodRequest;
    private SessionManager sessionManager;
    private DonationRepository donationRepository;
    private List<Donation> userDonations = new ArrayList<>();

    public RequestDetailFragment() {}

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        donationRepository = new DonationRepository(RetrofitClient.getDonationApiService());

        // Récupérer la demande depuis les arguments
        if (getArguments() != null && getArguments().getSerializable("request") != null) {
            bloodRequest = (BloodRequest) getArguments().getSerializable("request");
        }

        // Charger les donations de l'utilisateur
        loadUserDonations();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_request_detail, container, false);

        if (bloodRequest != null) {
            setupViews(view);
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        // Vérifier si on revient du login avec la demande complète
        if (getActivity() != null && getActivity().getIntent() != null &&
                getActivity().getIntent().hasExtra("REQUEST_OBJECT")) {

            BloodRequest requestFromIntent = (BloodRequest) getActivity().getIntent()
                    .getSerializableExtra("REQUEST_OBJECT");

            if (requestFromIntent != null) {
                bloodRequest = requestFromIntent;

                View view = getView();
                if (view != null) {
                    setupViews(view);
                }

                getActivity().getIntent().removeExtra("REQUEST_OBJECT");
            }
        }
    }

    // ====== Initialisation des views ======
    private void setupViews(View view) {
        TextView tvBloodTypeHeader = view.findViewById(R.id.tv_blood_type_header);
        TextView tvHospitalNameHeader = view.findViewById(R.id.tv_hospital_name_header);
        TextView tvUnitsNeededDetail = view.findViewById(R.id.tv_units_needed_detail);
        TextView tvDeadlineDetail = view.findViewById(R.id.tv_deadline_detail);
        TextView tvUrgencyDetail = view.findViewById(R.id.tv_urgency_detail);
        TextView tvDescription = view.findViewById(R.id.tv_description);
        TextView tvAddress = view.findViewById(R.id.tv_address);
        TextView tvPhone = view.findViewById(R.id.tv_phone);

        MaterialButton buttonDonate = view.findViewById(R.id.button_i_want_to_donate_detail);
        MaterialButton buttonShare = view.findViewById(R.id.button_share);
        MaterialButton buttonCallCenter = view.findViewById(R.id.button_call_center);
        MaterialButton buttonChatHospital = view.findViewById(R.id.button_chat_hospital);
        ImageButton buttonBack = view.findViewById(R.id.button_back);

        if (sessionManager.isLoggedIn() && sessionManager.getCurrentUserRole() == Role.USER) {
            buttonChatHospital.setVisibility(View.VISIBLE);
        } else {
            buttonChatHospital.setVisibility(View.GONE);
        }

        // Set text
        tvBloodTypeHeader.setText(bloodRequest.getBloodType());
        tvHospitalNameHeader.setText(bloodRequest.getHospital().getHospitalNom());
        tvUnitsNeededDetail.setText(String.valueOf(bloodRequest.getQuantity()));

        if (bloodRequest.getDeadline() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            tvDeadlineDetail.setText(sdf.format(bloodRequest.getDeadline()));
        } else {
            tvDeadlineDetail.setText("N/A");
        }

        tvDescription.setText(bloodRequest.getDescription() != null ? bloodRequest.getDescription() : "No description provided");
        tvUrgencyDetail.setText(bloodRequest.getUrgentLevel().name());
        tvAddress.setText(
                (bloodRequest.getHospital() != null ? bloodRequest.getHospital().getHospitalNom() : "Unknown") +
                        ", " +
                        (bloodRequest.getLocation() != null ? bloodRequest.getLocation().getVille() : "Unknown")
        );
        tvPhone.setText(bloodRequest.getUser() != null ? bloodRequest.getUser().getPhoneNumber() : "N/A");

        // Back button
        buttonBack.setOnClickListener(v -> requireActivity().onBackPressed());

        // Call center button
        buttonCallCenter.setOnClickListener(v -> {
            String phone = tvPhone.getText().toString().trim();
            if (!phone.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(android.net.Uri.parse("tel:" + phone));
                startActivity(intent);
            } else {
                Toast.makeText(getContext(), "Numéro de téléphone non disponible", Toast.LENGTH_SHORT).show();
            }
        });

        // Donate button logic
        if (sessionManager.isLoggedIn() && sessionManager.getCurrentUserRole() == Role.USER) {
            buttonDonate.setVisibility(View.VISIBLE);
            buttonDonate.setOnClickListener(v -> new android.app.AlertDialog.Builder(getContext())
                    .setTitle("Confirmer le don")
                    .setMessage("Êtes-vous sûr de vouloir donner à cette demande ?")
                    .setPositiveButton("Donner", (dialog, which) -> createDonation())
                    .setNegativeButton("Annuler", null)
                    .show());
        } else if (!sessionManager.isLoggedIn()) {
            buttonDonate.setVisibility(View.VISIBLE);
            buttonDonate.setOnClickListener(v -> {
                Intent authIntent = new Intent(getActivity(), com.lifelink.app.features.authentication.AuthenticationActivity.class);
                authIntent.putExtra("REDIRECT_TO", "REQUEST_DETAIL");
                authIntent.putExtra("REQUEST_OBJECT", bloodRequest); // ⚡️ passer l'objet complet
                startActivity(authIntent);
            });
        } else {
            buttonDonate.setVisibility(View.GONE);
        }

        // Share button
        buttonShare.setOnClickListener(v -> {
            String deadlineText = bloodRequest.getDeadline() != null
                    ? new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(bloodRequest.getDeadline())
                    : "N/A";

            String shareText = "🚨 Urgent blood request! 🚨\n" +
                    "Blood type: " + bloodRequest.getBloodType() + "\n" +
                    "Hospital: " + bloodRequest.getHospital().getHospitalNom() + "\n" +
                    "City: " + bloodRequest.getLocation().getVille() + "\n" +
                    "Units needed: " + bloodRequest.getQuantity() + "\n" +
                    "Deadline: " + deadlineText + "\n" +
                    "Description: " + (bloodRequest.getDescription() != null ? bloodRequest.getDescription() : "No description") + "\n\n" +
                    "Check this request in the Lifelink app: " +
                    "https://play.google.com/store/apps/details?id=com.lifelink.app";

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Blood Request: " + bloodRequest.getBloodType());
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

            if (shareIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
                startActivity(Intent.createChooser(shareIntent, "Share Blood Request via"));
            } else {
                Toast.makeText(getContext(), "No app available to share.", Toast.LENGTH_SHORT).show();
            }
        });

        // Chat with hospital button
        buttonChatHospital.setOnClickListener(v -> {
            if (!sessionManager.isLoggedIn()) {
                Intent authIntent = new Intent(getActivity(), com.lifelink.app.features.authentication.AuthenticationActivity.class);
                authIntent.putExtra("REDIRECT_TO", "REQUEST_DETAIL");
                authIntent.putExtra("REQUEST_OBJECT", bloodRequest);
                startActivity(authIntent);
                return;
            }
            // Debug: show log before navigating
            long hospitalUserId = bloodRequest.getUser().getId();
            android.util.Log.d("LifeLinkChat", "Navigating to chat with hospitalUserId: " + hospitalUserId);
            String receiverName = null;
            if (bloodRequest.getHospital() != null && bloodRequest.getHospital().getHospitalNom() != null) {
                receiverName = bloodRequest.getHospital().getHospitalNom();
            } else if (bloodRequest.getUser() != null && bloodRequest.getUser().getEmail() != null) {
                receiverName = bloodRequest.getUser().getEmail();
            }
            Bundle args = new Bundle();
            args.putLong("hospitalId", hospitalUserId);
            args.putString("hospitalName", bloodRequest.getHospital().getHospitalNom());
            if (receiverName != null) args.putString("receiverName", receiverName);
            Navigation.findNavController(view).navigate(R.id.chatFragment, args);
        });
    }

    // ====== Charger les donations de l'utilisateur ======
    private void loadUserDonations() {
        int userId = sessionManager.getUserId();
        if (userId == -1) return;

        donationRepository.getDonationsByUser(userId, new DonationRepository.DonationCallback<List<Donation>>() {
            @Override
            public void onSuccess(List<Donation> donations) {
                userDonations.clear();
                if (donations != null) {
                    userDonations.addAll(donations); // ⚡️ Mettre à jour la liste locale
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                //Erreur ignorée
            }
        });
    }

    // ====== Créer une donation avec vérifications ======
    private void createDonation() {
        int userId = sessionManager.getUserId();
        if (userId == -1) {
            Toast.makeText(getContext(), "Impossible d'identifier l'utilisateur. Veuillez vous reconnecter.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1️⃣ Déjà postulé pour cette annonce ?
        for (Donation d : userDonations) {
            if (d.getAnnonce() != null && d.getAnnonce().getId() == bloodRequest.getId()) {
                Toast.makeText(getContext(), "Vous avez déjà postulé pour cette annonce.", Toast.LENGTH_LONG).show();
                return;
            }
        }


        // 2️⃣ Vérifier délai 90 jours depuis le dernier don
        long now = System.currentTimeMillis();
        for (Donation d : userDonations) {
            long diff = now - d.getApplicationDate().getTime();
            if (diff < 90L * 24 * 60 * 60 * 1000) { // moins de 90 jours
                Toast.makeText(getContext(), "Vous ne pouvez pas donner à nouveau avant 90 jours.", Toast.LENGTH_LONG).show();
                return;
            }
        }

        // 3️⃣ Vérifier compatibilité du groupe sanguin
        String userBloodType = sessionManager.getCurrentUser().getBloodType();
        String requestBloodType = bloodRequest.getBloodType();
        if (!userBloodType.equals(requestBloodType)) {
            Toast.makeText(getContext(), "Votre groupe sanguin n'est pas compatible avec cette demande.", Toast.LENGTH_LONG).show();
            return;
        }

        // ✅ Tous les contrôles passés, appeler le backend
        CreateDonationRequest request = new CreateDonationRequest(userId, bloodRequest.getId());
        donationRepository.createDonation(request, new DonationRepository.DonationCallback<Donation>() {
            @Override
            public void onSuccess(Donation result) {
                Toast.makeText(getContext(), "Merci pour votre don !", Toast.LENGTH_LONG).show();
                userDonations.add(result); // mettre à jour localement
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(), "Échec du don: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
}
