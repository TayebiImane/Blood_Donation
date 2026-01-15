package com.lifelink.app.features.maps;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnSuccessListener;
import com.lifelink.app.R;
import com.lifelink.app.core.BaseFragment;
import com.lifelink.app.data.repository.MiscRepository;
import com.lifelink.app.models.Hospital;
import com.lifelink.app.network.RetrofitClient;

import java.util.List;

public class HospitalMapFragment extends BaseFragment implements OnMapReadyCallback {

    private static final String TAG = "HospitalMapFragment";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;

    public HospitalMapFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView: Fragment started.");
        View view = inflater.inflate(R.layout.fragment_hospital_map, container, false);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            Log.d(TAG, "onCreateView: Requesting map async.");
            mapFragment.getMapAsync(this);
        } else {
            Log.e(TAG, "onCreateView: mapFragment is null!");
        }

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        Log.d(TAG, "onMapReady: Map is ready.");
        mMap = googleMap;
        enableMyLocation();
    }

    private void enableMyLocation() {
        Log.d(TAG, "enableMyLocation: Checking permissions.");
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "enableMyLocation: Location permission granted.");
            if (mMap != null) {
                mMap.setMyLocationEnabled(true);
                getDeviceLocation();
            } else {
                Log.e(TAG, "enableMyLocation: mMap is null after permission granted.");
            }
        } else {
            Log.d(TAG, "enableMyLocation: Requesting location permission.");
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void getDeviceLocation() {
        Log.d(TAG, "getDeviceLocation: Attempting to get device location.");
        try {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(requireActivity(), new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            if (location != null) {
                                Log.d(TAG, "getDeviceLocation: Location found: " + location.getLatitude() + ", " + location.getLongitude());
                                LatLng currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12));
                                addHospitalMarkers(); // Add real hospitals
                            } else {
                                Log.e(TAG, "getDeviceLocation: Location is null, using default location.");
                                // Default location (e.g., a major city)
                                LatLng defaultLocation = new LatLng(33.5731, -7.5898); // Casablanca, Morocco
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));
                                addHospitalMarkers();
                            }
                        }
                    });
        } catch (SecurityException e) {
            Log.e(TAG, "Security Exception: " + e.getMessage());
        }
    }

    private void addHospitalMarkers() {
        Log.d(TAG, "addHospitalMarkers: Adding hospital markers from repository.");

        MiscRepository miscRepository =
                new MiscRepository(RetrofitClient.getMiscApiService());

        miscRepository.getHospitals(new MiscRepository.MiscCallback<List<Hospital>>() {
            @Override
            public void onSuccess(List<Hospital> hospitals) {

                if (mMap == null || hospitals == null) return;

                for (Hospital hospital : hospitals) {

                    if (hospital.getLatitude() != null && hospital.getLongitude() != null) {

                        LatLng hospitalLocation = new LatLng(
                                hospital.getLatitude(),
                                hospital.getLongitude()
                        );

                        mMap.addMarker(
                                new MarkerOptions()
                                        .position(hospitalLocation)
                                        .title(hospital.getHospitalNom())
                                        .snippet("Téléphone: " + hospital.getHospitalNumero())
                        );
                    } else {
                        Log.w(TAG, "Hospital without coordinates: "
                                + hospital.getHospitalNom());
                    }
                }

                // Afficher l'info window quand on clique sur le marker
                mMap.setOnMarkerClickListener(marker -> {
                    marker.showInfoWindow();
                    return true;
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(getContext(),
                        "Failed to load hospitals",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }




    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        Log.d(TAG, "onRequestPermissionsResult: Permission result received for request code " + requestCode);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "onRequestPermissionsResult: Location permission granted.");
                enableMyLocation();
            } else {
                Log.d(TAG, "onRequestPermissionsResult: Location permission denied.");
                Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show();
                // Handle the case where permission is denied, e.g., show a default location or disable location features
                LatLng defaultLocation = new LatLng(33.5731, -7.5898); // Casablanca, Morocco
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));
                addHospitalMarkers();
            }
        }
    }
}
