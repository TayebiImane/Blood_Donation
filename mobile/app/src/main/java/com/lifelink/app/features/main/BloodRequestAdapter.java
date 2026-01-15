package com.lifelink.app.features.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lifelink.app.R;
import com.lifelink.app.models.BloodRequest;
import com.lifelink.app.models.UrgentLevel;

import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BloodRequestAdapter
        extends RecyclerView.Adapter<BloodRequestAdapter.BloodRequestViewHolder>
        implements Filterable {

    private List<BloodRequest> bloodRequests;
    private List<BloodRequest> bloodRequestsFull;
    private OnItemClickListener listener;
    private OnDeleteClickListener deleteListener;
    private boolean showDeleteButton = false;

    public interface OnItemClickListener {
        void onItemClick(BloodRequest request);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(BloodRequest request);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public BloodRequestAdapter(List<BloodRequest> bloodRequests, boolean showDeleteButton) {
        this.bloodRequests = bloodRequests;
        this.bloodRequestsFull = new ArrayList<>(bloodRequests);
        this.showDeleteButton = showDeleteButton;
    }

    public void updateData(List<BloodRequest> newRequests) {
        this.bloodRequests.clear();
        this.bloodRequests.addAll(newRequests);
        this.bloodRequestsFull = new ArrayList<>(newRequests);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BloodRequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_blood_request, parent, false);
        return new BloodRequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BloodRequestViewHolder holder, int position) {
        BloodRequest request = bloodRequests.get(position);
        holder.bind(request, listener, deleteListener, showDeleteButton);
    }

    @Override
    public int getItemCount() {
        return bloodRequests.size();
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                List<BloodRequest> filteredList = new ArrayList<>();
                if (constraint == null || constraint.length() == 0) {
                    filteredList.addAll(bloodRequestsFull);
                } else {
                    String filterPattern = normalize(constraint.toString());

                    for (BloodRequest item : bloodRequestsFull) {
                        String hospitalName = item.getHospital() != null ? item.getHospital().getHospitalNom() : "";
                        String city = item.getLocation() != null ? item.getLocation().getVille() : "";
                        String bloodType = item.getBloodType() != null ? item.getBloodType() : "";

                        if (normalize(hospitalName).contains(filterPattern) ||
                                normalize(city).contains(filterPattern) ||
                                normalize(bloodType).contains(filterPattern)) {
                            filteredList.add(item);
                        }
                    }
                }

                FilterResults results = new FilterResults();
                results.values = filteredList;
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                bloodRequests.clear();
                if (results.values != null) {
                    bloodRequests.addAll((List<BloodRequest>) results.values);
                }
                notifyDataSetChanged();
            }
        };
    }

    // Méthode pour normaliser les accents et mettre en minuscules
    private String normalize(String input) {
        if (input == null) return "";
        return Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase().trim();
    }

    static class BloodRequestViewHolder extends RecyclerView.ViewHolder {

        TextView tvBloodType;
        TextView tvHospital;
        TextView tvCity;
        TextView tvDeadline;
        TextView tvQuantity;
        TextView tvUrgency;
        View ivDelete;

        BloodRequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBloodType = itemView.findViewById(R.id.tv_blood_type_badge);
            tvHospital = itemView.findViewById(R.id.tv_hospital_name);
            tvCity = itemView.findViewById(R.id.tv_city);
            tvDeadline = itemView.findViewById(R.id.tv_deadline);
            tvQuantity = itemView.findViewById(R.id.tv_units_needed);
            tvUrgency = itemView.findViewById(R.id.tv_urgency_badge);
            ivDelete = itemView.findViewById(R.id.iv_delete_request);
        }

        void bind(BloodRequest r, OnItemClickListener listener, OnDeleteClickListener deleteListener, boolean showDeleteButton) {
            tvBloodType.setText(r.getBloodType());
            tvHospital.setText(r.getHospital() != null ? r.getHospital().getHospitalNom() : "Non disponible");
            tvCity.setText(r.getLocation() != null ? r.getLocation().getVille() : "Non disponible");

            if (r.getDeadline() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                tvDeadline.setText(String.format("Due: %s", sdf.format(r.getDeadline())));
            } else {
                tvDeadline.setText("No deadline");
            }

            tvQuantity.setText(String.format(Locale.getDefault(), "%d units", r.getQuantity()));

            UrgentLevel urgency = r.getUrgentLevel();
            tvUrgency.setText(urgency.name());
            ivDelete.setVisibility(showDeleteButton ? View.VISIBLE : View.GONE);

            switch (urgency) {
                case CRITICAL:
                    tvUrgency.setBackgroundResource(R.drawable.bg_critical);
                    break;
                case MEDIUM:
                    tvUrgency.setBackgroundResource(R.drawable.bg_medium);
                    break;
                case LOW:
                    tvUrgency.setBackgroundResource(R.drawable.bg_low);
                    break;
                default:
                    tvUrgency.setBackgroundResource(R.drawable.bg_gray);
                    break;
            }
            tvUrgency.setTextColor(itemView.getContext().getColor(android.R.color.white));

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(r);
                }
            });

            ivDelete.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onDeleteClick(r);
                }
            });
        }
    }
}
