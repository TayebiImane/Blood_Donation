package com.lifelink.app.features.hospital.dashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.lifelink.app.R;
import com.lifelink.app.models.Donor;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class DonorAdapter extends RecyclerView.Adapter<DonorAdapter.DonorViewHolder> {

    private List<Donor> donorList;
    private OnItemClickListener listener;
    private OnApproveClickListener approveClickListener;
    private OnRejectClickListener rejectClickListener;

    public interface OnItemClickListener {
        void onItemClick(Donor donor);
    }

    public interface OnApproveClickListener {
        void onApproveClick(Donor donor);
    }

    public interface OnRejectClickListener {
        void onRejectClick(Donor donor);
    }

    public DonorAdapter(List<Donor> donorList) {
        this.donorList = donorList;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setOnApproveClickListener(OnApproveClickListener approveClickListener) {
        this.approveClickListener = approveClickListener;
    }

    public void setOnRejectClickListener(OnRejectClickListener rejectClickListener) {
        this.rejectClickListener = rejectClickListener;
    }

    public void updateData(List<Donor> newDonors) {
        this.donorList.clear();
        this.donorList.addAll(newDonors);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DonorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_donation, parent, false);
        return new DonorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DonorViewHolder holder, int position) {
        Donor donor = donorList.get(position);
        holder.bind(donor, listener, approveClickListener, rejectClickListener);
    }

    @Override
    public int getItemCount() {
        return donorList.size();
    }

    static class DonorViewHolder extends RecyclerView.ViewHolder {

        private TextView tvDonorName;
        private TextView tvBloodType;
        private TextView tvDonationDate;
        private View llActions;
        private View btnApprove;
        private View btnReject;

        public DonorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDonorName = itemView.findViewById(R.id.tv_donor_name);
            tvBloodType = itemView.findViewById(R.id.tv_blood_type);
            tvDonationDate = itemView.findViewById(R.id.tv_donation_date);
            llActions = itemView.findViewById(R.id.ll_actions);
            btnApprove = itemView.findViewById(R.id.btn_approve);
            btnReject = itemView.findViewById(R.id.btn_reject);
        }

        public void bind(final Donor donor, final OnItemClickListener listener,
                         final OnApproveClickListener approveClickListener, final OnRejectClickListener rejectClickListener) {
            if (donor.getUser() != null) {
                tvDonorName.setText(donor.getUser().getUsername());
                tvBloodType.setText(donor.getUser().getBloodType());
            } else {
                tvDonorName.setText("Unknown User");
                tvBloodType.setText("N/A");
            }

            if (donor.getApplicationDate() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                tvDonationDate.setText(sdf.format(donor.getApplicationDate()));
            } else {
                tvDonationDate.setText("");
            }

            if (!donor.isConfirmed()) {
                llActions.setVisibility(View.VISIBLE);
            } else {
                llActions.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(donor);
                }
            });

            btnApprove.setOnClickListener(v -> {
                if (approveClickListener != null) {
                    approveClickListener.onApproveClick(donor);
                }
            });

            btnReject.setOnClickListener(v -> {
                if (rejectClickListener != null) {
                    rejectClickListener.onRejectClick(donor);
                }
            });
        }
    }
}
