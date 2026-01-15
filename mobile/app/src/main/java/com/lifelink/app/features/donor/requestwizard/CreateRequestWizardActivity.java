package com.lifelink.app.features.donor.requestwizard;

import android.os.Bundle;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.lifelink.app.R;
// import com.lifelink.app.data.BloodRequestRepository;
// import com.lifelink.app.models.BloodRequest;

public class CreateRequestWizardActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private Button btnBack, btnNext;

    // Data from wizard fragments
    private String bloodType;
    private String city;
    private int quantity;
    private String urgency;
    private String deadline;
    private String description;
    private String hospital_num;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_request_wizard);

        viewPager = findViewById(R.id.view_pager_wizard);
        btnBack = findViewById(R.id.btn_wizard_back);
        btnNext = findViewById(R.id.btn_wizard_next);

        final FragmentStateAdapter adapter = new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                switch (position) {
                    case 0:
                        return new BloodTypeSelectionFragment();
                    case 1:
                        return new LocationQuantityFragment();
                    case 2:
                        return new UrgencyDeadlineFragment();
                    case 3:
                        return new DescriptionFragment();
                    default:
                        return new BloodTypeSelectionFragment(); // Should not happen
                }
            }

            @Override
            public int getItemCount() {
                return 4;
            }
        };
        viewPager.setAdapter(adapter);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (position == 0) {
                    btnBack.setEnabled(false);
                } else {
                    btnBack.setEnabled(true);
                }
                if (position == adapter.getItemCount() - 1) {
                    btnNext.setText("Submit");
                } else {
                    btnNext.setText("Next");
                }
            }
        });

        btnBack.setOnClickListener(v -> {
            viewPager.setCurrentItem(viewPager.getCurrentItem() - 1, true);
        });

        btnNext.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            Fragment fragment = getSupportFragmentManager().findFragmentByTag("f" + currentItem);

            if (fragment instanceof LocationQuantityFragment) {
                LocationQuantityFragment locationFragment = (LocationQuantityFragment) fragment;
                setLocationAndQuantity(locationFragment.getCity(), locationFragment.getQuantity());
            } else if (fragment instanceof UrgencyDeadlineFragment) {
                UrgencyDeadlineFragment urgencyFragment = (UrgencyDeadlineFragment) fragment;
                setUrgencyAndDeadline(urgencyFragment.getUrgency(), urgencyFragment.getDeadline());
            }

            if (currentItem == adapter.getItemCount() - 1) {
                // Get data from last fragment
                if (fragment instanceof DescriptionFragment) {
                    setDescription(((DescriptionFragment) fragment).getDescription());
                }

                // TODO: This entire flow needs to be refactored to use the new AnnonceRepository
                // and the CreateAnnonceRequest model. It requires a logged-in user to get
                // the userId, hospitalId, and auth token.

                // // Create BloodRequest object and add to repository
                // com.lifelink.app.models.BloodRequest request = new com.lifelink.app.models.BloodRequest(
                //         -1,
                //         bloodType,
                //         "My Hospital",
                //         urgency,
                //         city,
                //         deadline,
                //         quantity,
                //         description != null ? description : "Non précisé",
                //         "Anonyme",
                //         hospital_num
                // );

                // com.lifelink.app.data.repository.AnnonceRepository.getInstance().addRequest(request);

                finish();
            } else {
                viewPager.setCurrentItem(currentItem + 1, true);
            }
        });
    }

    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
    }

    public void setLocationAndQuantity(String city, int quantity) {
        this.city = city;
        this.quantity = quantity;
    }

    public void setUrgencyAndDeadline(String urgency, String deadline) {
        this.urgency = urgency;
        this.deadline = deadline;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}