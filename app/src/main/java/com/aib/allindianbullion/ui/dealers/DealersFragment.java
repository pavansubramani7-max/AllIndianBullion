package com.aib.allindianbullion.ui.dealers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.aib.allindianbullion.R;
import com.aib.allindianbullion.data.model.Dealer;
import com.aib.allindianbullion.databinding.FragmentDealersBinding;

public class DealersFragment extends Fragment {

    private FragmentDealersBinding binding;
    private boolean showMap = true;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDealersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Map view — wrapped in try-catch in case Maps API key not set
        try {
            com.google.android.gms.maps.SupportMapFragment mapFragment =
                    (com.google.android.gms.maps.SupportMapFragment)
                            getChildFragmentManager().findFragmentById(R.id.map);
            if (mapFragment != null) {
                mapFragment.getMapAsync(googleMap -> {
                    try {
                        googleMap.setMapStyle(
                            com.google.android.gms.maps.model.MapStyleOptions
                                .loadRawResourceStyle(requireContext(), R.raw.map_style));
                        googleMap.moveCamera(
                            com.google.android.gms.maps.CameraUpdateFactory
                                .newLatLngZoom(new com.google.android.gms.maps.model.LatLng(20.5937, 78.9629), 5));
                        googleMap.getUiSettings().setZoomControlsEnabled(true);
                        for (Dealer d : Dealer.getSampleDealers()) {
                            googleMap.addMarker(new com.google.android.gms.maps.model.MarkerOptions()
                                    .position(new com.google.android.gms.maps.model.LatLng(d.lat, d.lng))
                                    .title(d.name)
                                    .snippet(d.address)
                                    .icon(com.google.android.gms.maps.model.BitmapDescriptorFactory
                                            .defaultMarker(com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_YELLOW)));
                        }
                        binding.fabMyLocation.setOnClickListener(v ->
                            googleMap.animateCamera(
                                com.google.android.gms.maps.CameraUpdateFactory
                                    .newLatLngZoom(new com.google.android.gms.maps.model.LatLng(20.5937, 78.9629), 5)));
                    } catch (Exception e) {
                        android.util.Log.e("Dealers", "Map setup error: " + e.getMessage());
                    }
                });
            }
        } catch (Exception e) {
            android.util.Log.e("Dealers", "Map init error: " + e.getMessage());
            binding.mapContainer.setVisibility(View.GONE);
        }

        DealersAdapter adapter = new DealersAdapter(Dealer.getSampleDealers());
        binding.recyclerDealers.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerDealers.setAdapter(adapter);

        binding.btnMapView.setOnClickListener(v -> switchView(true));
        binding.btnListView.setOnClickListener(v -> switchView(false));
        switchView(false); // Default to list view — safe without Maps API key
    }

    private void switchView(boolean map) {
        showMap = map;
        binding.mapContainer.setVisibility(map ? View.VISIBLE : View.GONE);
        binding.recyclerDealers.setVisibility(map ? View.GONE : View.VISIBLE);
        binding.btnMapView.setBackgroundColor(map ? 0xFFD4AF37 : 0xFF242424);
        binding.btnMapView.setTextColor(map ? 0xFF000000 : 0xFF666666);
        binding.btnListView.setBackgroundColor(map ? 0xFF242424 : 0xFFD4AF37);
        binding.btnListView.setTextColor(map ? 0xFF666666 : 0xFF000000);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
